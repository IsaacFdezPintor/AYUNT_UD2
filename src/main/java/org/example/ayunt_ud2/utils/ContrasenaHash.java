package org.example.ayunt_ud2.utils;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Genera y verifica hashes de contraseñas mediante PBKDF2.
 */
public class ContrasenaHash {

    private static final int ITERACIONES = 600_000;
    private static final int TAMANO_HASH = 256;
    private static final int TAMANO_SALT = 16;

    /**
     * Genera un hash PBKDF2 con sal aleatoria e incluye los parámetros necesarios para verificarlo.
     * @param password contraseña utilizada en la operación
     * @return resultado de la operación descrita
     */
    public static String hash(String password) {
        byte[] salt = new byte[TAMANO_SALT];
        new SecureRandom().nextBytes(salt);

        byte[] hash = crearHash(password, salt, ITERACIONES);

        return "pbkdf2$" + ITERACIONES + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Comprueba una contraseña frente al hash PBKDF2 almacenado mediante comparación de tiempo constante.
     * @param passwordIntroducida contraseña en texto que se desea comprobar
     * @param hashGuardado hash PBKDF2 almacenado con el que se compara la contraseña
     * @return true si la contraseña coincide; false si no coincide o el hash no es válido
     */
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

    /**
     * Deriva los bytes del hash PBKDF2 a partir de la contraseña, la sal y las iteraciones.
     * @param password contraseña utilizada en la operación
     * @param salt sal aleatoria utilizada para derivar el hash
     * @param iteraciones número de iteraciones de PBKDF2
     * @return resultado de la operación descrita
     */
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