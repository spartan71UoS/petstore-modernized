package com.modernization.petstore.web;

import com.modernization.petstore.cart.ShoppingCart;
import com.modernization.petstore.model.Order;
import com.modernization.petstore.model.Product;
import com.modernization.petstore.order.CheckoutService;
import com.modernization.petstore.repository.OrderRepository;
import com.modernization.petstore.repository.ProductRepository;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class StorefrontController {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final CheckoutService checkoutService;
    private final ShoppingCart shoppingCart;

    public StorefrontController(ProductRepository productRepository,
                                OrderRepository orderRepository,
                                CheckoutService checkoutService,
                                ShoppingCart shoppingCart) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.checkoutService = checkoutService;
        this.shoppingCart = shoppingCart;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("categories", List.of("FISH", "DOGS", "REPTILES", "CATS", "BIRDS"));
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("cartCount", shoppingCart.getItems().size());
        return "index";
    }

    @GetMapping("/category/{categoryId}")
    public String byCategory(@PathVariable String categoryId, Model model) {
        model.addAttribute("categories", List.of("FISH", "DOGS", "REPTILES", "CATS", "BIRDS"));
        model.addAttribute("selectedCategory", categoryId.toUpperCase());
        model.addAttribute("products", productRepository.findByCategoryIdIgnoreCase(categoryId));
        model.addAttribute("cartCount", shoppingCart.getItems().size());
        return "index";
    }

    @GetMapping("/search")
    public String search(@RequestParam String q, Model model) {
        TextCriteria criteria = TextCriteria.forDefaultLanguage().matchingAny(q);
        model.addAttribute("categories", List.of("FISH", "DOGS", "REPTILES", "CATS", "BIRDS"));
        model.addAttribute("query", q);
        model.addAttribute("products", productRepository.findAllBy(criteria));
        model.addAttribute("cartCount", shoppingCart.getItems().size());
        return "index";
    }

    @PostMapping("/cart/add/{itemId}")
    public String addToCart(@PathVariable String itemId) {
        productRepository.findByItemsItemId(itemId).ifPresent(product ->
                product.getItems().stream()
                        .filter(i -> i.itemId().equals(itemId))
                        .findFirst()
                        .ifPresent(sku -> shoppingCart.addItem(product, sku))
        );
        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String viewCart(Model model) {
        model.addAttribute("cart", shoppingCart);
        return "cart";
    }

    @PostMapping("/cart/remove/{itemId}")
    public String removeFromCart(@PathVariable String itemId) {
        shoppingCart.removeItem(itemId);
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(Authentication auth, Model model) {
        Order order = checkoutService.placeOrder(auth.getName(), shoppingCart);
        model.addAttribute("order", order);
        return "order-confirmation";
    }

    @GetMapping("/orders")
    public String myOrders(Authentication auth, Model model) {
        model.addAttribute("orders", orderRepository.findByUsernameOrderByOrderDateDesc(auth.getName()));
        return "orders";
    }

    @GetMapping("/api/catalog/products")
    @ResponseBody
    public List<Product> apiProducts(@RequestParam(required = false) String category) {
        return (category != null && !category.isBlank())
                ? productRepository.findByCategoryIdIgnoreCase(category)
                : productRepository.findAll();
    }

    @GetMapping("/api/orders")
    @ResponseBody
    public List<Order> apiOrders(Authentication auth) {
        return orderRepository.findByUsernameOrderByOrderDateDesc(auth.getName());
    }
}