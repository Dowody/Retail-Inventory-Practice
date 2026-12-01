package com.retail.repository;

import com.retail.model.Category;

import java.sql.SQLException;
import java.util.List;

public interface CategoryRepository {

    public void add(Category category) throws SQLException;
    public List<Category> findAll() throws SQLException;
}
