package com.product.api.controller;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.product.api.model.Product;
import com.product.api.repository.ProductRepository;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductRepository repository;

    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return repository.save(product);
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Product getProduct(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Long id, @RequestBody Product product) {
        Optional<Product> optionalProduct = repository.findById(id);
        if (optionalProduct.isEmpty()) {
            throw new RuntimeException("Product not found");
        }
        Product existing = optionalProduct.get();
        existing.setName(product.getName());
        existing.setCategory(product.getCategory());
        existing.setPrice(product.getPrice());
        existing.setStockQuantity(product.getStockQuantity());
        existing.setDescription(product.getDescription());
        return repository.save(existing);
    }

    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable Long id) {
        repository.deleteById(id);
    }

    @GetMapping("/category/{categoryName}")
    public List<Product> getByCategory(@PathVariable String categoryName) {
        return repository.findByCategoryIgnoreCase(categoryName);
    }

    @GetMapping("/price-range")
    public List<Product> getByPriceRange(@RequestParam BigDecimal minPrice, @RequestParam BigDecimal maxPrice) {
        return repository.findByPriceBetween(minPrice, maxPrice);
    }

    @GetMapping("/search")
    public List<Product> searchByName(@RequestParam String name) {
        return repository.findByNameContainingIgnoreCase(name);
    }

    @GetMapping("/in-stock")
    public List<Product> getInStock() {
        return repository.findByStockQuantityGreaterThan(0);
    }

    @GetMapping("/sorted")
    public List<Product> getSorted(@RequestParam String sortBy, @RequestParam String sortDirection) {
        List<Product> products = repository.findAll();

        Comparator<Product> comparator = null;
        if ("price".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(Product::getPrice);
        } else if ("name".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(Product::getName);
        }

        if (comparator == null) return products;

        return "desc".equalsIgnoreCase(sortDirection)
                ? products.stream().sorted(comparator.reversed()).toList()
                : products.stream().sorted(comparator).toList();
    }

    @GetMapping("/category/{categoryName}/count")
    public long countByCategory(@PathVariable String categoryName) {
        return repository.countByCategory(categoryName);
    }
}
