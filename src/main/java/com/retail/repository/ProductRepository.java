package com.retail.repository;

import com.retail.model.Product;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    public void add(Product product) throws SQLException;
    public List<Product> findAll() throws SQLException;
    public Optional<Product> findBySku (String sku) throws SQLException;
    public void updateQuantity(Product product) throws SQLException;

}
