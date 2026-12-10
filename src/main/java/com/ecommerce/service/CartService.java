package com.ecommerce.service;

import com.ecommerce.dto.CartItemRequest;
import com.ecommerce.dto.CartResponse;
import com.ecommerce.dto.DtoMapper;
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

    public CartResponse getCartByUserId(Long userId) {
        return DtoMapper.toCartResponse(getOrCreateCartEntity(userId));
    }

    public CartResponse addItemToCart(Long userId, CartItemRequest request) {
        int quantity = request.quantity();
        if (quantity < 1) {
            throw new BadRequestException("Quantity must be at least 1");
        }

        Cart cart = getOrCreateCartEntity(userId);
        Product product = productService.getProductEntityById(request.productId());

        Optional<CartItem> existingItemOpt = findCartItem(cart, product.getId());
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

        return DtoMapper.toCartResponse(cartRepository.save(cart));
    }

    public CartResponse updateItemQuantity(Long userId, Long productId, int quantity) {
        Cart cart = getOrCreateCartEntity(userId);
        CartItem item = findCartItem(cart, productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product id " + productId + " is not in the cart"));

        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            Product product = productService.getProductEntityById(productId);
            if (quantity > product.getStockQuantity()) {
                throw new BadRequestException(
                        "Insufficient stock for product '" + product.getName()
                                + "'. Available: " + product.getStockQuantity());
            }
            item.setQuantity(quantity);
        }

        return DtoMapper.toCartResponse(cartRepository.save(cart));
    }

    public CartResponse removeItemFromCart(Long userId, Long productId) {
        Cart cart = getOrCreateCartEntity(userId);
        CartItem item = findCartItem(cart, productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product id " + productId + " is not in the cart"));
        cart.getItems().remove(item);
        return DtoMapper.toCartResponse(cartRepository.save(cart));
    }

    public CartResponse clearCart(Long userId) {
        Cart cart = getOrCreateCartEntity(userId);
        cart.getItems().clear();
        return DtoMapper.toCartResponse(cartRepository.save(cart));
    }

    private Cart getOrCreateCartEntity(Long userId) {
        User user = userService.getUserEntityById(userId);
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(new Cart(user)));
    }

    private Optional<CartItem> findCartItem(Cart cart, Long productId) {
        return cart.getItems().stream()
                .filter(item -> item.getProduct() != null && productId.equals(item.getProduct().getId()))
                .findFirst();
    }
}
