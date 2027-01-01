package com.studentpm.services;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AccountStoreTest {
    @TempDir Path folder;

    @Test
    void signsInOnlyWithTheRightPasswordAndStoresNoPlainText() throws Exception {
        Path file = folder.resolve("accounts.tsv");
        new AccountStore(file).createAccount("abel", "secret123");
        AccountStore reloaded = new AccountStore(file);
        assertTrue(reloaded.signIn("Abel", "secret123"));
        assertFalse(reloaded.signIn("abel", "wrong-password"));
        assertFalse(reloaded.signIn("nobody", "secret123"));
        assertFalse(Files.readString(file).contains("secret123"));
    }

    @Test
    void rejectsDuplicateNamesAndShortPasswords() {
        AccountStore accounts = new AccountStore(folder.resolve("accounts.tsv"));
        accounts.createAccount("abel", "secret123");
        assertThrows(IllegalArgumentException.class, () -> accounts.createAccount("ABEL", "another123"));
        assertThrows(IllegalArgumentException.class, () -> accounts.createAccount("sara", "123"));
    }
}
