
package com.texaco.station.infrastructure.persistence;

import com.texaco.station.domain.model.Product;
import com.texaco.station.domain.repository.ProductRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.Objects;

public class InMemoryProductRepository
        implements ProductRepository {

    private final Map<UUID, Product> products = new HashMap<>();

    @Override
    public Product save(Product product) {

        Objects.requireNonNull(product, "Product must not be null");
        Objects.requireNonNull(product.getId(), "Product id must not be null");
        products.put(product.getId(), product);
        return product;
    }

    @Override
    public Optional<Product> findById(UUID id) {

        Objects.requireNonNull(id, "Id must not be null");
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAll() {

        return List.copyOf(products.values());
    }

    @Override
    public boolean deleteById(UUID id) {

        Objects.requireNonNull(id, "Id must not be null");
        return products.remove(id) != null;
    }
}
