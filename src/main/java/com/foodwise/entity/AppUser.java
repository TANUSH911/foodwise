package com.foodwise.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Someone who can sign in to FoodWise. Maps to the SQL table {@code app_user}.
 * Only a salted hash of the password is stored, never the password itself.
 */
@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Lower-case login name, unique. */
    @Column(nullable = false, unique = true, length = 40)
    private String username;

    /** Name shown in the app, e.g. "Bhavana". */
    @Column(nullable = false, length = 60)
    private String displayName;

    @Column(nullable = false, length = 200)
    private String passwordHash;

    protected AppUser() {
    }

    public AppUser(String username, String displayName, String passwordHash) {
        this.username = username;
        this.displayName = displayName;
        this.passwordHash = passwordHash;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getDisplayName() { return displayName; }
    public String getPasswordHash() { return passwordHash; }
}
