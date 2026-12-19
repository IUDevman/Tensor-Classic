package dev.tensor.misc.helpers.text.encryption;

import dev.tensor.misc.imp.Globals;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * @author Hoosiers
 * @since 12-17-2026
 */

public final class ChatEncryptionProfile implements Globals {

    private final HashMap<Character, Character> rawToEncryptedMap = new HashMap<>();
    private final HashMap<Character, Character> encryptedToRawMap = new HashMap<>();

    private final HashMap<Character, Character> lowerToUpperMap = new HashMap<>();
    private final HashMap<Character, Character> upperToLowerMap = new HashMap<>();

    private final HashMap<Character, Character> fToRMap = new HashMap<>();
    private final HashMap<Character, Character> rToFMap = new HashMap<>();

    private final HashMap<Integer, AdditionalEncryptionStrategy> additionalEncryptionStrategies = new HashMap<>();

    private final String abcs = "abcdefghijklmnopqrstuvwxyz";
    private final String ABCS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final String numbers = "0123456789";

    public ChatEncryptionProfile(HashMap<Character, Character> rawMap, HashMap<Character, Character> encryptedMap) {
        this.setUpMaps(rawMap, encryptedMap);
    }

    private void setUpMaps(HashMap<Character, Character> rawMap, HashMap<Character, Character> encryptedMap) {
        this.rawToEncryptedMap.clear();
        this.rawToEncryptedMap.putAll(rawMap);

        this.encryptedToRawMap.clear();
        this.encryptedToRawMap.putAll(encryptedMap);

        for (int i = 0; i < this.abcs.length(); i++) {

            char lowercase = this.abcs.charAt(i);
            char UPPERCASE = this.ABCS.charAt(i);

            this.lowerToUpperMap.put(lowercase, UPPERCASE);
            this.upperToLowerMap.put(UPPERCASE, lowercase);
        }

        String reversedNumbers = new StringBuilder(this.numbers).reverse().toString();

        for (int i = 0; i < this.numbers.length(); i++) {

            char forward = this.numbers.charAt(i);
            char reverse = reversedNumbers.charAt(i);

            this.fToRMap.put(forward, reverse);
            this.rToFMap.put(reverse, forward);
        }
    }

    public void updateEncryptionMaps(PairedEncryptionMaps pairedEncryptionMaps) {
        this.rawToEncryptedMap.clear();
        this.rawToEncryptedMap.putAll(pairedEncryptionMaps.getRawToEncryptedMap());

        this.encryptedToRawMap.clear();
        this.encryptedToRawMap.putAll(pairedEncryptionMaps.getEncryptedToRawMap());
    }

    public void updateStrategyMap(HashMap<Integer, AdditionalEncryptionStrategy> toAdd) {
        this.additionalEncryptionStrategies.clear();

        this.additionalEncryptionStrategies.putAll(toAdd);
    }

    public String encryptMessage(String toEncrypt) {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < toEncrypt.length(); i++) {
            char original = toEncrypt.charAt(i);
            char encrypted = this.rawToEncryptedMap.get(original);

            builder.append(encrypted);
        }

        final String[] result = {builder.toString()};

        if (result[0].length() > 94) {
            result[0] = result[0].substring(0, 93);
        }

        if (!this.additionalEncryptionStrategies.isEmpty() && result[0].length() > 2) {

            Map<Integer, AdditionalEncryptionStrategy> sortedMap = new TreeMap<>(this.additionalEncryptionStrategies);

            for (AdditionalEncryptionStrategy strategy : sortedMap.values()) {
                String toRun = result[0];

                result[0] = strategy.encryptDecrypt(toRun, false, strategy.equals(AdditionalEncryptionStrategy.Inverse_Numbers) ? this.fToRMap : this.lowerToUpperMap, strategy.equals(AdditionalEncryptionStrategy.Inverse_Numbers) ? this.rToFMap : this.upperToLowerMap);
            }
        }

