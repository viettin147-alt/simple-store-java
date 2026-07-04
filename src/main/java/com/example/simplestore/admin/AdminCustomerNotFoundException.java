package com.example.simplestore.admin;

import com.example.simplestore.common.exception.ResourceNotFoundException;

public class AdminCustomerNotFoundException extends ResourceNotFoundException {

    public AdminCustomerNotFoundException(String message) {
        super(message);
    }
}
