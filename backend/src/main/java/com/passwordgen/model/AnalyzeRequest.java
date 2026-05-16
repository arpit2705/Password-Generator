package com.passwordgen.model;

public class AnalyzeRequest {
    private String password;

    public AnalyzeRequest() {
    }

    public AnalyzeRequest(String password) {
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
