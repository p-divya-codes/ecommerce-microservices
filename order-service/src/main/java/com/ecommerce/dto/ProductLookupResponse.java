package com.ecommerce.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductLookupResponse {

    private Long id;
    private String name;
    private String description;
    private String category;
    private BigDecimal price;
    private Integer stockQuantity;
}
