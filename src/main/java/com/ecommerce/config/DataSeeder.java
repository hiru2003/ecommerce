package com.ecommerce.config;

import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Populates the database with sample products on startup if the table is empty.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final ProductRepository productRepository;

    public DataSeeder(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            List<Product> sampleProducts = List.of(
                    new Product("Gaming Headset", "Wireless RGB surround sound gaming headset", new BigDecimal("99.99"), 25),
                    new Product("Mechanical Keyboard", "Tactile RGB mechanical keyboard with hot-swappable switches", new BigDecimal("79.50"), 40),
                    new Product("Wireless Mouse", "Ergonomic lightweight wireless gaming mouse", new BigDecimal("49.99"), 60),
                    new Product("27-inch Monitor", "144Hz IPS QHD gaming and productivity monitor", new BigDecimal("299.00"), 12),
                    new Product("USB-C Hub", "7-in-1 aluminum USB-C hub with HDMI and PD charging", new BigDecimal("34.99"), 50)
            );
            productRepository.saveAll(sampleProducts);
            log.info("Seeded {} sample products into the database.", sampleProducts.size());
        }
    }
}
