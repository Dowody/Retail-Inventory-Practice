package com.retail.service;

import com.retail.model.Category;
import com.retail.repository.CategoryRepository;

import java.util.ArrayList;
import java.util.List;

public class InMemoryCategoryRepository implements CategoryRepository {
    private final List<Category> categories = new ArrayList<>();

    @Override
    public void add(Category category) {
        categories.add(category);
    }

    @Override
    public List<Category> findAll() {
        return new ArrayList<>(categories);
    }
}