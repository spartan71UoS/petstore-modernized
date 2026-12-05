package com.modernization.petstore.order;

import com.modernization.petstore.model.Order;

public interface OrderSubmissionPort {
    void publishOrderSubmitted(Order order);
}