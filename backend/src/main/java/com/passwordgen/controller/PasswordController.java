package com.passwordgen.controller;

import com.passwordgen.model.AnalyzeRequest;
import com.passwordgen.model.AnalyzeResponse;
import com.passwordgen.model.BulkResponse;
import com.passwordgen.model.GenerateResponse;
import com.passwordgen.model.PassphraseResponse;
import com.passwordgen.service.PasswordService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PasswordController {

    private final PasswordService passwordService;

    public PasswordController(PasswordService passwordService) {
        this.passwordService = passwordService;
    }

    @GetMapping("/generate")
    public ResponseEntity<?> generatePassword(
            @RequestParam(defaultValue = "16") int length,
            @RequestParam(defaultValue = "true") boolean uppercase,
            @RequestParam(defaultValue = "true") boolean lowercase,
            @RequestParam(defaultValue = "true") boolean numbers,
            @RequestParam(defaultValue = "true") boolean special,
            @RequestParam(defaultValue = "false") boolean excludeAmbiguous) {

        if (length < 4 || length > 128) {
            return ResponseEntity.badRequest().body(Map.of("error", "Length must be between 4 and 128"));
        }

        int enabledCount = countEnabled(uppercase, lowercase, numbers, special);
        if (enabledCount == 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Select at least one character type"));
        }

        if (length < enabledCount) {
            return ResponseEntity.badRequest().body(Map.of("error", "Length must be at least the number of selected character types"));
        }

        GenerateResponse response = passwordService.generatePassword(
                length, uppercase, lowercase, numbers, special, excludeAmbiguous);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/bulk")
    public ResponseEntity<?> generateBulk(
            @RequestParam(defaultValue = "10") int count,
            @RequestParam(defaultValue = "16") int length,
            @RequestParam(defaultValue = "true") boolean uppercase,
            @RequestParam(defaultValue = "true") boolean lowercase,
            @RequestParam(defaultValue = "true") boolean numbers,
            @RequestParam(defaultValue = "true") boolean special,
            @RequestParam(defaultValue = "false") boolean excludeAmbiguous) {

        if (count < 2 || count > 50) {
            return ResponseEntity.badRequest().body(Map.of("error", "Count must be between 2 and 50"));
        }

        if (length < 4 || length > 128) {
            return ResponseEntity.badRequest().body(Map.of("error", "Length must be between 4 and 128"));
        }

        int enabledCount = countEnabled(uppercase, lowercase, numbers, special);
        if (enabledCount == 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Select at least one character type"));
        }

        if (length < enabledCount) {
            return ResponseEntity.badRequest().body(Map.of("error", "Length must be at least the number of selected character types"));
        }

        List<String> passwords = passwordService.generateBulk(
                count, length, uppercase, lowercase, numbers, special, excludeAmbiguous);
        return ResponseEntity.ok(new BulkResponse(passwords, passwords.size()));
    }

    @GetMapping("/passphrase")
    public ResponseEntity<?> generatePassphrase(
            @RequestParam(defaultValue = "4") int words,
            @RequestParam(defaultValue = "-") String separator,
            @RequestParam(defaultValue = "true") boolean appendNumber) {

        if (words < 2 || words > 8) {
            return ResponseEntity.badRequest().body(Map.of("error", "Word count must be between 2 and 8"));
        }

        String safeSeparator = (separator == null || separator.isBlank()) ? "-" : separator;
        PassphraseResponse response = passwordService.generatePassphrase(words, safeSeparator, appendNumber);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzePassword(@RequestBody AnalyzeRequest request) {
        if (request == null || request.getPassword() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Password is required"));
        }

        AnalyzeResponse response = passwordService.analyzePassword(request.getPassword());
        return ResponseEntity.ok(response);
    }

    private int countEnabled(boolean uppercase, boolean lowercase, boolean numbers, boolean special) {
        int count = 0;
        if (uppercase) {
            count++;
        }
        if (lowercase) {
            count++;
        }
        if (numbers) {
            count++;
        }
        if (special) {
            count++;
        }
        return count;
    }
}