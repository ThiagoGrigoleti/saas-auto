package com.vehicledealer.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.ConstructorBinding;

import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@ConfigurationProperties(prefix = "rsa")
public class RsaKeyProperties {

    private final RSAPublicKey publicKey;
    private final RSAPrivateKey privateKey;

    @ConstructorBinding
    public RsaKeyProperties(String publicKey, String privateKey) {
        if (publicKey == null || publicKey.isBlank()) {
            throw new IllegalStateException("RSA_PUBLIC_KEY is not set. The auth-service cannot start without persistent RSA keys.");
        }
        if (privateKey == null || privateKey.isBlank()) {
            throw new IllegalStateException("RSA_PRIVATE_KEY is not set. The auth-service cannot start without persistent RSA keys.");
        }
        this.publicKey = decodePublicKey(publicKey);
        this.privateKey = decodePrivateKey(privateKey);
    }

    public RSAPublicKey getPublicKey() {
        return publicKey;
    }

    public RSAPrivateKey getPrivateKey() {
        return privateKey;
    }

    private static RSAPublicKey decodePublicKey(String base64) {
        try {
            byte[] decoded = Base64.getDecoder().decode(base64.strip());
            X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
            return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(spec);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to decode RSA_PUBLIC_KEY from Base64", ex);
        }
    }

    private static RSAPrivateKey decodePrivateKey(String base64) {
        try {
            byte[] decoded = Base64.getDecoder().decode(base64.strip());
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decoded);
            return (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(spec);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to decode RSA_PRIVATE_KEY from Base64", ex);
        }
    }
}
