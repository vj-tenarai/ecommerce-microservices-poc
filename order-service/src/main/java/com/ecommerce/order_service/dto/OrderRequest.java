package com.ecommerce.order_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.UUID;

public record OrderRequest(

    @NotNull(message = "Customer ID is required")
    UUID customerId,

    @NotEmpty(message = "At least one order item is required")
    List<@Valid OrderItemRequest> items

) {
}
