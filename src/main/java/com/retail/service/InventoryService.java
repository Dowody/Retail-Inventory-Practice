package com.retail.service;

import com.retail.exception.CategoryNotFoundException;
import com.retail.exception.DuplicateCategoryException;
import com.retail.exception.DuplicateSkuException;
import com.retail.exception.ProductNotFoundException;
import com.retail.model.Category;
import com.retail.model.Product;
import com.retail.repository.CategoryRepository;
import com.retail.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;

public class InventoryService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public InventoryService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public void restock(String sku, int amount) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }

        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku));

        product.addStock(amount);
        productRepository.update(product);
    }

    public void sell(String sku, int amount) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }

        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku));

        product.removeStock(amount);
        productRepository.update(product);
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public List<Product> findLowStock() {
        List<Product> productList = productRepository.findAll();
        List<Product> lowStockList = new ArrayList<>();

        for (Product product: productList) {
            if (product.isLowStock()) {
                lowStockList.add(product);
            }
        }

        return lowStockList;
    }

    public void addProduct(Product product) {
        List<Product> productList = productRepository.findAll();
        List<Category> categoryList = categoryRepository.findAll();

        boolean categoryExists = false;

        for (Product existingProduct: productList) {

            if (existingProduct.getSku().equals(product.getSku())) {
                throw new DuplicateSkuException(product.getSku());
            }
        }

        for (Category category: categoryList) {
            if (category.getId() == product.getCategoryId()) {
                categoryExists = true;
                break;
            }
        }
        if (!categoryExists) {
            throw new CategoryNotFoundException(product.getCategoryId());
        }

        productRepository.add(product);
    }

    public void addCategory(String name) {

        Category newCategory = new Category(name);


        List<Category> categoryList = categoryRepository.findAll();




        boolean categoryDuplicate = false;

        for (Category category: categoryList) {

            if (category.getName().equalsIgnoreCase(newCategory.getName())) {
                categoryDuplicate = true;
                break;
            }
        }

        if (categoryDuplicate) {
            throw new DuplicateCategoryException(newCategory.getName());
        }

        categoryRepository.add(newCategory);
    }

    public List<Category> findAllCategories() {
        return categoryRepository.findAll();
    }

    public void removeProduct(String sku) {

        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }

        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku)) ;

        productRepository.remove(product.getSku());
    }

    public void setMinQuantity(String sku, int minQuantity) {

        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }

        List<Product> productList = productRepository.findAll();

        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku));

        product.setMinQuantity(minQuantity);
        productRepository.update(product);
    }

    public void setPrice(String sku, double price) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }

        List<Product> productList = productRepository.findAll();

        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku));

        product.setPrice(price);
        productRepository.update(product);
    }

    public double totalStockValue() {
        double total = 0;

        for (Product product : productRepository.findAll()) {
            total += product.totalValue();
        }

        return total;
    }
}

