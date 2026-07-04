package com.example.simplestore.auth;

import com.example.simplestore.common.exception.BusinessRuleException;

public class RegistrationException extends BusinessRuleException {

    public RegistrationException(String message) {
        super(message);
    }
}
