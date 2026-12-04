package com.modernization.petstore.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "customers")
public class Customer {

    @Id
    private String id;

    @Indexed(unique = true)
    private String username;

    private String passwordHash;
    private String accountStatus;
    private ContactInfo contactInfo;
    private Profile profile;
    private CreditCard creditCard;

    public record Address(
            String streetName1,
            String streetName2,
            String city,
            String state,
            String zipCode,
            String country
    ) {}

    public record ContactInfo(
            String givenName,
            String familyName,
            String email,
            String telephone,
            Address address
    ) {}

    public record Profile(
            String preferredLanguage,
            String favoriteCategory,
            boolean myListPreference,
            boolean bannerPreference
    ) {}

    public record CreditCard(
            String cardNumber,
            String cardType,
            String expiryMonth,
            String expiryYear
    ) {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
    public ContactInfo getContactInfo() { return contactInfo; }
    public void setContactInfo(ContactInfo contactInfo) { this.contactInfo = contactInfo; }
    public Profile getProfile() { return profile; }
    public void setProfile(Profile profile) { this.profile = profile; }
    public CreditCard getCreditCard() { return creditCard; }
    public void setCreditCard(CreditCard creditCard) { this.creditCard = creditCard; }
}