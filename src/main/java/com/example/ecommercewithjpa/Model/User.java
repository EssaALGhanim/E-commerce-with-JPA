package com.example.ecommercewithjpa.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.Check;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
@Entity
@Check(constraints = "balance > 0 AND " +
        "LOWER(role) IN ('admin', 'customer') AND " +
        "LOWER(title) IN ('mr', 'mrs', 'miss', 'eng') AND " +
        "otp_tries >= 0 AND otps >= 0 AND " +
        "LENGTH(password) >= 7 AND " +
        "LENGTH(username) >= 4")

public class User {


    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "Username is required")
    @Size(min = 6,max = 30, message = "Username must be from 6 to 30 characters long")
    @Column(columnDefinition = "varchar(30) not null")
    private String username;

    @NotEmpty(message = "Password is required")
    @Size(min = 8,max = 30, message = "Password must be from 8 to 30 characters long")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$" , message = "Password must contain at least one letter and one number")
    @Column(columnDefinition = "varchar(30) not null")
    private String password;

    @NotEmpty(message = "Email is required")
    @Email(message = "Email is not valid")
    @Column(columnDefinition = "varchar(255) not null")
    @Size(max = 255, message = "Email must be less than 255 characters long")
    private String email;

    @NotEmpty(message = "Role is required")
    @Pattern(regexp = "(?i)^(ADMIN|CUSTOMER)$" , message = "Role must be ADMIN or CUSTOMER")
    @Column(columnDefinition = "varchar(8) not null")
    private String role;

    @NotEmpty(message = "Title is required")
    @Pattern(regexp = "(?i)^(Mr|Mrs|Miss|Eng)$" , message = "Title must be Mr, Mrs, Miss or Eng")
    @Column(columnDefinition = "varchar(4) not null")
    private String title;

    @NotNull(message = "Balance is required")
    @Positive(message = "Balance must be positive")
    @Column(columnDefinition = "double not null")
    private Double balance;

    @NotNull(message = "Is subscribed is required")
    @Column(columnDefinition = "boolean not null")
    private Boolean is_subscribed = false;

    @NotEmpty(message = "User location is required")
    @Size(max = 255, message = "User location must be 255 characters long at most")
    @Column(columnDefinition = "varchar(255) not null")
    private String userLocation;




    @Column(columnDefinition = "int")
    private Integer otp;
    @Column(columnDefinition = "int")
    private Integer otp_tries = 0;
    @Column(columnDefinition = "int")
    private Integer otps = 1;
    @Column(columnDefinition = "boolean not null")
    private Boolean is_verified = false;
}
