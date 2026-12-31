package vegas.tensor.misc.helpers.text;

import vegas.tensor.misc.helpers.TensorLogger;
import vegas.tensor.misc.imp.Globals;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;

/**
 * @author Hoosiers
 * @since 12-31-2026
 */
public final class ChatEASEncryptionProfile implements Globals {

    private final char[] alphabet;
    private final byte[] key;

    public ChatEASEncryptionProfile(char[] alphabet, String key) {
        this.alphabet = alphabet.clone();

        byte[] raw = key == null ? new byte[0] : key.getBytes(StandardCharsets.UTF_8);

        byte[] newKey = new byte[32];

        for (int i = 0; i < 32; i++) {
            newKey[i] = (i < raw.length) ? raw[i] : 0;
        }

        this.key = newKey;
    }

    public String encrypt(String toEncrypt) {
        if (toEncrypt == null || toEncrypt.isEmpty()) {
            return toEncrypt;
        }

        return this.transform(toEncrypt, true);
    }

    public String decrypt(String toDecrypt) {
        if (toDecrypt == null || toDecrypt.isEmpty()) {
            return toDecrypt;
        }

        return this.transform(toDecrypt, false);
    }

    private String transform(String input, boolean encrypt) {
        try {
            byte[] keystream = this.generateKeystream(input.length());

            char[] out = new char[input.length()];

            for (int i = 0; i < input.length(); i++) {
                char original = input.charAt(i);

                int foundChar = this.indexOf(original);

                if (foundChar < 0) {
                    out[i] = original;
                    continue;
                }

                int clampedKeyStream = (keystream[i] & 0xFF) % this.alphabet.length;

                int resultChar;

                if (encrypt) {
                    resultChar = (foundChar + clampedKeyStream) % this.alphabet.length;

                } else {
                    resultChar = foundChar - clampedKeyStream;

                    if (resultChar < 0) {
                        resultChar += this.alphabet.length;
                    }
                }

                out[i] = this.alphabet[resultChar];
            }

            return new String(out);

        } catch (Exception ignored) {
            this.getTensorLogger().log("Failed to transform message in EncryptedChat!", TensorLogger.Level.WARN);
            return input;
        }
    }

    private byte[] generateKeystream(int length) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding");

        byte[] ivMaterial = new byte[this.key.length + 4];
        System.arraycopy(this.key, 0, ivMaterial, 0, this.key.length);

        ivMaterial[this.key.length] = (byte) (length >>> 24);
        ivMaterial[this.key.length + 1] = (byte) (length >>> 16);
        ivMaterial[this.key.length + 2] = (byte) (length >>> 8);
        ivMaterial[this.key.length + 3] = (byte) length;

        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        byte[] hash = messageDigest.digest(ivMaterial);

        byte[] iv = new byte[16];
        System.arraycopy(hash, 0, iv, 0, 16);

        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(this.key, "AES"), new IvParameterSpec(iv));

        byte[] zeros = new byte[length];
        return cipher.doFinal(zeros);
    }

    private int indexOf(char c) {
        for (int i = 0; i < this.alphabet.length; i++) {
            if (this.alphabet[i] == c) {
                return i;
            }
        }

        return -1;
    }
}