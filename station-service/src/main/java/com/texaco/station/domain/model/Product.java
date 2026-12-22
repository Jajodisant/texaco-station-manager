package com.texaco.station.domain.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class Product {

    private final UUID id;
    private final String name;
    private final BigDecimal price;
    private int stock;
    private final int minimumStock;

    public Product(String name,
                   BigDecimal price,
                   int stock,
                   int minNumStock){
        this.id = UUID.randomUUID();
        Objects.requireNonNull(name, "Product name must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank");
        }
        this.name = name.trim();
        Objects.requireNonNull(price,"Product price must not be null");
        if (price.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("Product price must not be negative");
        }
        this.price = price;
        if (stock < 0) {
            throw new IllegalArgumentException("Product stock must not be negative");
        }
        this.stock = stock;
        if (minNumStock < 0) {
            throw new IllegalArgumentException("Product minNumStock must not be negative");
        }
        this.minimumStock = minNumStock;
    }

    public void increaseStock(int quantity) {
       validateQuantity(quantity);
       this.stock = Math.addExact(this.stock, quantity);
    }

    public void decreaseStock(int quantity) {
        validateQuantity(quantity);
        if (quantity > stock) {
            throw new IllegalStateException("Insufficient stock");
        }
        this.stock -= quantity;
    }

    public boolean isLowStock() {
        return stock <= minimumStock;
    }

    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("The quantity must be greater than zero");
        }
    }

    public UUID getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public BigDecimal getPrice() {
        return this.price;
    }

    public int getStock() {
        return this.stock;
    }

    public int getMinimumStock() {
        return this.minimumStock;
    }
}
