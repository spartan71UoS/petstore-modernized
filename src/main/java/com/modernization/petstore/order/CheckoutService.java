package com.modernization.petstore.order;

import com.modernization.petstore.cart.ShoppingCart;
import com.modernization.petstore.model.Customer;
import com.modernization.petstore.model.Order;
import com.modernization.petstore.repository.CustomerRepository;
import com.modernization.petstore.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CheckoutService implements OrderSubmissionPort {

    private static final Logger log = LoggerFactory.getLogger(CheckoutService.class);

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    public CheckoutService(OrderRepository orderRepository, CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
    }

    public Order placeOrder(String username, ShoppingCart cart) {
        if (cart.isEmpty()) {
            throw new IllegalStateException("Cannot place order with an empty shopping cart.");
        }

        Customer customer = customerRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + username));

        List<Order.OrderLineItem> lineItems = new ArrayList<>();
        int lineNum = 1;
        for (ShoppingCart.CartItem ci : cart.getItems()) {
            lineItems.add(new Order.OrderLineItem(
                    lineNum++, ci.getItemId(), ci.getProductId(),
                    ci.getDescription(), ci.getQuantity(), ci.getUnitPrice()
            ));
        }

        Order order = new Order();
        order.setId("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setUsername(username);
        order.setOrderDate(Instant.now());
        order.setStatus("SUBMITTED");
        order.setTotalPrice(cart.getSubTotal());
        order.setShippingAddress(customer.getContactInfo());
        order.setBillingAddress(customer.getContactInfo());
        order.setCreditCard(customer.getCreditCard());
        order.setLineItems(lineItems);

        Order saved = orderRepository.save(order);
        publishOrderSubmitted(saved);
        cart.clear();
        return saved;
    }

    @Override
    public void publishOrderSubmitted(Order order) {
        log.info("[OPC Boundary Event] PurchaseOrder {} submitted for user {} (total={})",
                order.getId(), order.getUsername(), order.getTotalPrice());
    }
}