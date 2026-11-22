package com.ecommerce.dto;

import lombok.Data;

import java.util.List;

@Data
public class CartLookupResponse {

    private Long id;
    private List<CartItemLookupResponse> items;
}
