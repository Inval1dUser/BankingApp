package com.bankingapp.service;

import com.password4j.Argon2Function;
import com.password4j.Hash;
import com.password4j.Password;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Base64;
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

}