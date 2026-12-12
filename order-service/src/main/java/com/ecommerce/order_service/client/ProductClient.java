package com.ecommerce.order_service.client;
import com.ecommerce.order_service.exception.DownstreamServiceException;
import com.ecommerce.order_service.exception.ProductNotFoundException;

import feign.FeignException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class ProductClient {

    private final ProductFeignClient productFeignClient;

    public ProductClient(
            ProductFeignClient productFeignClient) {
        this.productFeignClient = productFeignClient;
    }

    public ProductFeignClient.ProductDetails getProduct(UUID productId) {

        try {

            return productFeignClient.getProductById(productId);

        } catch (FeignException.NotFound ex) {

            throw new ProductNotFoundException(
                    "Product not found: " + productId
            );

        } catch (FeignException ex) {

            throw new DownstreamServiceException(
                    "Unable to communicate with Product Service"
            );
        }
        
    }

    public record ProductDetails(
            UUID id,
            String name,
            BigDecimal price,
            Integer stockQuantity
    ) {
    }
}