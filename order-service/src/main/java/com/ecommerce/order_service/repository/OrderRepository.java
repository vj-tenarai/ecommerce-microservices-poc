package com.ecommerce.order_service.repository;

import com.ecommerce.order_service.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<CustomerOrder, UUID> {

    List<CustomerOrder> findByCustomerId(UUID customerId);
}
