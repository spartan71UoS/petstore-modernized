package com.modernization.petstore.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Document(collection = "products")
public class Product {

    @Id
    private String id;

    @Indexed
    private String categoryId;

    @TextIndexed(weight = 3)
    private String name;

    @TextIndexed
    private String description;

    private String imageUrl;
    private Map<String, LocalizedDetail> localizations = new HashMap<>();
    private List<ProductItem> items = new ArrayList<>();

    public record LocalizedDetail(String name, String description, String imageUrl) {}

    public record ProductItem(
            String itemId,
            BigDecimal listPrice,
            BigDecimal unitCost,
            int inventoryCount,
            String attribute1,
            String imageUrl,
            Map<String, String> localizedAttributes
    ) {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Map<String, LocalizedDetail> getLocalizations() { return localizations; }
    public void setLocalizations(Map<String, LocalizedDetail> localizations) { this.localizations = localizations; }
    public List<ProductItem> getItems() { return items; }
    public void setItems(List<ProductItem> items) { this.items = items; }
}