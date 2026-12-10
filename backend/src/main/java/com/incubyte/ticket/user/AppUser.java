package com.incubyte.ticket.user;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="app_users", uniqueConstraints=@UniqueConstraint(columnNames="email"))
public class AppUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    @Column(nullable=false, unique=true) private String email;
    @Column(nullable=false) private String password;
    @Column(nullable=false) private String role="USER";
    @Column(nullable=false, updatable=false) private Instant createdAt=Instant.now();
    protected AppUser() {}
    public AppUser(String name,String email,String password,String role){this.name=name;this.email=email;this.password=password;this.role=role;}
    public Long getId(){return id;} public String getName(){return name;} public String getEmail(){return email;} public String getPassword(){return password;} public String getRole(){return role;} public Instant getCreatedAt(){return createdAt;}
}
