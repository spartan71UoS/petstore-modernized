package com.modernization.petstore.repository;

import com.modernization.petstore.model.Product;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends MongoRepository<Product, String> {
    List<Product> findByCategoryIdIgnoreCase(String categoryId);
    List<Product> findAllBy(TextCriteria criteria);
    Optional<Product> findByItemsItemId(String itemId);
}