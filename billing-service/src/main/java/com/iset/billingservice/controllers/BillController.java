package com.iset.billingservice.controllers;

import com.iset.billingservice.entities.Bill;
import com.iset.billingservice.entities.Customer;
import com.iset.billingservice.entities.Product;
import com.iset.billingservice.entities.ProductItem;
import com.iset.billingservice.repository.BillRepository;
import com.iset.billingservice.repository.ProductItemRepository;
import com.iset.billingservice.clients.CustomerServiceClient;
import com.iset.billingservice.clients.InventoryServiceClient;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
public class BillController {
    
    private final BillRepository billRepository;
    private final ProductItemRepository productItemRepository;
    private final CustomerServiceClient customerServiceClient;
    private final InventoryServiceClient inventoryServiceClient;
    
    public BillController(BillRepository billRepository, 
                         ProductItemRepository productItemRepository,
                         CustomerServiceClient customerServiceClient,
                         InventoryServiceClient inventoryServiceClient) {
        this.billRepository = billRepository;
        this.productItemRepository = productItemRepository;
        this.customerServiceClient = customerServiceClient;
        this.inventoryServiceClient = inventoryServiceClient;
    }
    
    @GetMapping("/bills")
    public List<Bill> getAllBills() {
        List<Bill> bills = billRepository.findAll();
        
        bills.forEach(bill -> {
            // Get customer information
            try {
                Customer customer = customerServiceClient.findCustomerById(bill.getCustomerId());
                bill.setCustomer(customer);
            } catch (Exception e) {
                System.out.println("Customer not found: " + bill.getCustomerId());
            }
            
            // Get product information for each item
            if (bill.getProductItems() != null) {
                bill.getProductItems().forEach(item -> {
                    try {
                        Product product = inventoryServiceClient.findProductById(item.getProductId());
                        item.setProduct(product);
                    } catch (Exception e) {
                        System.out.println("Product not found: " + item.getProductId());
                    }
                });
            }
        });
        
        return bills;
    }
    
    @GetMapping("/bills/{id}")
    public Bill getBillById(@PathVariable Long id) {
        Bill bill = billRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Bill not found"));
        
        // Get customer information
        try {
            Customer customer = customerServiceClient.findCustomerById(bill.getCustomerId());
            bill.setCustomer(customer);
        } catch (Exception e) {
            System.out.println("Customer not found: " + bill.getCustomerId());
        }
        
        // Get product information for each item
        if (bill.getProductItems() != null) {
            bill.getProductItems().forEach(item -> {
                try {
                    Product product = inventoryServiceClient.findProductById(item.getProductId());
                    item.setProduct(product);
                } catch (Exception e) {
                    System.out.println("Product not found: " + item.getProductId());
                }
            });
        }
        
        return bill;
    }
    
    @PostMapping("/bills")
    public Bill createBill(@RequestBody Bill bill) {
        bill.setBillingDate(new Date());
        Bill savedBill = billRepository.save(bill);
        
        // Save product items
        if (bill.getProductItems() != null) {
            bill.getProductItems().forEach(item -> {
                item.setBill(savedBill);
                productItemRepository.save(item);
            });
        }
        
        return savedBill;
    }
    
    // Test method to create sample data
    @GetMapping("/bills/test")
    public String createTestBill() {
        try {
            // Create a bill
            Bill bill = new Bill();
            bill.setBillingDate(new Date());
            bill.setCustomerId(1L); // Assuming customer with ID 1 exists
            bill = billRepository.save(bill);
            
            // Create product items
            ProductItem item1 = new ProductItem();
            item1.setProductId(1L); // Assuming product with ID 1 exists
            item1.setPrice(100.0);
            item1.setQuantity(2);
            item1.setBill(bill);
            productItemRepository.save(item1);
            
            ProductItem item2 = new ProductItem();
            item2.setProductId(2L); // Assuming product with ID 2 exists
            item2.setPrice(50.0);
            item2.setQuantity(3);
            item2.setBill(bill);
            productItemRepository.save(item2);
            
            return "Test bill created with ID: " + bill.getId();
        } catch (Exception e) {
            return "Error creating test bill: " + e.getMessage();
        }
    }
}