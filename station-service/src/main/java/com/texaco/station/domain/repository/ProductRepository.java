package com.texaco.station.domain.repository;

import com.texaco.station.domain.model.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(UUID id);

    List<Product> findAll();

    boolean deleteById(UUID id);
}
