package com.modernization.petstore;

import com.modernization.petstore.cart.ShoppingCart;
import com.modernization.petstore.model.Order;
import com.modernization.petstore.model.Product;
import com.modernization.petstore.order.CheckoutService;
import com.modernization.petstore.repository.CustomerRepository;
import com.modernization.petstore.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class PetstoreApplicationTests {

	@Container
	static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:8.0");

	@DynamicPropertySource
	static void setProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
	}

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private CheckoutService checkoutService;

	@Test
	void shouldSeedCatalogAndCompleteCheckoutParity() {
		assertThat(productRepository.count()).isEqualTo(16);
		assertThat(customerRepository.findByUsername("j2ee")).isPresent();

		Product sampleProduct = productRepository.findAll().getFirst();
		ShoppingCart cart = new ShoppingCart();
		cart.addItem(sampleProduct, sampleProduct.getItems().getFirst());

		Order order = checkoutService.placeOrder("j2ee", cart);
		assertThat(order.getId()).startsWith("ORD-");
		assertThat(order.getStatus()).isEqualTo("SUBMITTED");
		assertThat(cart.isEmpty()).isTrue();
	}
}