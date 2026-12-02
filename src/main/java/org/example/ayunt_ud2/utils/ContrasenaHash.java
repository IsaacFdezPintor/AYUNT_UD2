package org.example.ayunt_ud2.utils;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class ContrasenaHash {

    private static final int ITERACIONES = 600_000;
    private static final int TAMANO_HASH = 256;
    private static final int TAMANO_SALT = 16;

    public static String hash(String password) {
        byte[] salt = new byte[TAMANO_SALT];
        new SecureRandom().nextBytes(salt);

        byte[] hash = crearHash(password, salt, ITERACIONES);

        return "pbkdf2$" + ITERACIONES + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificar(String passwordIntroducida, String hashGuardado) {
        try {
            String[] partes = hashGuardado.split("\\$");

            if (partes.length != 4 || !partes[0].equals("pbkdf2")) {
                return false;
            }

            int iteraciones = Integer.parseInt(partes[1]);
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] hashOriginal = Base64.getDecoder().decode(partes[3]);
            byte[] hashIntroducido = crearHash(passwordIntroducida, salt, iteraciones);

            return MessageDigest.isEqual(hashOriginal, hashIntroducido);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] crearHash(String password, byte[] salt, int iteraciones) {
        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, iteraciones, TAMANO_HASH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo generar el hash", e);
        } finally {
            spec.clearPassword();
        }
    }
}