package com.modernization.petstore.web;

import com.modernization.petstore.model.Customer;
import com.modernization.petstore.repository.CustomerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterForm() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String email,
            @RequestParam(defaultValue = "en_US") String preferredLocale,
            Model model) {

        if (customerRepository.findByUsername(username).isPresent()) {
            model.addAttribute("error", "Username already exists.");
            return "register";
        }

        Customer.Address address = new Customer.Address(
                "123 Main St", "", "San Jose", "CA", "95110", "USA"
        );
        Customer.ContactInfo contactInfo = new Customer.ContactInfo(
                firstName, lastName, email, "555-0100", address
        );
        Customer.Profile profile = new Customer.Profile(
                preferredLocale, "BIRDS", true, true
        );
        Customer.CreditCard creditCard = new Customer.CreditCard(
                "9999-9999-9999-9999", "Visa", "12", "2028"
        );

        Customer customer = new Customer();
        customer.setUsername(username);
        customer.setPasswordHash(passwordEncoder.encode(password));
        customer.setAccountStatus("ACTIVE");
        customer.setContactInfo(contactInfo);
        customer.setProfile(profile);
        customer.setCreditCard(creditCard);

        customerRepository.save(customer);

        return "redirect:/login?registered";
    }
}