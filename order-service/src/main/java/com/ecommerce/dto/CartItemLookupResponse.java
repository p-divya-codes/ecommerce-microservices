package com.ecommerce.dto;

import lombok.Data;

@Data
public class CartItemLookupResponse {

    private Long id;
    private Long productId;
    private Integer quantity;
}
