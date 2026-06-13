package com.demo.app.web;

import org.springframework.web.bind.annotation.*;
import javax.naming.*;
import javax.naming.directory.*;
import java.util.Hashtable;

@RestController
@RequestMapping("/api/ldap")
public class LdapSearchController {

    @GetMapping("/search")
    public String searchUser(@RequestParam String username) throws NamingException {
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
        env.put(Context.PROVIDER_URL, "ldap://localhost:389");

        DirContext ctx = new InitialDirContext(env);
        // LDAP Injection: unsanitized user input in search filter
        String filter = "(uid=" + username + ")";
        NamingEnumeration<?> results = ctx.search("ou=users,dc=example,dc=com", filter, new SearchControls());

        if (results.hasMore()) {
            SearchResult sr = (SearchResult) results.next();
            return sr.getAttributes().toString();
        }
        return "not found";
    }

    @PostMapping("/auth")
    public String authenticate(@RequestParam String user, @RequestParam String pass) throws NamingException {
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
        env.put(Context.PROVIDER_URL, "ldap://localhost:389");

        DirContext ctx = new InitialDirContext(env);
        // LDAP Injection in auth filter
        String filter = "(&(uid=" + user + ")(userPassword=" + pass + "))";
        NamingEnumeration<?> results = ctx.search("ou=users,dc=example,dc=com", filter, new SearchControls());

        return results.hasMore() ? "authenticated" : "denied";
    }
}
