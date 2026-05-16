package com.passwordgen.model;

import java.util.List;

public class BulkResponse {
    private final List<String> passwords;
    private final int count;

    public BulkResponse(List<String> passwords, int count) {
        this.passwords = passwords;
        this.count = count;
    }

    public List<String> getPasswords() {
        return passwords;
    }

    public int getCount() {
        return count;
    }
}
