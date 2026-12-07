package com.retail.repository;

import com.retail.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    void add(Product product);
    List<Product> findAll();
    Optional<Product> findBySku (String sku);
    void update(Product product);
    void remove(String sku);

}
