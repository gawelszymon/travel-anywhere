package com.sabre.profilesui.qa;

public enum Category {
    CAR("car"),
    HOTEL("hotel"),
    AIR("air"),
    RAIL("rail");

    private final String inputName;

    Category(String inputName) {
        this.inputName = inputName;
    }

    public String getInputName() {
        return inputName;
    }

    public String getExpectedLabel() {
        return "Category: " + name();
    }
}
