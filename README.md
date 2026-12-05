# J2EE 1.3 Pet Store Modernization (`petstore` Module)

Modernized customer storefront (`petstore`) migrated from legacy **J2EE 1.3 Blueprints (`petstore1.3.1_02`)** to **Java 21**, **Spring Boot 4.2.0**, **Spring Data MongoDB**, **Spring Security**, **Thymeleaf**, and **Testcontainers**.

## Architecture Highlights
- **Bounded Context Scope:** Migrates the customer-facing `petstore` storefront while isolating external modules (`opc`, `supplier`, `petstoreadmin`) behind an explicit `OrderSubmissionPort` Anti-Corruption Layer.
- **Document Aggregate Modeling (MongoDB):** Consolidates 10+ normalized relational tables (`Category`, `Product`, `ProductDetails`, `Item`, `ItemDetails`, `User`, `Account`, `ContactInfo`, `Address`, `Profile`, `CreditCard`, `Orders`, `LineItem`) into three rich document collections: `products` (with embedded SKUs and `en_US`/`ja_JP`/`zh_CN` localizations), `customers`, and `orders`.
- **Idempotent Legacy Seed Parity:** Parses original `Populate-UTF8.xml` on startup (`DatabaseSeeder`) into 16 products (28 SKUs) and 4 customer accounts (`j2ee`, `shopper`, `j2ee-ja`, `j2ee-zh`).

## Prerequisites
- **Java 21** (JDK 21)
- **Docker** (Docker Desktop or Colima)

## Build & Run Instructions
1. **Start MongoDB (`localhost:27017`):**
   ```bash
   docker compose up -d