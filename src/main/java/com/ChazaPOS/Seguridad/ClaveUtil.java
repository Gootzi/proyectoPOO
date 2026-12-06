package com.ChazaPOS.Seguridad;

import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Hash de claves con PBKDF2 (viene con el JDK, sin librerías extra). */
public final class ClaveUtil {
    private static final int ITERACIONES = 120_000;
    private static final int BITS = 256;

    private ClaveUtil() {}

    public static String nuevoSalt() {
        byte[] s = new byte[16];
        new SecureRandom().nextBytes(s);
        return Base64.getEncoder().encodeToString(s);
    }

    public static String hash(char[] clave, String saltBase64) {
        try {
            KeySpec spec = new PBEKeySpec(clave, Base64.getDecoder().decode(saltBase64), ITERACIONES, BITS);
            byte[] h = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(h);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo calcular el hash", e);
        }
    }

    public static boolean verificar(char[] clave, String saltBase64, String hashEsperado) {
        return java.security.MessageDigest.isEqual(
                hash(clave, saltBase64).getBytes(), hashEsperado.getBytes());
    }
}
