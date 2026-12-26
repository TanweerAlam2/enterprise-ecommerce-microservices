package com.example.auth;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="users", uniqueConstraints=@UniqueConstraint(columnNames="email"))
public class UserAccount {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    @Column(nullable=false, unique=true) private String email;
    @Column(nullable=false) private String passwordHash;
    @Column(nullable=false) private String role = "CUSTOMER";
    private Instant createdAt = Instant.now();
    protected UserAccount() {}
    public UserAccount(String name, String email, String passwordHash) {
        this.name=name; this.email=email; this.passwordHash=passwordHash;
    }
    public Long getId(){return id;} public String getName(){return name;}
    public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;}
    public String getRole(){return role;} public Instant getCreatedAt(){return createdAt;}
}
