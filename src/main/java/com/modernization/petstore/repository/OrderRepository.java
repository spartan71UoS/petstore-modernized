package com.modernization.petstore.repository;

import com.modernization.petstore.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface OrderRepository extends MongoRepository<Order, String> {
    List<Order> findByUsernameOrderByOrderDateDesc(String username);
}