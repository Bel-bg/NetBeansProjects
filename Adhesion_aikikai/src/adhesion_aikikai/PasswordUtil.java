package adhesion_aikikai;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.jasypt.util.password.StrongPasswordEncryptor;

public final class PasswordUtil {

    private static final StrongPasswordEncryptor ENCRYPTOR = new StrongPasswordEncryptor();

    private PasswordUtil() {
    }

    public static String hasher(String motDePasse) {
        return ENCRYPTOR.encryptPassword(motDePasse);
    }

    public static boolean verifier(String motDePasse, String hashStocke) {
        if (hashStocke == null) {
            return false;
        }
        // Pont de migration : anciens comptes en SHA-256 hexadécimal.
        // À supprimer quand tous les comptes ont été ré-enregistrés avec Jasypt.
        if (hashStocke.matches("[0-9a-f]{64}")) {
            return MessageDigest.isEqual(
                    sha256(motDePasse).getBytes(StandardCharsets.UTF_8),
                    hashStocke.getBytes(StandardCharsets.UTF_8));
        }
        try {
            return ENCRYPTOR.checkPassword(motDePasse, hashStocke);
        } catch (RuntimeException e) {
            return false; // hash illisible (ex. placeholder en base)
        }
    }

    private static String sha256(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}