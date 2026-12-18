package com.example.supportorders.application;

public class DuplicateActiveOrderException extends RuntimeException {

    private final String externalReference;

    public DuplicateActiveOrderException(String externalReference) {
        super("An active support order already exists for externalReference '%s'".formatted(externalReference));
        this.externalReference = externalReference;
    }

    public String getExternalReference() {
        return externalReference;
    }
}
