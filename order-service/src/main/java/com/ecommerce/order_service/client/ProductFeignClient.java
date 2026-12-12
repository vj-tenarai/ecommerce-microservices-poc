package com.ecommerce.order_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.util.UUID;

@FeignClient(name = "product-service")
public interface ProductFeignClient {

    @GetMapping("/api/products/{id}")
    ProductDetails getProductById(
            @PathVariable("id") UUID productId
    );

    record ProductDetails(
            UUID id,
            String name,
            BigDecimal price,
            Integer stockQuantity
    ) {
    }
}
