package vegas.tensor.misc.helpers.text;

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

public final class ChatEncryptionProfile {

    private static final long NO_BUCKET = Long.MIN_VALUE;

    private final char[] alphabet;
    private final byte[] key;

    private final String[] commonWords = new String[]{
            "the ", "you", "ing", "ing ", " and ", "that", "this", "have",
            "what", "with", "lol", "lmao", "gg", "hey", "ok", "yes",
            " is ", " to ", " a ", "for", "are", "was", "but", "not",
            "can", "just", "like", "get", "got", "how", "why", "when",
            "where", "who", "hi", "hello", "bye", "ty", "np", "brb",
            "omg", "wtf", "idk", "imo", "btw", "rn", "u ", " ur "
    };

    private final int[] commonScores = new int[]{
            5, 3, 2, 2, 3, 2, 2, 2,
            2, 2, 4, 3, 3, 2, 2, 2,
            2, 2, 1, 2, 2, 2, 2, 2,
            2, 2, 2, 2, 2, 2, 2, 2,
            2, 2, 2, 3, 2, 2, 2, 2,
            2, 2, 2, 2, 2, 2, 1, 1
    };

    public ChatEncryptionProfile(char[] alphabet, String key) {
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

        return this.transform(toEncrypt, true, NO_BUCKET);
    }

    public String decrypt(String toDecrypt) {
        if (toDecrypt == null || toDecrypt.isEmpty()) {
            return toDecrypt;
        }

        if (toDecrypt.length() <= 8) {
            return this.transform(toDecrypt, false, NO_BUCKET);
        }

        int nowBucket = Math.toIntExact(System.currentTimeMillis() / 10000L);

        String best = this.transform(toDecrypt, false, nowBucket);
        int bestScore = this.getReadabilityScore(best);

        for (int testBucket = nowBucket - 1; testBucket <= nowBucket + 1; testBucket++) {
            if (testBucket == nowBucket) {
                continue;
            }

            String candidate = this.transform(toDecrypt, false, testBucket);
            int score = this.getReadabilityScore(candidate);

            if (score >= bestScore + 4) {
                bestScore = score;
                best = candidate;
            }
        }

        return best;
    }

    private String transform(String input, boolean encrypt, long forcedBucket) {
        try {
            byte[] keystream = this.generateKeystream(input.length(), forcedBucket);
            char[] out = new char[input.length()];

            for (int i = 0; i < input.length(); i++) {
                char original = input.charAt(i);
                int foundChar = this.indexOf(original);

                if (foundChar < 0) {
                    out[i] = original;
                    continue;
                }

                int keyStream = (keystream[i] & 0xFF) % this.alphabet.length;
                int resultChar;

                if (encrypt) {
                    resultChar = Math.floorMod(foundChar + keyStream, this.alphabet.length);
                } else {
                    resultChar = Math.floorMod(foundChar - keyStream, this.alphabet.length);
                }

                if (resultChar < 0 || resultChar >= this.alphabet.length) {
                    out[i] = original;

                } else {
                    out[i] = this.alphabet[resultChar];
                }
            }

            return new String(out);

        } catch (Exception ignored) {
            return input;
        }
    }

    private byte[] generateKeystream(int length, long forcedBucket) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding");

        boolean useBucket = length > 8;
        byte[] ivMaterial = new byte[this.key.length + 4 + (useBucket ? 8 : 0)];

        System.arraycopy(this.key, 0, ivMaterial, 0, this.key.length);

        ivMaterial[this.key.length] = (byte) (length >>> 24);
        ivMaterial[this.key.length + 1] = (byte) (length >>> 16);
        ivMaterial[this.key.length + 2] = (byte) (length >>> 8);
        ivMaterial[this.key.length + 3] = (byte) length;

        if (useBucket) {
            long bucket = (forcedBucket != NO_BUCKET) ? forcedBucket : System.currentTimeMillis() / 10000L;

            for (int i = 0; i < 8; i++) {
                ivMaterial[this.key.length + 4 + i] = (byte) (bucket >>> (56 - i * 8));
            }
        }

        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        byte[] hash = messageDigest.digest(ivMaterial);

        byte[] iv = new byte[16];
        System.arraycopy(hash, 0, iv, 0, 16);

        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(this.key, "AES"), new IvParameterSpec(iv));

        return cipher.doFinal(new byte[length]);
    }

    private int getReadabilityScore(String toTest) {
        if (toTest == null || toTest.isEmpty()) {
            return 0;
        }

        int score = 0;

        for (int i = 0; i < toTest.length(); i++) {
            char textChar = toTest.charAt(i);

            if ((textChar >= 'a' && textChar <= 'z') || (textChar >= 'A' && textChar <= 'Z') || textChar == ' ') {
                score += 2;

            } else if (textChar >= '0' && textChar <= '9') {
                score += 1;
            }
        }

        String lower = toTest.toLowerCase();

        for (int i = 0; i < this.commonWords.length; i++) {
            if (lower.contains(this.commonWords[i])) {
                score += this.commonScores[i];
            }
        }

        return score;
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