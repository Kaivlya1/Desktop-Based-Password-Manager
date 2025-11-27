package com.passwordmanager.util;

public class PasswordStrength {

    // Score: 0 (bad) → 4 (strong)
    public static int calculateScore(String pwd) {
        if (pwd == null || pwd.isEmpty()) return 0;

        int score = 0;

        if (pwd.length() >= 8) score++; // length
        if (pwd.matches(".*[0-9].*")) score++; // digits
        if (pwd.matches(".*[A-Z].*") && pwd.matches(".*[a-z].*")) score++; // mixed case
        if (pwd.matches(".*[^a-zA-Z0-9].*")) score++; // special chars

        return score;
    }

    public static String getLabel(int score) {
        switch (score) {
            case 0: return "Very Weak";
            case 1: return "Weak";
            case 2: return "Medium";
            case 3: return "Strong";
            case 4: return "Very Strong";
        }
        return "Weak";
    }
}
