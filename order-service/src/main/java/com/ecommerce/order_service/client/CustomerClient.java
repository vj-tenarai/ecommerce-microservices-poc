package com.ecommerce.order_service.client;

import com.ecommerce.order_service.exception.CustomerNotFoundException;
import com.ecommerce.order_service.exception.DownstreamServiceException;

import feign.FeignException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CustomerClient {

    private final CustomerFeignClient customerFeignClient;

    public CustomerClient(
            CustomerFeignClient customerFeignClient) {
        this.customerFeignClient = customerFeignClient;
    }

    public void validateCustomer(UUID customerId) {

        try {

            customerFeignClient.getCustomerById(customerId);

        } catch (FeignException.NotFound ex) {

            throw new CustomerNotFoundException(
                    "Customer not found: " + customerId
            );

        } catch (FeignException ex) {

            throw new DownstreamServiceException(
                    "Unable to communicate with Customer Service"
            );
        }
    }
}
