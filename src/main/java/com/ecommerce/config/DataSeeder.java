package com.ecommerce.config;

import com.ecommerce.model.Category;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.model.UserRole;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Populates the database with sample categories, products, and users on startup if empty.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Category audio = getOrCreateCategory("Audio", "Headsets, headphones, and speakers");
        Category peripherals = getOrCreateCategory("Peripherals", "Keyboards, mice, and input devices");
        Category monitors = getOrCreateCategory("Monitors", "Gaming and productivity displays");
        Category accessories = getOrCreateCategory("Accessories", "Hubs, cables, and desk accessories");

        if (productRepository.count() == 0) {
            List<Product> sampleProducts = List.of(
                    new Product("Gaming Headset", "Wireless RGB surround sound gaming headset", new BigDecimal("99.99"), 25, audio),
                    new Product("Mechanical Keyboard", "Tactile RGB mechanical keyboard with hot-swappable switches", new BigDecimal("79.50"), 40, peripherals),
                    new Product("Wireless Mouse", "Ergonomic lightweight wireless gaming mouse", new BigDecimal("49.99"), 60, peripherals),
                    new Product("27-inch Monitor", "144Hz IPS QHD gaming and productivity monitor", new BigDecimal("299.00"), 12, monitors),
                    new Product("USB-C Hub", "7-in-1 aluminum USB-C hub with HDMI and PD charging", new BigDecimal("34.99"), 50, accessories)
            );
            productRepository.saveAll(sampleProducts);
            log.info("Seeded {} sample products into the database.", sampleProducts.size());
        }

        if (userRepository.count() == 0) {
            List<User> sampleUsers = List.of(
                    new User("Admin User", "admin@ecommerce.com", passwordEncoder.encode("admin123"), "100 Main St, Colombo", UserRole.ADMIN),
                    new User("John Doe", "john@ecommerce.com", passwordEncoder.encode("john123"), "42 Galle Rd, Colombo", UserRole.CUSTOMER)
            );
            userRepository.saveAll(sampleUsers);
            log.info("Seeded {} sample users into the database.", sampleUsers.size());
        }
    }

    private Category getOrCreateCategory(String name, String description) {
        return categoryRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> categoryRepository.save(new Category(name, description)));
    }
}