        return "¿tc" + result[0] + "¿tc";
    }

    public String decryptMessage(String toDecrypt) {
        StringBuilder builder = new StringBuilder();

        final String[] result = {toDecrypt.substring(3)};

        result[0] = result[0].substring(0, result[0].length() - 3);

        if (!this.additionalEncryptionStrategies.isEmpty() && result[0].length() > 2) {

            Map<Integer, AdditionalEncryptionStrategy> sortedMap = new TreeMap<>(Collections.reverseOrder());
            sortedMap.putAll(this.additionalEncryptionStrategies);

            for (AdditionalEncryptionStrategy strategy : sortedMap.values()) {
                String toRun = result[0];

                result[0] = strategy.encryptDecrypt(toRun, true, strategy.equals(AdditionalEncryptionStrategy.Inverse_Numbers) ? this.fToRMap : this.lowerToUpperMap, strategy.equals(AdditionalEncryptionStrategy.Inverse_Numbers) ? this.rToFMap : this.upperToLowerMap);
            }
        }

        for (int i = 0; i < result[0].length(); i++) {
            char original = result[0].charAt(i);
            char decrypted = this.encryptedToRawMap.get(original);

            builder.append(decrypted);
        }

        return builder.toString();
    }

    public enum AdditionalEncryptionStrategy {
        Inverse,
        Inverse_Numbers,
        Flip_Caps,
        Flip_Halves,
        One_Two_Inversion,
        Start_End_Inversion;

        @SuppressWarnings("unchecked")
        public String encryptDecrypt(String input, boolean decrypt, Object... additional) {

            switch (this) {
                case Inverse:
                    return new StringBuilder(input).reverse().toString();

                case Inverse_Numbers:
                case Flip_Caps:
                    HashMap<Character, Character> fToRMap = (HashMap<Character, Character>) additional[0];
                    HashMap<Character, Character> rToFMap = (HashMap<Character, Character>) additional[1];

                    StringBuilder result = new StringBuilder();

                    for (int i = 0; i < input.length(); i++) {
                        char part = input.charAt(i);

                        if (fToRMap.containsKey(part)) {
                            result.append(fToRMap.get(part));

                        } else if (rToFMap.containsKey(part)) {
                            result.append(rToFMap.get(part));

                        } else {
                            result.append(part);
                        }
                    }

                    return result.toString();

                case Flip_Halves:
                    if (input.length() < 2) {
                        return input;
                    }

                    int half = input.length() / 2;

                    String left = input.substring(0, half);
                    String right = input.substring(half);

                    int lLength = left.length();
                    int rLength = right.length();

                    if (lLength == rLength) {
                        return right + left;

                    } else {
                        int max = lLength;

                        if (rLength > max) {
                            max = rLength;
                        }

                        if (decrypt) {
                            left = input.substring(0, lLength == max ? rLength : lLength);
                            right = input.substring(lLength == max ? rLength : lLength);

                            return right + left;

                        } else {
                            left = input.substring(0, max);
                            right = input.substring(max);

                            return right + left;
                        }
                    }

                case One_Two_Inversion:

                    StringBuilder builder = new StringBuilder();

                    for (int i = 0; i < input.length(); i += 2) {

                        if (i + 1 < input.length()) {
                            char first = input.charAt(i);
                            char second = input.charAt(i + 1);

                            builder.append(second).append(first);
                            continue;
                        }

                        builder.append(input.charAt(i));
                    }

                    return builder.toString();


                case Start_End_Inversion:

                    if (input.length() <= 2) {
                        return input;
                    }

                    HashMap<Integer, Character> mapped = new HashMap<>();

                    for (int i = 0; i < input.length(); i++) {

                        if (input.length() - 1 - i < 0) {
                            continue;
                        }

                        if (i == input.length() - 1 - i) {
                            mapped.put(i, input.charAt(i));
                            continue;
                        }

                        char start = input.charAt(i);
                        char end = input.charAt(input.length() - 1 - i);

                        mapped.put(i, end);
                        mapped.put(input.length() - 1 - i, start);
                    }

                    StringBuilder builder1 = new StringBuilder();

                    for (int i = 0; i < mapped.size(); i++) {
                        builder1.append(mapped.get(i));
                    }

                    return builder1.toString();
            }

            return input;
        }
    }
}
