package com.retail;

import com.retail.db.Database;
import com.retail.db.SqliteCategoryRepository;
import com.retail.db.SqliteProductRepository;
import com.retail.exception.ProductNotFoundException;
import com.retail.exception.RepositoryException;
import com.retail.repository.CategoryRepository;
import com.retail.repository.ProductRepository;
import com.retail.service.InventoryService;


public class Main {
    public static void main(String[] args) {

        Database.init();

        ProductRepository productRepository = new SqliteProductRepository();
        CategoryRepository categoryRepository = new SqliteCategoryRepository();

        InventoryService inventoryService = new InventoryService(productRepository, categoryRepository);


        try {

            System.out.println("worked");
        } catch (ProductNotFoundException e) {
            System.out.println("Error occured: " + e.getMessage());
        }
        catch (RepositoryException e) {
            System.out.println(e.getMessage());
        }
    }
}