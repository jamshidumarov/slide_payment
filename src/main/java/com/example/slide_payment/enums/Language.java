package com.example.slide_payment.enums;

public enum Language {
    UZ("uz"),
    RU("ru"),
    EN("en");

    private final String value;

    Language(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
