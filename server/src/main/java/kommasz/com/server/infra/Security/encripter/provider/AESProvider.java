
package kommasz.com.server.infra.Security.encripter.provider;

import kommasz.com.server.infra.Security.encripter.EncriptService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@Component
@Primary
public class AESProvider implements EncriptService {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";

    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;
    private static final int KEY_LENGTH = 32;

    private final SecretKeySpec secretKey;
    private final SecureRandom secureRandom;

    public AESProvider(
            @Value("${security.encryption.secret}") String secret
    ) {
        byte[] key = Base64.getDecoder().decode(secret);

        if (key.length != KEY_LENGTH) {
            throw new IllegalArgumentException(
                    "AES-256 requires a 32-byte encryption key."
            );
        }

        this.secretKey = new SecretKeySpec(key, ALGORITHM);
        this.secureRandom = new SecureRandom();
    }

    @Override
    public String encript(String plainText) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    secretKey,
                    new GCMParameterSpec(TAG_LENGTH, iv)
            );

            byte[] encrypted = cipher.doFinal(
                    plainText.getBytes(StandardCharsets.UTF_8)
            );

            // Format: IV + CipherText + Authentication Tag
            ByteBuffer buffer = ByteBuffer.allocate(
                    iv.length + encrypted.length
            );

            buffer.put(iv);
            buffer.put(encrypted);

            return Base64.getEncoder().encodeToString(buffer.array());

        } catch (Exception e) {
            throw new IllegalStateException("Encryption failed.", e);
        }
    }

    @Override
    public String decript(String cipherText) {
        try {
            byte[] decoded = Base64.getDecoder().decode(cipherText);

            if (decoded.length <= IV_LENGTH) {
                throw new IllegalArgumentException(
                        "Invalid encrypted payload."
                );
            }

            ByteBuffer buffer = ByteBuffer.wrap(decoded);

            byte[] iv = new byte[IV_LENGTH];
            buffer.get(iv);

            byte[] encrypted = new byte[buffer.remaining()];
            buffer.get(encrypted);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKey,
                    new GCMParameterSpec(TAG_LENGTH, iv)
            );

            byte[] decrypted = cipher.doFinal(encrypted);

            return new String(decrypted, StandardCharsets.UTF_8);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Decryption failed. Invalid ciphertext or encryption key.",
                    e
            );
        }
    }
}
