package com.example.bankcards.util;

import com.example.bankcards.exception.ApiException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

@Component
public class CryptoService {

    private final String rawKey;
    private SecretKeySpec keySpec;

    public CryptoService(@Value("${app.crypto.key}") String rawKey) {
        this.rawKey = rawKey;
    }

    @PostConstruct
    public void init() {
        try {
            byte[] key = Base64.getDecoder().decode(rawKey);
            byte[] hashed = MessageDigest.getInstance("SHA-256").digest(key);
            byte[] keyBytes = new byte[16];
            System.arraycopy(hashed, 0, keyBytes, 0, 16);
            this.keySpec = new SecretKeySpec(keyBytes, "AES");
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Crypto initialization failed");
        }
    }

    public String encrypt(String value) {
        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Card encryption failed");
        }
    }
}
