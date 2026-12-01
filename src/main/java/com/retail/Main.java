package com.retail;

import com.retail.db.SqliteCategoryRepository;
import com.retail.db.Database;
import com.retail.model.Category;
import com.retail.repository.CategoryRepository;

import java.sql.SQLException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws SQLException {

        Database.init();

        CategoryRepository categoryRepository = new SqliteCategoryRepository();

        try {
            List<Category> categories = categoryRepository.findAll();

            for (Category cat: categories) {
                System.out.println("ID: " + cat.getId() + " | Name: " + cat.getName());
            }

            System.out.println("Worked");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}