package com.retail.repository;

import com.retail.model.Category;

import java.util.List;

public interface CategoryRepository {

    public void add(Category category);
    public List<Category> findAll();
}
