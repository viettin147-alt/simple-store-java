package com.example.simplestore.config;

import java.math.BigDecimal;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.simplestore.category.Category;
import com.example.simplestore.category.CategoryRepository;
import com.example.simplestore.product.Product;
import com.example.simplestore.product.ProductRepository;
import com.example.simplestore.user.RoleRepository;
import com.example.simplestore.user.User;
import com.example.simplestore.user.UserRepository;

@Component
@Order(20)
public class DemoDataInitializer implements CommandLineRunner {

    private static final String DEMO_EMAIL = "demo@simplestore.local";
    private static final String DEMO_PASSWORD = "Demo123!";

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataInitializer(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedCategories();
        seedProducts();
        seedDemoUser();
    }

    private void seedCategories() {
        if (categoryRepository.count() > 0) {
            return;
        }

        createCategory("Electronics", "Electronic devices and accessories");
        createCategory("Clothing", "Fashion and apparel");
        createCategory("Books", "Books and educational materials");
        createCategory("Home & Garden", "Home and garden products");
    }

    private void seedProducts() {
        if (productRepository.count() > 0) {
            return;
        }

        Map<String, Category> categories = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(Category::getName, Function.identity()));

        createProduct("Wireless Headphones", "Premium wireless headphones with noise cancellation", "199.99", 50, categories.get("Electronics"), "/images/products/headphones.jpg");
        createProduct("Smartphone Pro", "Latest flagship smartphone with advanced camera", "999.99", 30, categories.get("Electronics"), "/images/products/smartphone.jpg");
        createProduct("Laptop Ultra", "High-performance ultrabook for professionals", "1499.99", 20, categories.get("Electronics"), "/images/products/laptop.jpg");
        createProduct("Smart Watch", "Feature-rich smartwatch with health monitoring", "299.99", 40, categories.get("Electronics"), "/images/products/smartwatch.jpg");
        createProduct("Classic T-Shirt", "Comfortable cotton t-shirt in various colors", "29.99", 100, categories.get("Clothing"), "/images/products/tshirt.jpg");
        createProduct("Denim Jeans", "Premium quality denim jeans", "79.99", 75, categories.get("Clothing"), "/images/products/jeans.jpg");
        createProduct("ASP.NET Core in Action", "Complete guide to building web apps with ASP.NET Core", "49.99", 60, categories.get("Books"), "/images/products/aspnet-book.jpg");
        createProduct("Clean Code", "A Handbook of Agile Software Craftsmanship", "39.99", 55, categories.get("Books"), "/images/products/clean-code.jpg");
        createProduct("Garden Tool Set", "Complete set of essential garden tools", "89.99", 35, categories.get("Home & Garden"), "/images/products/garden-tools.jpg");
        createProduct("Indoor Plant Kit", "Starter kit for indoor plants with pots and soil", "34.99", 45, categories.get("Home & Garden"), "/images/products/plant-kit.jpg");
    }

    private void seedDemoUser() {
        if (userRepository.existsByEmailIgnoreCase(DEMO_EMAIL)) {
            return;
        }

        var userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("ROLE_USER is not configured."));

        User user = new User();
        user.setEmail(DEMO_EMAIL);
        user.setFullName("Demo User");
        user.setPassword(passwordEncoder.encode(DEMO_PASSWORD));
        user.setEnabled(true);
        user.setAccountLocked(false);
        user.getRoles().add(userRole);
        userRepository.save(user);
    }

    private void createCategory(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        categoryRepository.save(category);
    }

    private void createProduct(String name, String description, String price, int stock, Category category, String imageUrl) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setStock(stock);
        product.setCategory(category);
        product.setImageUrl(imageUrl);
        productRepository.save(product);
    }
}
