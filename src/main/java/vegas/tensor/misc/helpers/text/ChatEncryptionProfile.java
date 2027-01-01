package vegas.tensor.misc.helpers.text;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Hoosiers
 * @since 12-31-2026
 */

public final class ChatEncryptionProfile {

    private static final long NO_BUCKET = Long.MIN_VALUE;

    private static final HashMap<String, Integer> COMMON_WORDS = new HashMap<>();

    public static HashMap<String, Integer> COMMON_WORDS() {
        if (COMMON_WORDS.isEmpty()) {
            COMMON_WORDS.put("the ", 5);
            COMMON_WORDS.put("you", 3);
            COMMON_WORDS.put("ing", 2);
            COMMON_WORDS.put("ing ", 2);
            COMMON_WORDS.put(" and ", 3);
            COMMON_WORDS.put("that", 2);
            COMMON_WORDS.put("this", 2);
            COMMON_WORDS.put("have", 2);
            COMMON_WORDS.put("what", 2);
            COMMON_WORDS.put("with", 2);
            COMMON_WORDS.put("lol", 4);
            COMMON_WORDS.put("lmao", 3);
            COMMON_WORDS.put("gg", 3);
            COMMON_WORDS.put("hey", 2);
            COMMON_WORDS.put("ok", 2);
            COMMON_WORDS.put("yes", 2);
            COMMON_WORDS.put(" is ", 2);
            COMMON_WORDS.put(" to ", 2);
            COMMON_WORDS.put(" a ", 1);
            COMMON_WORDS.put("for", 2);
            COMMON_WORDS.put("are", 2);
            COMMON_WORDS.put("was", 2);
            COMMON_WORDS.put("but", 2);
            COMMON_WORDS.put("not", 2);
            COMMON_WORDS.put("can", 2);
            COMMON_WORDS.put("just", 2);
            COMMON_WORDS.put("like", 2);
            COMMON_WORDS.put("get", 2);
            COMMON_WORDS.put("got", 2);
            COMMON_WORDS.put("how", 2);
            COMMON_WORDS.put("why", 2);
            COMMON_WORDS.put("when", 2);
            COMMON_WORDS.put("where", 2);
            COMMON_WORDS.put("who", 2);
            COMMON_WORDS.put("hi", 2);
            COMMON_WORDS.put("hello", 3);
            COMMON_WORDS.put("bye", 2);
            COMMON_WORDS.put("ty", 2);
            COMMON_WORDS.put("np", 2);
            COMMON_WORDS.put("brb", 2);
            COMMON_WORDS.put("omg", 2);
            COMMON_WORDS.put("wtf", 2);
            COMMON_WORDS.put("idk", 2);
            COMMON_WORDS.put("imo", 2);
            COMMON_WORDS.put("btw", 2);
            COMMON_WORDS.put("rn", 2);
            COMMON_WORDS.put("u ", 1);
            COMMON_WORDS.put(" ur ", 1);
        }

        return new HashMap<>(COMMON_WORDS);
    }

    private final char[] alphabet;
    private final byte[] key;

    private final int minBucketChars;
    private final int bucketTime;

    public ChatEncryptionProfile(char[] alphabet, String key, int minBucketChars, int bucketTime) {
        this.alphabet = alphabet.clone();

        byte[] raw = key == null ? new byte[0] : key.getBytes(StandardCharsets.UTF_8);

        byte[] newKey = new byte[32];

        for (int i = 0; i < 32; i++) {
            newKey[i] = (i < raw.length) ? raw[i] : 0;
        }

        this.key = newKey;

        this.minBucketChars = minBucketChars;
        this.bucketTime = bucketTime;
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

        if (toDecrypt.length() < this.minBucketChars) {
            return this.transform(toDecrypt, false, NO_BUCKET);
        }

        long nowBucket = (long) (System.currentTimeMillis() / (1000.0 * this.bucketTime));

        String best = this.transform(toDecrypt, false, nowBucket);
        int bestScore = this.getReadabilityScore(best);

        for (long testBucket = nowBucket - 1; testBucket <= nowBucket + 1; testBucket++) {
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

    /*
    Steps for encryption/decryption keystream:
    1. Decide whether this length of message uses a time bucket (length >= minBucketChars).
    2. Allocate IV material: 32-byte key + 4-byte message length + optional 8-byte bucket.
    3. Copy the secret key into the start of the material.
    4. Write the message length as 4 big-endian bytes.
    5. If using a bucket, write the defined time (this.bucketTime, seconds) bucket as 8 big-endian bytes
       (live clock on encrypt, candidate bucket on decrypt).
    6. SHA-256 the material and take the first 16 bytes as the AES-CTR IV.
    7. Run AES-CTR in encrypt mode over length zero bytes to produce the keystream.
     */

    private byte[] generateKeystream(int length, long forcedBucket) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding");

        boolean useBucket = length >= this.minBucketChars;
        byte[] ivMaterial = new byte[this.key.length + 4 + (useBucket ? 8 : 0)];

        System.arraycopy(this.key, 0, ivMaterial, 0, this.key.length);

        ivMaterial[this.key.length] = (byte) (length >>> 24);
        ivMaterial[this.key.length + 1] = (byte) (length >>> 16);
        ivMaterial[this.key.length + 2] = (byte) (length >>> 8);
        ivMaterial[this.key.length + 3] = (byte) length;

        if (useBucket) {
            long bucket = (forcedBucket != NO_BUCKET) ? forcedBucket : (System.currentTimeMillis() / (1000L * this.bucketTime));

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

        for (Map.Entry<String, Integer> entry : COMMON_WORDS().entrySet()) {
            if (lower.contains(entry.getKey())) {
                score += entry.getValue();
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