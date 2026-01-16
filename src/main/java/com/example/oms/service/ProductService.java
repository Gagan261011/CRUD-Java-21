package com.example.oms.service;

import com.example.oms.entity.Product;
import com.example.oms.exception.ResourceNotFoundException;
import com.example.oms.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public Product createProduct(Product product) {
        log.info("Creating product: {}", product.getName());
        return productRepository.save(product);
    }

    public List<Product> searchProducts(String name) {
        if (name == null || name.isEmpty()) {
            return productRepository.findAll();
        }
        return productRepository.findByNameContainingIgnoreCase(name);
    }
    
    public Product getProductById(Long id) {
         return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    @Transactional
    public int bulkUpdatePrices(BigDecimal percentageIncrease) {
        log.info("Bulk updating product prices by {}%", percentageIncrease);
        List<Product> products = productRepository.findAll();
        int count = 0;
        BigDecimal multiplier = BigDecimal.ONE.add(percentageIncrease.divide(new BigDecimal("100")));
        
        for (Product product : products) {
            product.setPrice(product.getPrice().multiply(multiplier));
            productRepository.save(product);
            count++;
        }
        return count;
    }
}
