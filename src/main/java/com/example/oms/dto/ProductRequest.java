package com.example.oms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductRequest {
    @NotBlank
    private String name;
    private String description;
    @DecimalMin("0.01")
    private BigDecimal price;
    private Integer stockQuantity;
    private String sku;
}
