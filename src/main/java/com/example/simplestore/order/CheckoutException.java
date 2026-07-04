package com.example.simplestore.order;

import com.example.simplestore.common.exception.BusinessRuleException;

public class CheckoutException extends BusinessRuleException {

    public CheckoutException(String message) {
        super(message);
    }
}
