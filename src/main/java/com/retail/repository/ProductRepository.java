package com.retail.repository;

import com.retail.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    public void add(Product product);
    public List<Product> findAll();
    public Optional<Product> findBySku (String sku);
    public void updateQuantity(Product product);

}
