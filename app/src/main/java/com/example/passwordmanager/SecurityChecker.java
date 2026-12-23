package com.example.passwordmanager;

import android.text.TextUtils;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class SecurityChecker {

    // A few of the most common passwords in the world
    private static final Set<String> COMMON = new HashSet<>(Arrays.asList(
            "password", "password1", "password123", "12345678", "123456789",
            "1234567890", "qwerty123", "qwertyuiop", "iloveyou", "admin123",
            "welcome1", "letmein123", "abc12345", "11111111", "00000000"));

    // Returns the reason a password is weak, or null if it looks fine
    public static String weakReason(String p) {
        if (p.length() < 8) {
            return "too short";
        }
        if (COMMON.contains(p.toLowerCase())) {
            return "commonly used";
        }

        // count how many kinds of characters are used
        int kinds = 0;
        if (p.matches(".*[a-z].*")) kinds++;
        if (p.matches(".*[A-Z].*")) kinds++;
        if (p.matches(".*[0-9].*")) kinds++;
        if (p.matches(".*[^a-zA-Z0-9].*")) kinds++;

        if (kinds < 2) {
            return "too simple";
        }
        return null;
    }

    // Goes through all active entries and writes a problem text on the bad ones
    public static void analyze(ArrayList<Entry> all) {

        // 1. count how many times each password is used
        HashMap<String, Integer> counts = new HashMap<>();
        for (Entry e : all) {
            if (e.isDeleted() || e.getPassword().isEmpty()) continue;
            Integer c = counts.get(e.getPassword());
            counts.put(e.getPassword(), (c == null) ? 1 : c + 1);
        }

        // 2. check every entry
        for (Entry e : all) {
            e.setIssue(null);
            if (e.isDeleted() || e.getPassword().isEmpty()) continue;

            ArrayList<String> problems = new ArrayList<>();
            if (counts.get(e.getPassword()) > 1) {
                problems.add("Reused password");
            }
            String weak = weakReason(e.getPassword());
            if (weak != null) {
                problems.add("Weak password: " + weak);
            }

            if (!problems.isEmpty()) {
                e.setIssue(TextUtils.join(", ", problems));
            }
        }
    }

    // Makes a random strong password (uses SecureRandom, not Random)
    public static String generate(int length) {
        String lower = "abcdefghijkmnopqrstuvwxyz";
        String upper = "ABCDEFGHJKLMNPQRSTUVWXYZ";
        String digits = "23456789";
        String symbols = "!@#$%^&*-_";
        String all = lower + upper + digits + symbols;

        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();

        // one of each kind first, so the password always passes our own check
        sb.append(lower.charAt(random.nextInt(lower.length())));
        sb.append(upper.charAt(random.nextInt(upper.length())));
        sb.append(digits.charAt(random.nextInt(digits.length())));
        sb.append(symbols.charAt(random.nextInt(symbols.length())));

        while (sb.length() < length) {
            sb.append(all.charAt(random.nextInt(all.length())));
        }

        // shuffle so the first 4 characters are not always in the same order
        char[] chars = sb.toString().toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }
        return new String(chars);
    }
}
