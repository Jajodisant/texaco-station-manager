package com.texaco.station.application.service;

import com.texaco.station.application.exception.ProductNotFoundException;
import com.texaco.station.domain.model.Product;
import com.texaco.station.domain.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.*;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = Objects.requireNonNull(
                productRepository,
                "ProductRepository must not be null");
    }

    public Product registerProduct(
            String name,
            BigDecimal price,
            int stock,
            int minimumStock){

        Product newProduct = new Product(name, price, stock, minimumStock);

        return productRepository.save(newProduct);
    }

    public Product findProductById(UUID id) {

        Objects.requireNonNull(id, "Id must not be null");

        return productRepository.findById(id).orElseThrow(() ->
                new ProductNotFoundException(id));
    }

    public List<Product> listProducts() {

        return productRepository.findAll();
    }

    public void removeProduct(UUID id) {
        Objects.requireNonNull(id, "Id must not be null");
        boolean deleted = productRepository.deleteById(id);
        if (!deleted) {
            throw new ProductNotFoundException(id);
        }
    }

    public void increaseStock(UUID id, int quantity) {

        Product product = findProductById(id);

        product.increaseStock(quantity);
        productRepository.save(product);
    }

    public void decreaseStock(UUID id, int quantity) {

        Product product = findProductById(id);

        product.decreaseStock(quantity);
        productRepository.save(product);
    }

    public List<Product> findLowStockProducts() {

        return productRepository.findAll().stream()
                .filter(Product::isLowStock)
                .toList();
    }
}
