package com.passwordgen.model;

public class GenerateResponse {
    private final String password;
    private final int entropy;
    private final String strength;

    public GenerateResponse(String password, int entropy, String strength) {
        this.password = password;
        this.entropy = entropy;
        this.strength = strength;
    }

    public String getPassword() {
        return password;
    }

    public int getEntropy() {
        return entropy;
    }

    public String getStrength() {
        return strength;
    }
}
