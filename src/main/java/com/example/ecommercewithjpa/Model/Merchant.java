package com.example.ecommercewithjpa.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.Check;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
@Entity
@Check(constraints = "sales_balance >= 0 AND " +
                     "LENGTH(name) >= 4")
public class Merchant {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "name is required")
    @Size(min = 4,max = 30, message = "Name must be from 4 to 30 characters long")
    @Column(columnDefinition = "varchar(30) not null")
    private String name;

    @NotEmpty(message = "Email is required")
    @Email(message = "Email is not valid")
    @Size(max = 255, message = "Email must be less than 255 characters long")
    @Column(columnDefinition = "varchar(255) not null")
    private String email;

    @PositiveOrZero(message = "Sales balance must be positive or zero")
    @Column(columnDefinition = "double not null")
    private Double sales_balance;
}
