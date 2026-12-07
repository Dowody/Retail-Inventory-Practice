package com.retail.service;

import com.retail.model.Product;
import com.retail.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryProductRepository implements ProductRepository {

    private final List<Product> products = new ArrayList<>();

    @Override
    public void add(Product product) {
        products.add(product);
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(products);
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        String normalized = sku.trim().toUpperCase();
        for (Product product : products)  {
            if (product.getSku().equals(normalized)) {
                return Optional.of(product);
            }
        }
        return Optional.empty();
    }

    @Override
    public void update(Product product) {

    }

    @Override
    public void remove(String sku) {
        products.removeIf(product -> product.getSku().equals(sku));
    }
}
