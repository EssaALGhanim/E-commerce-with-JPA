package com.example.ecommercewithjpa.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.Check;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
@Entity
public class MerchantStock {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Integer id;


    @NotNull(message = "stock is required")
    @Column(columnDefinition = "int not null")
    private int stock;

    @NotNull(message = "product id is required")
    @Column(columnDefinition = "int not null")
    private Integer product_id;

    @NotNull(message = "merchant id is required")
    @Column(columnDefinition = "int not null")
    private Integer merchant_id;
}

