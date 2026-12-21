package com.example.passwordmanager;

import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class CryptoHelper {

    private static final int ITERATIONS = 100000;   // how many times the hash is repeated
    private static final String PREFIX = "v1:";     // marks encrypted text

    // The key lives ONLY in memory. It is never saved anywhere.
    private static SecretKeySpec key = null;

    // Makes the key from the user's password.
    // PBKDF2 = a slow, salted hash (HMAC-SHA256 repeated 100,000 times).
    // The salt (the user's uid) makes the key different for every user.
    public static void unlock(String masterPassword, String uid) {
        try {
            byte[] salt = ("passwords-app-v1:" + uid).getBytes(StandardCharsets.UTF_8);
            PBEKeySpec spec = new PBEKeySpec(masterPassword.toCharArray(), salt, ITERATIONS, 256);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            key = new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
            spec.clearPassword();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean isUnlocked() {
        return key != null;
    }

    public static void lock() {
        key = null;
    }

    // AES-256-GCM: scrambles the text and also detects if someone changed it
    public static String encrypt(String plain) {
        if (key == null) {
            throw new IllegalStateException("Vault is locked");
        }
        try {
            byte[] iv = new byte[12];                  // a new random IV for every encryption
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
            byte[] encrypted = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));

            // save IV + encrypted bytes together
            byte[] result = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, result, 0, iv.length);
            System.arraycopy(encrypted, 0, result, iv.length, encrypted.length);

            return PREFIX + Base64.encodeToString(result, Base64.NO_WRAP);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String decrypt(String stored) {
        if (stored == null || stored.isEmpty()) {
            return "";
        }
        if (!stored.startsWith(PREFIX)) {
            return stored;   // an old entry saved before encryption existed
        }
        try {
            byte[] all = Base64.decode(stored.substring(PREFIX.length()), Base64.NO_WRAP);
            byte[] iv = Arrays.copyOfRange(all, 0, 12);
            byte[] encrypted = Arrays.copyOfRange(all, 12, all.length);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";   // wrong key or damaged data
        }
    }
}