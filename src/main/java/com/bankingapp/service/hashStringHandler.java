package com.bankingapp.service;

import com.password4j.Argon2Function;
import com.password4j.Hash;
import com.password4j.HashBuilder;
import com.password4j.Password;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Properties;

public class hashStringHandler {
    protected Properties props = new Properties();

    public hashStringHandler() {
    }
    

    protected String getPepper() {
        try (FileInputStream input = new FileInputStream("src/main/java/com/bankingapp/configs/pepper.properties")) {
            props.load(input);
            return props.getProperty("pepper");
        } catch (IOException e) {
            e.printStackTrace();

        }
        return null;
    }

    protected Hash hashString(String str) {
        Hash hashStr = Password.hash(str)
                .addRandomSalt(32)
                .addPepper(getPepper())
                .withArgon2();

        return hashStr;
    }

    /// takes an unencrypted string and returns an encrypted Argon2 Hash String
    public String convertToArgon2(String str) {
        return getHashAsString(hashString(str));
    }

    // rebuilds a Hash object from an Argon2 string
    protected Hash getStringAsHash(String str) {
        Argon2Function function = Argon2Function.getInstanceFromHash(str);

        String[] parts = str.split("\\$");
        byte[] salt = Base64.getDecoder().decode(parts[4]);
        byte[] bytes = Base64.getDecoder().decode(parts[5]);

        return new Hash(function, str, bytes, salt);
    }

    protected String getHashAsString(Hash hash) {
        return hash.getResult();
    }

    /// returns true if the unencrypted string matches the Argon2 hash string
    public boolean checkHash(String initStr, String hashPass) {
        return Password.check(initStr, hashPass)
                .addPepper(getPepper())
                .withArgon2();
    }

    /**
     * Hashes an SSN for storage: HMAC-SHA256 keyed with the pepper, as 64 hex characters.
     */
    public String hashSsn(String ssn) {
        if (ssn == null || ssn.isBlank()) {
            throw new IllegalArgumentException("ssn must not be blank");
        }
        String pepper = getPepper();
        if (pepper == null || pepper.isBlank()) {
            throw new IllegalStateException("pepper missing from pepper.properties");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(("ssn:" + pepper).getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(ssn.replace("-", "").trim().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 is unavailable", e);
        }
    }

    /// returns true if the plain SSN matches a stored SSN hash from hashSsn
    public boolean checkSsn(String ssn, String storedHash) {
        if (ssn == null || ssn.isBlank() || storedHash == null) {
            return false;
        }
        // constant-time comparison
        return MessageDigest.isEqual(
                hashSsn(ssn).getBytes(StandardCharsets.UTF_8),
                storedHash.getBytes(StandardCharsets.UTF_8));
    }

}