package com.foodwise.service;

import com.foodwise.entity.AppUser;
import com.foodwise.repository.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;

/**
 * Sign-in for the fixed team accounts (seeded by migration V6).
 * Passwords are checked against a PBKDF2 hash using only the JDK's own crypto classes.
 * Stored format: {@code pbkdf2-sha256$<iterations>$<salt base64>$<hash base64>}.
 */
@Service
@Transactional(readOnly = true)
public class AuthService {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;

    private final AppUserRepository users;

    public AuthService(AppUserRepository users) {
        this.users = users;
    }

    /** The user, if the name exists and the password matches. Names ignore case; passwords don't. */
    public Optional<AppUser> login(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }
        return users.findByUsername(username.trim().toLowerCase(Locale.ROOT))
                .filter(user -> matches(password, user.getPasswordHash()));
    }

    /** Makes a new salted hash, e.g. to add an account in a migration. */
    public static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return "pbkdf2-sha256$" + ITERATIONS + "$" + base64(salt) + "$" + base64(pbkdf2(password, salt, ITERATIONS));
    }

    public static boolean matches(String password, String stored) {
        String[] parts = stored.split("\\$");
        if (parts.length != 4) {
            return false;
        }
        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] expected = Base64.getDecoder().decode(parts[3]);
        byte[] actual = pbkdf2(password, salt, Integer.parseInt(parts[1]));
        return MessageDigest.isEqual(expected, actual); // constant time: no timing hints
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS);
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 is not available in this JDK", e);
        }
    }

    private static String base64(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }
}
