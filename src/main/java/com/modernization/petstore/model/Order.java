package com.modernization.petstore.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Document(collection = "orders")
public class Order {

    @Id
    private String id;

    @Indexed
    private String username;

    private Instant orderDate;
    private String status;
    private BigDecimal totalPrice;
    private Customer.ContactInfo shippingAddress;
    private Customer.ContactInfo billingAddress;
    private Customer.CreditCard creditCard;
    private List<OrderLineItem> lineItems;

    public record OrderLineItem(
            int lineNumber,
            String itemId,
            String productId,
            String description,
            int quantity,
            BigDecimal unitPrice
    ) {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public Instant getOrderDate() { return orderDate; }
    public void setOrderDate(Instant orderDate) { this.orderDate = orderDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public Customer.ContactInfo getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(Customer.ContactInfo shippingAddress) { this.shippingAddress = shippingAddress; }
    public Customer.ContactInfo getBillingAddress() { return billingAddress; }
    public void setBillingAddress(Customer.ContactInfo billingAddress) { this.billingAddress = billingAddress; }
    public Customer.CreditCard getCreditCard() { return creditCard; }
    public void setCreditCard(Customer.CreditCard creditCard) { this.creditCard = creditCard; }
    public List<OrderLineItem> getLineItems() { return lineItems; }
    public void setLineItems(List<OrderLineItem> lineItems) { this.lineItems = lineItems; }
}