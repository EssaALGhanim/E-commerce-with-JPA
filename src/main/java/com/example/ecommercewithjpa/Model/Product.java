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
@Check(constraints = "number_of_purchases >= 0 AND " +
        "price > 0 AND " +
        "LENGTH(name) >= 4")
public class Product {


    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "name is required")
    @Size(min = 4,max = 30, message = "Name must be from 4 to 30 characters long")
    @Column(columnDefinition = "varchar(30) not null")
    private String name;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    @Column(columnDefinition = "double not null")
    private Double price;

    @NotNull(message = "Category id is required")
    @Column(columnDefinition = "int not null")
    private Integer category_id;

    @NotEmpty(message = "Warehouse location is required")
    @Size(max = 255, message = "Warehouse location must be 255 characters long at most")
    @Column(columnDefinition = "varchar(255) not null")
    private String warehouse_location;

    @PositiveOrZero(message = "Number of purchases must be positive or zero")
    @Column(columnDefinition = "int not null")
    private Integer number_of_purchases = 0;
}
