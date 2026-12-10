package com.ecommerce.service;

import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.Cart;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.repository.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final UserService userService;
    private final ProductService productService;

    public CartService(CartRepository cartRepository, UserService userService, ProductService productService) {
        this.cartRepository = cartRepository;
        this.userService = userService;
        this.productService = productService;
    }

    public Cart getCartByUserId(Long userId) {
        User user = userService.getUserById(userId);
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(new Cart(user)));
    }

    public Cart addItemToCart(Long userId, Long productId, int quantity) {
        if (quantity < 1) {
            throw new BadRequestException("Quantity must be at least 1");
        }

        Cart cart = getCartByUserId(userId);
        Product product = productService.getProductById(productId);

        Optional<CartItem> existingItemOpt = findCartItem(cart, productId);
        int newQuantity = existingItemOpt.map(item -> item.getQuantity() + quantity).orElse(quantity);

        if (newQuantity > product.getStockQuantity()) {
            throw new BadRequestException(
                    "Insufficient stock for product '" + product.getName()
                            + "'. Available: " + product.getStockQuantity());
        }

        if (existingItemOpt.isPresent()) {
            existingItemOpt.get().setQuantity(newQuantity);
        } else {
            cart.getItems().add(new CartItem(cart, product, quantity));
        }

        return cartRepository.save(cart);
    }

    public Cart updateItemQuantity(Long userId, Long productId, int quantity) {
        Cart cart = getCartByUserId(userId);
        CartItem item = findCartItem(cart, productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product id " + productId + " is not in the cart"));

        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            Product product = productService.getProductById(productId);
            if (quantity > product.getStockQuantity()) {
                throw new BadRequestException(
                        "Insufficient stock for product '" + product.getName()
                                + "'. Available: " + product.getStockQuantity());
            }
            item.setQuantity(quantity);
        }

        return cartRepository.save(cart);
    }

    public Cart removeItemFromCart(Long userId, Long productId) {
        Cart cart = getCartByUserId(userId);
        CartItem item = findCartItem(cart, productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product id " + productId + " is not in the cart"));
        cart.getItems().remove(item);
        return cartRepository.save(cart);
    }

    public Cart clearCart(Long userId) {
        Cart cart = getCartByUserId(userId);
        cart.getItems().clear();
        return cartRepository.save(cart);
    }

    private Optional<CartItem> findCartItem(Cart cart, Long productId) {
        return cart.getItems().stream()
                .filter(item -> item.getProduct() != null && productId.equals(item.getProduct().getId()))
                .findFirst();
    }
}
