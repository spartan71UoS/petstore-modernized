package com.modernization.petstore.bootstrap;

import com.modernization.petstore.model.Customer;
import com.modernization.petstore.model.Product;
import com.modernization.petstore.repository.CustomerRepository;
import com.modernization.petstore.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);

    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseSeeder(ProductRepository productRepository,
                          CustomerRepository customerRepository,
                          PasswordEncoder passwordEncoder) {
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (productRepository.count() > 0 && customerRepository.count() > 0) {
            log.info("MongoDB already seeded ({} products, {} customers). Skipping XML import.",
                    productRepository.count(), customerRepository.count());
            return;
        }

        log.info("Seeding MongoDB from legacy Populate-UTF8.xml...");
        try (InputStream is = new ClassPathResource("data/Populate-UTF8.xml").getInputStream()) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", false);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);

            Document doc = factory.newDocumentBuilder().parse(is);
            doc.getDocumentElement().normalize();

            seedCatalog(doc);
            seedCustomers(doc);
        }
        log.info("Seeding complete: {} products, {} customers.",
                productRepository.count(), customerRepository.count());
    }

    private void seedCatalog(Document doc) {
        if (productRepository.count() > 0) return;

        // 1. Parse all <Product id="..." category="..."> elements
        Map<String, Product> productMap = new LinkedHashMap<>();
        NodeList prodNodes = doc.getElementsByTagName("Product");
        for (int i = 0; i < prodNodes.getLength(); i++) {
            Element prodEl = (Element) prodNodes.item(i);
            String productId = prodEl.getAttribute("id").trim();
            if (productId.isEmpty()) continue;

            Product product = new Product();
            product.setId(productId);
            product.setCategoryId(prodEl.getAttribute("category").trim());

            Map<String, Product.LocalizedDetail> localizations = new HashMap<>();
            NodeList prodDetails = prodEl.getElementsByTagName("ProductDetails");
            for (int k = 0; k < prodDetails.getLength(); k++) {
                Element detEl = (Element) prodDetails.item(k);
                String locale = normalizeLocale(detEl.getAttribute("xml:lang"));
                String name = getTagText(detEl, "Name");
                String desc = getTagText(detEl, "Description");
                String img = getTagText(detEl, "Image");
                localizations.put(locale, new Product.LocalizedDetail(name, desc, img));

                if ("en_US".equals(locale) || product.getName() == null) {
                    product.setName(name);
                    product.setDescription(desc);
                    product.setImageUrl(img);
                }
            }
            product.setLocalizations(localizations);
            productMap.put(productId, product);
        }

        // 2. Parse <Item id="..." product="..."> and embed into parent Product aggregate
        NodeList itemNodes = doc.getElementsByTagName("Item");
        for (int m = 0; m < itemNodes.getLength(); m++) {
            Element itemEl = (Element) itemNodes.item(m);
            String itemId = itemEl.getAttribute("id").trim();
            String parentProductId = itemEl.getAttribute("product").trim();
            Product parent = productMap.get(parentProductId);
            if (itemId.isEmpty() || parent == null) continue;

            BigDecimal listPrice = BigDecimal.ZERO;
            BigDecimal unitCost = BigDecimal.ZERO;
            String attr1 = "";
            String itemImg = parent.getImageUrl();
            Map<String, String> locAttrs = new HashMap<>();

            NodeList itemDetails = itemEl.getElementsByTagName("ItemDetails");
            for (int n = 0; n < itemDetails.getLength(); n++) {
                Element idetEl = (Element) itemDetails.item(n);
                String locale = normalizeLocale(idetEl.getAttribute("xml:lang"));

                // Combine multiple <Attribute> tags (e.g., "Large", "Cuddly")
                NodeList attrs = idetEl.getElementsByTagName("Attribute");
                List<String> attrValues = new ArrayList<>();
                for (int a = 0; a < attrs.getLength(); a++) {
                    String val = attrs.item(a).getTextContent().trim();
                    if (!val.isEmpty()) attrValues.add(val);
                }
                String combinedAttr = String.join(", ", attrValues);
                locAttrs.put(locale, combinedAttr);

                if ("en_US".equals(locale) || attr1.isEmpty()) {
                    attr1 = combinedAttr;
                    String lpText = getTagText(idetEl, "ListPrice");
                    String ucText = getTagText(idetEl, "UnitCost");
                    if (!lpText.isEmpty()) listPrice = new BigDecimal(lpText);
                    if (!ucText.isEmpty()) unitCost = new BigDecimal(ucText);
                    String detImg = getTagText(idetEl, "Image");
                    if (!detImg.isEmpty()) itemImg = detImg;
                }
            }
            parent.getItems().add(new Product.ProductItem(
                    itemId, listPrice, unitCost, 100, attr1, itemImg, locAttrs
            ));
        }

        productRepository.saveAll(productMap.values());
    }

    private void seedCustomers(Document doc) {
        if (customerRepository.count() > 0) return;

        // 1. Read <User id="..."><Password>...</Password></User>
        Map<String, String> passwordsByUser = new HashMap<>();
        NodeList userNodes = doc.getElementsByTagName("User");
        for (int i = 0; i < userNodes.getLength(); i++) {
            Element userEl = (Element) userNodes.item(i);
            String id = userEl.getAttribute("id").trim();
            String pwd = getTagText(userEl, "Password");
            if (!id.isEmpty()) {
                passwordsByUser.put(id, pwd.isEmpty() ? "j2ee" : pwd);
            }
        }

        // 2. Read <Customer id="..."> and merge User credentials
        List<Customer> customers = new ArrayList<>();
        NodeList custNodes = doc.getElementsByTagName("Customer");
        for (int i = 0; i < custNodes.getLength(); i++) {
            Element custEl = (Element) custNodes.item(i);
            String username = custEl.getAttribute("id").trim();
            if (username.isEmpty()) continue;

            Customer customer = new Customer();
            customer.setId(username);
            customer.setUsername(username);
            customer.setPasswordHash(passwordEncoder.encode(passwordsByUser.getOrDefault(username, "j2ee")));
            customer.setAccountStatus("OK");

            NodeList streets = custEl.getElementsByTagName("StreetName");
            String street1 = streets.getLength() > 0 ? streets.item(0).getTextContent().trim() : "";
            String street2 = streets.getLength() > 1 ? streets.item(1).getTextContent().trim() : "";

            var address = new Customer.Address(
                    street1,
                    street2,
                    getTagText(custEl, "City"),
                    getTagText(custEl, "State"),
                    getTagText(custEl, "ZipCode"),
                    getTagText(custEl, "Country")
            );
            customer.setContactInfo(new Customer.ContactInfo(
                    getTagText(custEl, "GivenName"),
                    getTagText(custEl, "FamilyName"),
                    getTagText(custEl, "Email"),
                    getTagText(custEl, "Phone"),
                    address
            ));
            customer.setProfile(new Customer.Profile(
                    defaultIfEmpty(getTagText(custEl, "PreferredLanguage"), "en_US"),
                    defaultIfEmpty(getTagText(custEl, "FavoriteCategory"), "FISH"),
                    Boolean.parseBoolean(defaultIfEmpty(getTagText(custEl, "MyListPreference"), "true")),
                    Boolean.parseBoolean(defaultIfEmpty(getTagText(custEl, "BannerPreference"), "false"))
            ));

            String expiry = getTagText(custEl, "ExpiryDate"); // e.g., "04/04"
            String[] expParts = expiry.contains("/") ? expiry.split("/") : new String[]{"04", "2028"};
            customer.setCreditCard(new Customer.CreditCard(
                    getTagText(custEl, "CardNumber"),
                    getTagText(custEl, "CardType"),
                    expParts[0],
                    expParts.length > 1 ? expParts[1] : ""
            ));
            customers.add(customer);
        }
        customerRepository.saveAll(customers);
    }

    private String getTagText(Element parent, String tagName) {
        NodeList list = parent.getElementsByTagName(tagName);
        return list.getLength() > 0 ? list.item(0).getTextContent().trim() : "";
    }

    private String normalizeLocale(String xmlLang) {
        if (xmlLang == null || xmlLang.isBlank()) return "en_US";
        return xmlLang.trim().replace('-', '_');
    }

    private String defaultIfEmpty(String value, String fallback) {
        return value.isEmpty() ? fallback : value;
    }
}