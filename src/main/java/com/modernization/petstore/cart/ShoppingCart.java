package com.modernization.petstore.cart;

import com.modernization.petstore.model.Product;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@SessionScope
public class ShoppingCart {

    public static class CartItem {
        private final String itemId;
        private final String productId;
        private final String description;
        private final BigDecimal unitPrice;
        private int quantity;

        public CartItem(String itemId, String productId, String description, BigDecimal unitPrice, int quantity) {
            this.itemId = itemId;
            this.productId = productId;
            this.description = description;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
        }

        public String getItemId() { return itemId; }
        public String getProductId() { return productId; }
        public String getDescription() { return description; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public BigDecimal getTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
    }

    private final Map<String, CartItem> items = new LinkedHashMap<>();

    public void addItem(Product product, Product.ProductItem sku) {
        items.compute(sku.itemId(), (id, existing) -> {
            if (existing == null) {
                String desc = (sku.attribute1() != null && !sku.attribute1().isBlank())
                        ? sku.attribute1() + " " + product.getName()
                        : product.getName();
                return new CartItem(sku.itemId(), product.getId(), desc, sku.listPrice(), 1);
            }
            existing.setQuantity(existing.getQuantity() + 1);
            return existing;
        });
    }

    public void removeItem(String itemId) { items.remove(itemId); }
    public Collection<CartItem> getItems() { return items.values(); }
    public boolean isEmpty() { return items.isEmpty(); }
    public void clear() { items.clear(); }

    public BigDecimal getSubTotal() {
        return items.values().stream()
                .map(CartItem::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}