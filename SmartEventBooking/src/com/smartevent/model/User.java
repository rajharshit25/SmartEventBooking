package com.smartevent.model;

/**
 * OOP Model: Represents a registered User / Participant.
 */
public class User {

    private int    id;
    private String name;
    private String email;
    private String phone;

    public User() {}

    public User(String name, String email, String phone) {
        this.name  = name;
        this.email = email;
        this.phone = phone;
    }

    public int    getId()            { return id; }
    public void   setId(int id)      { this.id = id; }

    public String getName()          { return name; }
    public void   setName(String n)  { this.name = n; }

    public String getEmail()         { return email; }
    public void   setEmail(String e) { this.email = e; }

    public String getPhone()         { return phone; }
    public void   setPhone(String p) { this.phone = p; }

    @Override
    public String toString() { return name + " <" + email + ">"; }
}
