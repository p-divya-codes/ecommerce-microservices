package com.ecommerce.controller;

import com.ecommerce.dto.PurchaseOrderResponse;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.repository.PurchaseOrderRepository;
import com.ecommerce.service.PurchaseOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService  purchaseOrderService;

    @PostMapping
    public ResponseEntity<PurchaseOrderResponse> createOrder(Authentication authentication, @RequestHeader("Authorization") String token) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(purchaseOrderService.createOrder(authentication.getName(), token));

    }

    @GetMapping("/{orderId}")
    public ResponseEntity<PurchaseOrderResponse> getOrderById(@PathVariable Long orderId, Authentication authentication) {

        return ResponseEntity.ok(purchaseOrderService.getOrderById(orderId, authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<Page<PurchaseOrderResponse>> getMyOrders(Authentication authentication,
                                                                   @RequestParam(defaultValue = "1") int page,
                                                                   @RequestParam(defaultValue = "10") int size,
                                                                   @RequestParam(defaultValue = "createdAt,desc") String sort) {

        String[] sortParams = sort.split(",");
        Sort.Direction direction = Sort.Direction.fromString(sortParams[1]);

        Pageable pageable = PageRequest.of(
                page - 1,
                size,
                Sort.by(direction, sortParams[0])
        );

        return ResponseEntity.ok(
                purchaseOrderService.getMyOrders(
                        authentication.getName(), pageable));
    }

    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<PurchaseOrderResponse> cancelOrder(@PathVariable Long orderId, Authentication authentication) {

        return ResponseEntity.ok(purchaseOrderService.cancelOrder(orderId, authentication.getName()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{orderId}/status")
    public ResponseEntity<PurchaseOrderResponse> updateOrderStatus(@PathVariable Long orderId, @RequestParam OrderStatus status) {

        return ResponseEntity.ok(purchaseOrderService.updateOrderStatus(orderId, status));
    }

    @GetMapping("/admin/orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<PurchaseOrderResponse>> getAllOrders(@RequestParam(defaultValue = "1") int page,
                                                                    @RequestParam(defaultValue = "10") int size,
                                                                    @RequestParam(defaultValue = "createdAt,desc") String sort) {

        String[] sortParams = sort.split(",");
        Sort.Direction direction = Sort.Direction.fromString(sortParams[1]);

        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(direction, sortParams[0]));

        return ResponseEntity.ok(purchaseOrderService.getAllOrders(pageable));
    }
}
