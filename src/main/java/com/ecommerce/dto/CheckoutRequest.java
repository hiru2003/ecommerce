package com.ecommerce.dto;

import jakarta.validation.constraints.Size;

public record CheckoutRequest(
        @Size(max = 255, message = "Shipping address cannot exceed 255 characters")
        String shippingAddress
) {
}
