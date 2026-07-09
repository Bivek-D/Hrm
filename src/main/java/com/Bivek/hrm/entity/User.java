package com.Bivek.hrm.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;
    
    @Column(nullable = false)
    private String password;
    

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String role;


}
