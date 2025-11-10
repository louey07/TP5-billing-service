package com.iset.billingservice.entities;

import jakarta.persistence.*;
import java.util.Date;
import java.util.List;

@Entity
public class Bill {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Date billingDate;
    private Long customerId;
    
    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL)
    private List<ProductItem> productItems;
    
    @Transient
    private Customer customer;

    // Constructors
    public Bill() {}
    
    public Bill(Date billingDate, Long customerId, List<ProductItem> productItems, Customer customer) {
        this.billingDate = billingDate;
        this.customerId = customerId;
        this.productItems = productItems;
        this.customer = customer;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Date getBillingDate() { return billingDate; }
    public void setBillingDate(Date billingDate) { this.billingDate = billingDate; }
    
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    
    public List<ProductItem> getProductItems() { return productItems; }
    public void setProductItems(List<ProductItem> productItems) { this.productItems = productItems; }
    
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
}