package com.example.simplestore.product;

import com.example.simplestore.common.exception.BusinessRuleException;

public class ProductValidationException extends BusinessRuleException {

    public ProductValidationException(String message) {
        super(message);
    }
}
