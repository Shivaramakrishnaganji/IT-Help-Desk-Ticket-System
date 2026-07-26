// ============================================================
//  User.java  —  Abstract Parent Class
//
//  What is this?
//    The common base for Employee and Admin.
//    Holds the login fields that both roles share.
//
//  OOP Concepts here:
//    ✦ Abstraction   — abstract class: cannot do new User()
//                      abstract method: forces children to write showMenu()
//    ✦ Encapsulation — private fields, accessed via getters only
//    ✦ Inheritance   — Employee and Admin will extend this class
// ============================================================

public abstract class User {

    // ── Fields (Encapsulation) ────────────────────────────────────────────────
    private String id;
    private String name;
    private String password;

    // ── Constructor ───────────────────────────────────────────────────────────
    // Child classes call this using: super(id, name, password)
    public User(String id, String name, String password) {
        this.id       = id;
        this.name     = name;
        this.password = password;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String getId()       { return id;       }
    public String getName()     { return name;     }
    public String getPassword() { return password; }

    // ── Shared method (Inheritance) ───────────────────────────────────────────
    // Both Employee and Admin log out the same way.
    // Written once here — both children get it for free.
    public void logout() {
        System.out.println("  [✓] " + name + " logged out. Goodbye!");
    }

    // ── Abstract method (Abstraction) ─────────────────────────────────────────
    // Employee menu and Admin menu look different.
    // So we declare it here but do NOT write the body.
    // Every child class MUST provide its own version.
    public abstract void showMenu();
}
