package com.ecommerce.service;

import com.ecommerce.client.CartClient;
import com.ecommerce.client.ProductClient;
import com.ecommerce.client.UserClient;
import com.ecommerce.dto.*;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.entity.PurchaseOrder;
import com.ecommerce.event.OrderCreatedEvent;
import com.ecommerce.exception.*;
import com.ecommerce.repository.PurchaseOrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;

    private final UserClient userClient;

    private final CartClient cartClient;

    private final ProductClient productClient;

    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public PurchaseOrderResponse createOrder(String loggedInEmail, String token) {

        // 1. Get user details
        UserLookupResponse user = userClient.getUserByEmail(loggedInEmail);

        // 2. Get cart items
        CartLookupResponse cart = cartClient.getCartItems(token);

        // 3. Check whether cart is empty
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new CartEmptyException(
                    "Cannot create an order with an empty cart"
            );
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        List<OrderItem> orderItems = new ArrayList<>();

        // Store product details for later use
        List<ProductLookupResponse> products = new ArrayList<>();

        // 4. First loop: Validate stock for ALL products
        for (CartItemLookupResponse cartItem : cart.getItems()) {

            ProductLookupResponse product =
                    productClient.getProductById(cartItem.getProductId());

            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + product.getName()
                );
            }

            products.add(product);
        }

        // 5. Second loop: Deduct stock and prepare order items
        for (int i = 0; i < cart.getItems().size(); i++) {

            CartItemLookupResponse cartItem = cart.getItems().get(i);

            ProductLookupResponse product = products.get(i);

            // Deduct product stock
            productClient.updateStock(
                    product.getId(),
                    cartItem.getQuantity()
            );

            // Calculate subtotal
            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            totalAmount = totalAmount.add(subtotal);

            // Create order item
            OrderItem orderItem = OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .price(product.getPrice())
                    .quantity(cartItem.getQuantity())
                    .subtotal(subtotal)
                    .build();

            orderItems.add(orderItem);
        }

        // 6. Create purchase order
        PurchaseOrder purchaseOrder = PurchaseOrder.builder()
                .userId(user.getId())
                .totalAmount(totalAmount)
                .status(OrderStatus.PENDING)
                .orderItems(orderItems)
                .build();

        // 7. Set parent order in each order item
        orderItems.forEach(item -> item.setOrder(purchaseOrder));

        // 8. Save order (cascade saves its items)
        PurchaseOrder savedOrder =
                purchaseOrderRepository.save(purchaseOrder);

        // 9. Clear cart
        cartClient.clearCart(token);

        eventPublisher.publishEvent(
                new OrderCreatedEvent(
                        savedOrder.getId(),
                        savedOrder.getUserId(),
                        loggedInEmail,
                        savedOrder.getTotalAmount(),
                        savedOrder.getStatus().name()
                )
        );

        // 10. Return order response
        return mapToResponse(savedOrder);
    }

    public PurchaseOrderResponse getOrderById(Long orderId, String loggedInEmail) {

        UserLookupResponse user = userClient.getUserByEmail(loggedInEmail);

        PurchaseOrder order = purchaseOrderRepository
                .findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found with id: " + orderId
                ));

        // Convert entity into response DTO
        return mapToResponse(order);
    }

    public Page<PurchaseOrderResponse> getMyOrders(String loggedInEmail, Pageable pageable) {

        UserLookupResponse user = userClient.getUserByEmail(loggedInEmail);

        Page<PurchaseOrder> orders =  purchaseOrderRepository.findByUserId(user.getId(), pageable);

        return orders.map(this::mapToResponse);
    }

    @Transactional
    public PurchaseOrderResponse cancelOrder(Long orderId, String loggedInEmail) {

        UserLookupResponse user = userClient.getUserByEmail(loggedInEmail);

        PurchaseOrder order = purchaseOrderRepository
                .findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found with id: " + orderId
                ));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new OrderCannotBeCancelledException(
                    "Only pending orders can be cancelled"
            );
        }

        for (OrderItem item : order.getOrderItems()) {

            productClient.restockProduct(item.getProductId(), item.getQuantity());
        }

        order.setStatus(OrderStatus.CANCELLED);

        PurchaseOrder cancelledOrder = purchaseOrderRepository.save(order);

        return mapToResponse(cancelledOrder);
    }

    public PurchaseOrderResponse updateOrderStatus(Long orderId, OrderStatus status) {

        PurchaseOrder order = purchaseOrderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found with id: " + orderId
                ));

        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new InvalidOrderStatusException(
                    "Cannot update an order that is " + order.getStatus()
            );
        }

        boolean validTransition =
                (order.getStatus() == OrderStatus.PENDING && status == OrderStatus.CONFIRMED) ||
                        (order.getStatus() == OrderStatus.CONFIRMED && status == OrderStatus.SHIPPED) ||
                        (order.getStatus() == OrderStatus.SHIPPED && status == OrderStatus.DELIVERED);

        if (!validTransition) {
            throw new InvalidOrderStatusException("Invalid order status transition from "
                    + order.getStatus() + " to " + status);
        }

        order.setStatus(status);

        PurchaseOrder updatedOrder = purchaseOrderRepository.save(order);

        return mapToResponse(updatedOrder);
    }

    public Page<PurchaseOrderResponse> getAllOrders(Pageable pageable) {

        Page<PurchaseOrder> orders =
                purchaseOrderRepository.findAll(pageable);

        return orders.map(this::mapToResponse);
    }

    private PurchaseOrderResponse mapToResponse(PurchaseOrder order) {

        List<OrderItemResponse> orderItems = order.getOrderItems()
                .stream()
                .map(item -> OrderItemResponse.builder()
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .price(item.getPrice())
                        .quantity(item.getQuantity())
                        .subtotal(item.getSubtotal())
                        .build())
                .toList();

        return PurchaseOrderResponse.builder()
                .id(order.getId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .orderItems(orderItems)
                .createdAt(order.getCreatedAt())
                .build();
    }
}
