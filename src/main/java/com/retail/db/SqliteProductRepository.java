package com.retail.db;

import com.retail.exception.DuplicateSkuException;
import com.retail.exception.RepositoryException;
import com.retail.model.Product;
import com.retail.repository.ProductRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteProductRepository implements ProductRepository {

    @Override
    public void add(Product product) {
        String sql = "INSERT INTO products (sku, name, quantity, min_quantity, price, category_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, product.getSku());
            ps.setString(2, product.getName());
            ps.setInt(3, product.getQuantity());
            ps.setInt(4, product.getMinQuantity());
            ps.setDouble(5, product.getPrice());
            ps.setInt(6, product.getCategoryId());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys())
            {
                if (keys.next()) {
                    product.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed: products.sku")) {
                throw new DuplicateSkuException(product.getSku());
            }
            throw new RepositoryException("Failed to add product '" + product.getName() + "'", e);
        }
    }

    @Override
        public List<Product> findAll() {
        String sql = "SELECT id, sku, name, quantity, min_quantity, price, category_id FROM products ORDER BY sku";
        List<Product> products = new ArrayList<>();

        try (Connection c = Database.getConnection();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product product = new Product(
                        rs.getInt("id"),
                        rs.getString("sku"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getInt("min_quantity"),
                        rs.getDouble("price"),
                        rs.getInt("category_id")
                );
                products.add(product);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to load products", e);
        }

        return products;
    }

    @Override
    public Optional<Product> findBySku (String sku) {
        String sql = "SELECT id, sku, name, quantity, min_quantity, price, category_id FROM products WHERE sku = ?";

        try (Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(sql);
        ) {

            ps.setString(1, sku.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                        Product product = new Product(
                                rs.getInt("id"),
                                rs.getString("sku"),
                                rs.getString("name"),
                                rs.getInt("quantity"),
                                rs.getInt("min_quantity"),
                                rs.getDouble("price"),
                                rs.getInt("category_id")
                        );
                        return Optional.of(product);
                }
            }


        } catch (SQLException e) {
            throw new RepositoryException("Failed to find the product by SKU '" + sku + "'", e);
        }
        return Optional.empty();
    }

    @Override
    public void update(Product product) {
        String sql = """
                UPDATE products SET name = ?, quantity =\s
                  ?, min_quantity = ?, price = ?,         \s
                  category_id = ? WHERE id = ? \s""";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, product.getName());
            ps.setInt(2, product.getQuantity());
            ps.setInt(3, product.getMinQuantity());
            ps.setDouble(4, product.getPrice());
            ps.setInt(5, product.getCategoryId());
            ps.setInt(6, product.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RepositoryException("Failed to update quantity for product id " + product.getId(), e);
        }
    }

    @Override
    public void remove(String sku) {
        String sql = "DELETE FROM products WHERE sku = ?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, sku);
            ps.executeUpdate();


        } catch (SQLException e) {
            throw new RepositoryException("Failed to remove the product with SKU '" + sku + "'", e);
        }
    }
}
