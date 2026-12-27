package vegas.tensor.misc.helpers.text.encryption;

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

    public String toClipboardString() {
        StringBuilder stringBuilder = new StringBuilder();

        HashMap<Character, String> EXPORT_MAP = DefaultEncryptionTables.GET_EXPORT_CONVERSION_MAP();

        this.rawToEncryptedMap.forEach((c1, c2) -> stringBuilder.append(EXPORT_MAP.get(c1)).append("-").append(EXPORT_MAP.get(c2)).append("-"));

        String result = stringBuilder.toString();

        result = result.substring(0, result.length() - 1);

        return result;
    }

    private void convertStringToMaps(String mapString) {
        String[] split = mapString.split("-");

        HashMap<String, Character> IMPORT_MAP = DefaultEncryptionTables.GET_IMPORT_CONVERSION_MAP();

        for (int i = 0; i < split.length; i += 2) {
            if (split[i] == null || split[i].isEmpty() || split[i].equalsIgnoreCase(" ")) {
                continue;
            }

            String foundRaw = split[i];
            char convertedRaw = IMPORT_MAP.get(foundRaw);

            if (i + 1 >= split.length || split[i + 1] == null || split[i + 1].isEmpty() || split[i + 1].equalsIgnoreCase(" ")) {
                continue;
            }

            String foundEncrypted = split[i + 1];
            char convertedEncrypted = IMPORT_MAP.get(foundEncrypted);

            this.rawToEncryptedMap.put(convertedRaw, convertedEncrypted);
            this.encryptedToRawMap.put(convertedEncrypted, convertedRaw);
        }
    }
}
