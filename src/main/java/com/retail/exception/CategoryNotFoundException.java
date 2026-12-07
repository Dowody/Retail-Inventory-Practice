package com.retail.exception;

public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException(int categoryId) {
        super("Category with ID " + categoryId + " was not found");
    }
}
