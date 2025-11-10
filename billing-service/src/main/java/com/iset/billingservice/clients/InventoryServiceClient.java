package com.iset.billingservice.clients;

import com.iset.billingservice.entities.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "INVENTORY-SERVICE")
public interface InventoryServiceClient {
    @GetMapping("/products/{id}")
    Product findProductById(@PathVariable("id") Long id);
    
    @GetMapping("/products")
    List<Product> getAllProducts();
}