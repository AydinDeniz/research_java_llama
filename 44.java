// Product Catalog Microservice

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class ProductCatalogMicroservice {

    @GetMapping("/products")
    public List<Product> getProducts() {
        // Return a list of products
        return Arrays.asList(
                new Product("Product 1", "Description 1", 10.99),
                new Product("Product 2", "Description 2", 9.99)
        );
    }

    public static void main(String[] args) {
        SpringApplication.run(ProductCatalogMicroservice.class, args);
    }
}

// Order Processing Microservice

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class OrderProcessingMicroservice {

    @PostMapping("/orders")
    public Order placeOrder(@RequestBody Order order) {
        // Process the order
        order.setStatus("PLACED");
        return order;
    }

    public static void main(String[] args) {
        SpringApplication.run(OrderProcessingMicroservice.class, args);
    }
}

// User Authentication Microservice

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class UserAuthenticationMicroservice {

    @PostMapping("/login")
    public User login(@RequestBody User user) {
        // Authenticate the user
        user.setAuthenticated(true);
        return user;
    }

    public static void main(String[] args) {
        SpringApplication.run(UserAuthenticationMicroservice.class, args);
    }
}

// Payment Integration Microservice

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class PaymentIntegrationMicroservice {

    @PostMapping("/pay")
    public Payment pay(@RequestBody Payment payment) {
        // Process the payment
        payment.setStatus("PAID");
        return payment;
    }

    public static void main(String[] args) {
        SpringApplication.run(PaymentIntegrationMicroservice.class, args);
    }
}

// API Gateway

import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiGatewayConfig {

    @Bean
    public RouteLocatorBuilder routes() {
        return RouteLocatorBuilder.builder()
                .route("product-catalog", r -> r.path("/products").uri("http://product-catalog-microservice:8080"))
                .route("order-processing", r -> r.path("/orders").uri("http://order-processing-microservice:8080"))
                .route("user-authentication", r -> r.path("/login").uri("http://user-authentication-microservice:8080"))
                .route("payment-integration", r -> r.path("/pay").uri("http://payment-integration-microservice:8080"));
    }
}