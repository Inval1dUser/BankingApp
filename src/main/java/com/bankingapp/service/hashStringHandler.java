package com.bankingapp.service;

import com.password4j.Hash;
import com.password4j.Password;

import java.io.FileInputStream;
import java.io.IOException;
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

    protected String getHashAsString(Hash hash) {
        return hash.getResult();
    }

    protected boolean checkHash(String initStr, String hashPass) {
        return Password.check(initStr, hashPass)
                .addPepper(getPepper())
                .withArgon2();
    }
}