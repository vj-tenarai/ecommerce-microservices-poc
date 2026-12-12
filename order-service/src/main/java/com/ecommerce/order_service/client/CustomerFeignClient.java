package com.ecommerce.order_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "customer-service")
public interface CustomerFeignClient {

    @GetMapping("/api/customers/{id}")
    void getCustomerById(
            @PathVariable("id") UUID customerId
    );
}
