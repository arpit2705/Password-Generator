package com.passwordgen.service;

import com.passwordgen.model.AnalyzeResponse;
import com.passwordgen.model.GenerateResponse;
import com.passwordgen.model.PassphraseResponse;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class PasswordService {

    private static final String UPPERCASE_FULL = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String UPPERCASE_NO_AMBIG = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String LOWERCASE_FULL = "abcdefghijklmnopqrstuvwxyz";
    private static final String LOWERCASE_NO_AMBIG = "abcdefghjkmnpqrstuvwxyz";
    private static final String NUMBERS_FULL = "0123456789";
    private static final String NUMBERS_NO_AMBIG = "23456789";
    private static final String SPECIAL_CHARS = "!@#$%^&*()-_=+[]{}|;:,.<>?";

    private static final String[] WORD_LIST = {
            "alpha", "bravo", "charlie", "delta", "echo", "foxtrot", "golf", "hotel", "india", "juliet",
            "kilo", "lima", "mike", "november", "oscar", "papa", "quebec", "romeo", "sierra", "tango",
            "uniform", "victor", "whiskey", "xray", "yankee", "zulu", "amber", "anchor", "apollo", "arrow",
            "aster", "atlas", "aurora", "basil", "blaze", "bolt", "boulder", "brisk", "canyon", "cedar",
            "cipher", "clover", "cobalt", "comet", "cosmic", "crimson", "crypt", "dawn", "drift", "ember",
            "fable", "frost", "glimmer", "glitch", "harbor", "hollow", "ignite", "ivory", "jungle", "keeper",
            "lagoon", "lattice", "legend", "lumen", "matrix", "mercury", "mist", "nebula", "novel", "onyx",
            "orbit", "origin", "pixel", "plasma", "prism", "quartz", "radar", "raven", "ripple", "rocket",
            "sable", "sahara", "shadow", "signal", "silver", "siren", "solstice", "spark", "spectrum", "storm",
            "summit", "synth", "tactic", "talon", "tempo", "thunder", "tiger", "timber", "triton", "ultra",
            "vector", "velvet", "viper", "vortex", "wander", "whisper", "winter", "zenith", "zephyr", "acorn",
            "alto", "apex", "azure", "bamboo", "beacon", "binary", "bramble", "breeze", "bronze", "cactus",
            "carbon", "castle", "cinder", "circuit", "citadel", "cloud", "copper", "coral", "cosmo", "crystal",
            "dynamo", "falcon", "fathom", "fossil", "galaxy", "garden", "garnet", "glacier", "gravity", "hammer",
            "horizon", "indigo", "jigsaw", "karst", "lantern", "magnet", "marble", "mineral", "monsoon", "mosaic",
            "mystic", "nectar", "nimbus", "opal", "oracle", "paladin", "paradox", "pepper", "pioneer", "portal",
            "pulse", "ranger", "relic", "river", "sage", "saturn", "scarab", "shard", "silo", "sonic",
            "spirit", "sprout", "static", "surge", "temple", "terra", "titan", "topaz", "torch", "valley",
            "verge", "violet", "water", "woven", "yonder"
    };

    private final SecureRandom random = new SecureRandom();

    public GenerateResponse generatePassword(int length, boolean uppercase, boolean lowercase,
                                             boolean numbers, boolean special, boolean excludeAmbiguous) {
        List<String> sets = new ArrayList<>();
        if (uppercase) {
            sets.add(excludeAmbiguous ? UPPERCASE_NO_AMBIG : UPPERCASE_FULL);
        }
        if (lowercase) {
            sets.add(excludeAmbiguous ? LOWERCASE_NO_AMBIG : LOWERCASE_FULL);
        }
        if (numbers) {
            sets.add(excludeAmbiguous ? NUMBERS_NO_AMBIG : NUMBERS_FULL);
        }
        if (special) {
            sets.add(SPECIAL_CHARS);
        }

        List<Character> passwordChars = new ArrayList<>();
        StringBuilder poolBuilder = new StringBuilder();

        for (String set : sets) {
            poolBuilder.append(set);
            passwordChars.add(randomChar(set));
        }

        String pool = poolBuilder.toString();
        for (int i = passwordChars.size(); i < length; i++) {
            passwordChars.add(randomChar(pool));
        }

        Collections.shuffle(passwordChars, random);

        StringBuilder password = new StringBuilder();
        for (char c : passwordChars) {
            password.append(c);
        }

        int entropy = calculateEntropy(length, pool.length());
        String strength = strengthFromEntropy(entropy);
        return new GenerateResponse(password.toString(), entropy, strength);
    }

    public List<String> generateBulk(int count, int length, boolean uppercase, boolean lowercase,
                                     boolean numbers, boolean special, boolean excludeAmbiguous) {
        List<String> passwords = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            GenerateResponse response = generatePassword(length, uppercase, lowercase, numbers, special, excludeAmbiguous);
            passwords.add(response.getPassword());
        }
        return passwords;
    }

    public PassphraseResponse generatePassphrase(int words, String separator, boolean appendNumber) {
        StringBuilder passphrase = new StringBuilder();
        for (int i = 0; i < words; i++) {
            if (i > 0) {
                passphrase.append(separator);
            }
            passphrase.append(randomWord());
        }

        if (appendNumber) {
            int number = random.nextInt(100);
            passphrase.append(separator).append(number);
        }

        return new PassphraseResponse(passphrase.toString(), words);
    }

    public AnalyzeResponse analyzePassword(String password) {
        String value = password == null ? "" : password;
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasNumbers = false;
        boolean hasSpecial = false;

        for (char c : value.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasNumbers = true;
            } else if (SPECIAL_CHARS.indexOf(c) >= 0) {
                hasSpecial = true;
            }
        }

        int poolSize = 0;
        if (hasUpper) {
            poolSize += UPPERCASE_FULL.length();
        }
        if (hasLower) {
            poolSize += LOWERCASE_FULL.length();
        }
        if (hasNumbers) {
            poolSize += NUMBERS_FULL.length();
        }
        if (hasSpecial) {
            poolSize += SPECIAL_CHARS.length();
        }

        int entropy = calculateEntropy(value.length(), poolSize);
        String strength = strengthFromEntropy(entropy);
        String crackTime = formatCrackTime(entropy);

        return new AnalyzeResponse(entropy, strength, crackTime, hasUpper, hasLower, hasNumbers, hasSpecial, value.length());
    }

    private char randomChar(String set) {
        return set.charAt(random.nextInt(set.length()));
    }

    private String randomWord() {
        return WORD_LIST[random.nextInt(WORD_LIST.length)];
    }

    private int calculateEntropy(int length, int poolSize) {
        if (length <= 0 || poolSize <= 0) {
            return 0;
        }
        double entropy = length * (Math.log(poolSize) / Math.log(2));
        return (int) Math.round(entropy);
    }

    private String strengthFromEntropy(int entropy) {
        if (entropy < 40) {
            return "WEAK";
        }
        if (entropy < 60) {
            return "MEDIUM";
        }
        if (entropy < 80) {
            return "STRONG";
        }
        return "VERY STRONG";
    }

    private String formatCrackTime(int entropy) {
        if (entropy <= 0) {
            return "instant";
        }
        double guesses = Math.pow(2, entropy);
        double seconds = guesses / 1_000_000_000_000.0;
        return humanizeSeconds(seconds);
    }

    private String humanizeSeconds(double seconds) {
        if (seconds < 1) {
            return "less than a second";
        }
        if (seconds < 60) {
            return formatUnit(seconds, "second");
        }
        double minutes = seconds / 60.0;
        if (minutes < 60) {
            return formatUnit(minutes, "minute");
        }
        double hours = minutes / 60.0;
        if (hours < 24) {
            return formatUnit(hours, "hour");
        }
        double days = hours / 24.0;
        if (days < 365) {
            return formatUnit(days, "day");
        }
        double years = days / 365.0;
        if (years < 100) {
            return formatUnit(years, "year");
        }
        if (years < 1000) {
            return formatUnit(years / 100.0, "century");
        }
        return formatUnit(years / 1000.0, "millennium");
    }

    private String formatUnit(double value, String unit) {
        long rounded = Math.max(1, Math.round(value));
        return rounded + " " + unit + (rounded == 1 ? "" : "s");
    }
}