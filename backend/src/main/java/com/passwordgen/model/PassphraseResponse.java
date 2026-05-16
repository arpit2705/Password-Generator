package com.passwordgen.model;

public class PassphraseResponse {
    private final String password;
    private final int wordCount;

    public PassphraseResponse(String password, int wordCount) {
        this.password = password;
        this.wordCount = wordCount;
    }

    public String getPassword() {
        return password;
    }

    public int getWordCount() {
        return wordCount;
    }
}
