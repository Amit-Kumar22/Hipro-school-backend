package com.hipro.school.backend.security;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Encrypts the password a school hands out, so an admin can look it up again without it lying
 * readable in the database or its backups. Signing in never uses this copy, only the hash.
 */
@Component
public class IssuedPasswordCipher {

	private static final String ALGORITHM = "AES/GCM/NoPadding";
	private static final int IV_BYTES = 12;
	private static final int TAG_BITS = 128;

	private final SecretKeySpec key;
	private final SecureRandom random = new SecureRandom();

	/** The key comes from this deployment's own JWT secret; after changing that, passwords need a reset to be seen. */
	public IssuedPasswordCipher(@Value("${application.security.jwt.secret-key}") String secret)
			throws GeneralSecurityException {
		byte[] digest = MessageDigest.getInstance("SHA-256")
				.digest(("issued-password:" + secret).getBytes(StandardCharsets.UTF_8));
		this.key = new SecretKeySpec(digest, "AES");
	}

	public String encrypt(String password) {
		try {
			byte[] iv = new byte[IV_BYTES];
			random.nextBytes(iv);
			Cipher cipher = Cipher.getInstance(ALGORITHM);
			cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
			byte[] encrypted = cipher.doFinal(password.getBytes(StandardCharsets.UTF_8));
			return Base64.getEncoder()
					.encodeToString(ByteBuffer.allocate(iv.length + encrypted.length).put(iv).put(encrypted).array());
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("Could not encrypt the password", e);
		}
	}

	/** Empty when there is nothing stored or it was stored under another key. */
	public Optional<String> decrypt(String stored) {
		if (stored == null) {
			return Optional.empty();
		}
		try {
			byte[] data = Base64.getDecoder().decode(stored);
			Cipher cipher = Cipher.getInstance(ALGORITHM);
			cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, data, 0, IV_BYTES));
			return Optional.of(new String(cipher.doFinal(data, IV_BYTES, data.length - IV_BYTES), StandardCharsets.UTF_8));
		} catch (GeneralSecurityException | IllegalArgumentException e) {
			return Optional.empty();
		}
	}
}
