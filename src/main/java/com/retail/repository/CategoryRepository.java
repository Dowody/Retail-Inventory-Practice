package com.retail.repository;

import com.retail.model.Category;

import java.util.List;

public interface CategoryRepository {

    void add(Category category);
    List<Category> findAll();
}
