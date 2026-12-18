package dev.tensor.misc.helpers.text.encryption;

import net.minecraft.src.ChatAllowedCharacters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Random;

/**
 * @author Hoosiers
 * @since 12-17-2026
 */

public final class PairedEncryptionMaps {

    public static PairedEncryptionMaps newPairedMap() {
        return new PairedEncryptionMaps();
    }

    public static PairedEncryptionMaps fromMaps(HashMap<Character, Character> raw, HashMap<Character, Character> encrypted) {
        return new PairedEncryptionMaps(raw, encrypted);
    }

    public static PairedEncryptionMaps fromClipboard(String clipboard) {
        return new PairedEncryptionMaps(clipboard);
    }

    private final ArrayList<Character> allowedChars = new ArrayList<>();

    private final HashMap<Character, Character> rawToEncryptedMap = new HashMap<>();
    private final HashMap<Character, Character> encryptedToRawMap = new HashMap<>();

    private final Random random = new Random();

    private PairedEncryptionMaps() {
        this.setUpAllowedChars();

        this.rawToEncryptedMap.clear();
        this.encryptedToRawMap.clear();

        this.setUpMaps();
    }

    private PairedEncryptionMaps(HashMap<Character, Character> raw, HashMap<Character, Character> encrypted) {
        this.setUpAllowedChars();

        this.rawToEncryptedMap.clear();
        this.rawToEncryptedMap.putAll(raw);

        this.encryptedToRawMap.clear();
        this.encryptedToRawMap.putAll(encrypted);
    }

    private PairedEncryptionMaps(String mapString) {
        this.setUpAllowedChars();

        this.rawToEncryptedMap.clear();
        this.encryptedToRawMap.clear();

        this.convertStringToMaps(mapString);
    }

    public HashMap<Character, Character> getRawToEncryptedMap() {
        return this.rawToEncryptedMap;
    }

    public HashMap<Character, Character> getEncryptedToRawMap() {
        return this.encryptedToRawMap;
    }

    public String toClipboardString() {
        StringBuilder stringBuilder = new StringBuilder();

        this.rawToEncryptedMap.forEach((c1, c2) -> stringBuilder.append(c1).append("§").append(c2).append("§"));

        String result = stringBuilder.toString();

        result = result.substring(0, result.length() - 1);

        return result;
    }

    private void setUpAllowedChars() {
        String fullList = ChatAllowedCharacters.allowedCharacters;

        for (int i = 0; i < fullList.length(); i++) {
            char found = fullList.charAt(i);

            if (!this.allowedChars.contains(found)) {
                this.allowedChars.add(fullList.charAt(i));
            }
        }
    }

    private void setUpMaps() {
        ArrayList<Character> shuffled = new ArrayList<>(this.allowedChars);

        Collections.shuffle(shuffled, this.random);

        for (int i = 0; i < this.allowedChars.size(); i++) {
            if (this.allowedChars.get(i).equals(shuffled.get(i))) {
                int swapIndex = (i == shuffled.size() - 1) ? i - 1 : i + 1;
                Collections.swap(shuffled, i, swapIndex);
            }
        }

        for (int i = 0; i < this.allowedChars.size(); i++) {
            this.rawToEncryptedMap.put(this.allowedChars.get(i), shuffled.get(i));
            this.encryptedToRawMap.put(shuffled.get(i), this.allowedChars.get(i));
        }
    }

    private void convertStringToMaps(String mapString) {
        ArrayList<Character> chars = new ArrayList<>();

        for (int i = 0; i < mapString.length(); i++) {
            char value = mapString.charAt(i);

            if (value == '§') {
                continue;
            }

            chars.add(value);
        }

        for (int i = 0; i < chars.size(); i += 2) {
            char raw1 = chars.get(i);
            char encrypted1 = chars.get(i + 1);

            this.rawToEncryptedMap.put(raw1, encrypted1);
            this.encryptedToRawMap.put(encrypted1, raw1);
        }
    }
}
