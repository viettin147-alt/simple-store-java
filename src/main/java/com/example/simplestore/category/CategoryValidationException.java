package com.example.simplestore.category;

import com.example.simplestore.common.exception.BusinessRuleException;

public class CategoryValidationException extends BusinessRuleException {

    public CategoryValidationException(String message) {
        super(message);
    }
}
