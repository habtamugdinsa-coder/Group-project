package com.studentpm.services;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Local sign-in accounts. Only salted password hashes are stored. */
public final class AccountStore {
    private final Path file;

    public AccountStore() {
        this(Path.of(System.getProperty("user.home"), ".student-project-manager", "accounts.tsv"));
    }

    public AccountStore(Path file) {
        this.file = file;
    }

    public void createAccount(String username, String password) {
        String name = clean(username);
        if (name.isEmpty()) throw new IllegalArgumentException("Username is required.");
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        if (find(name) != null) throw new IllegalArgumentException("That username is already taken.");
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String row = encode(name.getBytes(StandardCharsets.UTF_8)) + "\t" + encode(salt) + "\t"
                + encode(hash(password, salt)) + System.lineSeparator();
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, row, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException error) {
            throw new IllegalStateException("Could not save the account.", error);
        }
    }

    public boolean signIn(String username, String password) {
        String[] account = find(clean(username));
        if (account == null || password == null || password.isEmpty()) return false;
        byte[] salt = Base64.getDecoder().decode(account[1]);
        return MessageDigest.isEqual(Base64.getDecoder().decode(account[2]), hash(password, salt));
    }

    private String[] find(String username) {
        if (!Files.exists(file)) return null;
        try {
            for (String line : Files.readAllLines(file)) {
                String[] fields = line.split("\t");
                if (fields.length == 3 && new String(Base64.getDecoder().decode(fields[0]),
                        StandardCharsets.UTF_8).equalsIgnoreCase(username)) {
                    return fields;
                }
            }
            return null;
        } catch (IOException error) {
            throw new IllegalStateException("Could not read saved accounts.", error);
        }
    }

    private static String clean(String username) {
        return username == null ? "" : username.trim();
    }

    private static String encode(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static byte[] hash(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("Password hashing is unavailable.", error);
        } finally {
            spec.clearPassword();
        }
    }
}
