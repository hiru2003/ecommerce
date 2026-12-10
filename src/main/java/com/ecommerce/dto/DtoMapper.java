package com.ecommerce.dto;

import com.ecommerce.model.Cart;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Category;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;

import java.util.List;

/**
 * Centralizes Entity-to-DTO conversions so entities are not exposed directly by controllers.
 */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static CategoryResponse toCategoryResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }

    public static ProductResponse toProductResponse(Product product) {
        Category category = product.getCategory();
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null
        );
    }

    public static UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAddress(),
                user.getRole()
        );
    }

    public static CartItemResponse toCartItemResponse(CartItem item) {
        Product product = item.getProduct();
        return new CartItemResponse(
                item.getId(),
                product != null ? product.getId() : null,
                product != null ? product.getName() : null,
                product != null ? product.getPrice() : null,
                item.getQuantity(),
                item.getSubtotal()
        );
    }

    public static CartResponse toCartResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(DtoMapper::toCartItemResponse)
                .toList();
        return new CartResponse(
                cart.getId(),
                cart.getUser() != null ? cart.getUser().getId() : null,
                items,
                cart.getTotalAmount()
        );
    }

    public static OrderItemResponse toOrderItemResponse(OrderItem item) {
        Product product = item.getProduct();
        return new OrderItemResponse(
                item.getId(),
                product != null ? product.getId() : null,
                product != null ? product.getName() : null,
                item.getUnitPrice(),
                item.getQuantity(),
                item.getSubtotal()
        );
    }

    public static OrderResponse toOrderResponse(Order order) {
        User user = order.getUser();
        List<OrderItemResponse> items = order.getItems().stream()
                .map(DtoMapper::toOrderItemResponse)
                .toList();
        return new OrderResponse(
                order.getId(),
                user != null ? user.getId() : null,
                user != null ? user.getName() : null,
                order.getOrderDate(),
                order.getStatus(),
                order.getShippingAddress(),
                items,
                order.getTotalAmount()
        );
    }
}
