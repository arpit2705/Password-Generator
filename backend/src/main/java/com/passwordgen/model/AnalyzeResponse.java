package com.passwordgen.model;

public class AnalyzeResponse {
    private final int entropy;
    private final String strength;
    private final String crackTime;
    private final boolean hasUpper;
    private final boolean hasLower;
    private final boolean hasNumbers;
    private final boolean hasSpecial;
    private final int length;

    public AnalyzeResponse(int entropy, String strength, String crackTime, boolean hasUpper,
                           boolean hasLower, boolean hasNumbers, boolean hasSpecial, int length) {
        this.entropy = entropy;
        this.strength = strength;
        this.crackTime = crackTime;
        this.hasUpper = hasUpper;
        this.hasLower = hasLower;
        this.hasNumbers = hasNumbers;
        this.hasSpecial = hasSpecial;
        this.length = length;
    }

    public int getEntropy() {
        return entropy;
    }

    public String getStrength() {
        return strength;
    }

    public String getCrackTime() {
        return crackTime;
    }

    public boolean isHasUpper() {
        return hasUpper;
    }

    public boolean isHasLower() {
        return hasLower;
    }

    public boolean isHasNumbers() {
        return hasNumbers;
    }

    public boolean isHasSpecial() {
        return hasSpecial;
    }

    public int getLength() {
        return length;
    }
}
