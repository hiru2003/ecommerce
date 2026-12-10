package com.ecommerce.security;

import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Authorization helper used in @PreAuthorize expressions to enforce resource ownership.
 */
@Component("authGuard")
public class AuthGuard {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public AuthGuard(UserRepository userRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public boolean isSelf(Long userId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || userId == null) {
            return false;
        }
        String email = authentication.getName();
        return userRepository.findByEmailIgnoreCase(email)
                .map(user -> userId.equals(user.getId()))
                .orElse(false);
    }

    public boolean canAccessOrder(Long orderId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || orderId == null) {
            return false;
        }
        String email = authentication.getName();
        return orderRepository.findById(orderId)
                .map(order -> order.getUser() != null && email.equalsIgnoreCase(order.getUser().getEmail()))
                .orElse(true); // Let service throw 404 ResourceNotFoundException if order doesn't exist
    }
}
