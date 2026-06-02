package com.services.com.RealUser.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "app_user")
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "full_name")
    private String fullName;
    @Column(unique = true,nullable = false)
    private String email;
    /* @Pattern(
         regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]+$",
         message = "Password must contain at least one letter and one number"
     )*/
    @Size(min = 4)
    private String password;
    @Enumerated(EnumType.STRING)
    private Role role;
    @Column(name = "is_active",nullable = false)
    private  Boolean isActive=true;
    @Column(name = "is_verified",nullable = false)
    private Boolean isVerified=true;
    private LocalDateTime createdAt;
    private   LocalDateTime updatedAt;

    @PrePersist
    public void onCreation(){
        this.createdAt=LocalDateTime.now();
    }
    @PreUpdate
    public void onUpdate(){
        this.updatedAt=LocalDateTime.now();
    }

}
