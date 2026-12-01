package com.retail;

import com.retail.db.Database;
import com.retail.db.SqliteCategoryRepository;
import com.retail.exception.RepositoryException;
import com.retail.model.Category;
import com.retail.repository.CategoryRepository;

import java.util.List;


public class Main {
    public static void main(String[] args) {

        Database.init();

        CategoryRepository categoryRepository = new SqliteCategoryRepository();

        try {
            List<Category> categories = categoryRepository.findAll();

            for (Category cat: categories) {
                System.out.println("ID: " + cat.getId() + " | Name: " + cat.getName());
            }

            System.out.println("Worked");
        } catch (RepositoryException e) {
            System.out.println(e.getMessage());
        }
    }
}