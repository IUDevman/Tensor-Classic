package dev.tensor.misc.helpers.text;

import java.util.HashMap;

/**
 * @author Hoosiers
 * @since 12-20-2026
 */

public class Translit {

    private static final HashMap<Character, String> RUSSIAN_TRANSLIT = new HashMap<>();

    public static String russianToTranslit(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        if (RUSSIAN_TRANSLIT.isEmpty()) {
            RUSSIAN_TRANSLIT.put('а', "a");
            RUSSIAN_TRANSLIT.put('б', "b");
            RUSSIAN_TRANSLIT.put('в', "v");
            RUSSIAN_TRANSLIT.put('г', "g");
            RUSSIAN_TRANSLIT.put('д', "d");
            RUSSIAN_TRANSLIT.put('е', "e");
            RUSSIAN_TRANSLIT.put('ё', "yo");
            RUSSIAN_TRANSLIT.put('ж', "zh");
            RUSSIAN_TRANSLIT.put('з', "z");
            RUSSIAN_TRANSLIT.put('и', "i");
            RUSSIAN_TRANSLIT.put('й', "y");
            RUSSIAN_TRANSLIT.put('к', "k");
            RUSSIAN_TRANSLIT.put('л', "l");
            RUSSIAN_TRANSLIT.put('м', "m");
            RUSSIAN_TRANSLIT.put('н', "n");
            RUSSIAN_TRANSLIT.put('о', "o");
            RUSSIAN_TRANSLIT.put('п', "p");
            RUSSIAN_TRANSLIT.put('р', "r");
            RUSSIAN_TRANSLIT.put('с', "s");
            RUSSIAN_TRANSLIT.put('т', "t");
            RUSSIAN_TRANSLIT.put('у', "u");
            RUSSIAN_TRANSLIT.put('ф', "f");
            RUSSIAN_TRANSLIT.put('х', "kh");
            RUSSIAN_TRANSLIT.put('ц', "ts");
            RUSSIAN_TRANSLIT.put('ч', "ch");
            RUSSIAN_TRANSLIT.put('ш', "sh");
            RUSSIAN_TRANSLIT.put('щ', "shch");
            RUSSIAN_TRANSLIT.put('ъ', "");
            RUSSIAN_TRANSLIT.put('ы', "y");
            RUSSIAN_TRANSLIT.put('ь', "");
            RUSSIAN_TRANSLIT.put('э', "e");
            RUSSIAN_TRANSLIT.put('ю', "yu");
            RUSSIAN_TRANSLIT.put('я', "ya");
            RUSSIAN_TRANSLIT.put('А', "A");
            RUSSIAN_TRANSLIT.put('Б', "B");
            RUSSIAN_TRANSLIT.put('В', "V");
            RUSSIAN_TRANSLIT.put('Г', "G");
            RUSSIAN_TRANSLIT.put('Д', "D");
            RUSSIAN_TRANSLIT.put('Е', "E");
            RUSSIAN_TRANSLIT.put('Ё', "Yo");
            RUSSIAN_TRANSLIT.put('Ж', "Zh");
            RUSSIAN_TRANSLIT.put('З', "Z");
            RUSSIAN_TRANSLIT.put('И', "I");
            RUSSIAN_TRANSLIT.put('Й', "Y");
            RUSSIAN_TRANSLIT.put('К', "K");
            RUSSIAN_TRANSLIT.put('Л', "L");
            RUSSIAN_TRANSLIT.put('М', "M");
            RUSSIAN_TRANSLIT.put('Н', "N");
            RUSSIAN_TRANSLIT.put('О', "O");
            RUSSIAN_TRANSLIT.put('П', "P");
            RUSSIAN_TRANSLIT.put('Р', "R");
            RUSSIAN_TRANSLIT.put('С', "S");
            RUSSIAN_TRANSLIT.put('Т', "T");
            RUSSIAN_TRANSLIT.put('У', "U");
            RUSSIAN_TRANSLIT.put('Ф', "F");
            RUSSIAN_TRANSLIT.put('Х', "Kh");
            RUSSIAN_TRANSLIT.put('Ц', "Ts");
            RUSSIAN_TRANSLIT.put('Ч', "Ch");
            RUSSIAN_TRANSLIT.put('Ш', "Sh");
            RUSSIAN_TRANSLIT.put('Щ', "Shch");
            RUSSIAN_TRANSLIT.put('Ъ', "");
            RUSSIAN_TRANSLIT.put('Ы', "Y");
            RUSSIAN_TRANSLIT.put('Ь', "");
            RUSSIAN_TRANSLIT.put('Э', "E");
            RUSSIAN_TRANSLIT.put('Ю', "Yu");
            RUSSIAN_TRANSLIT.put('Я', "Ya");
        }

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {

            char toTranslate = text.charAt(i);

            String translated = RUSSIAN_TRANSLIT.get(toTranslate);

            if (RUSSIAN_TRANSLIT.get(toTranslate) != null) {
                builder.append(translated);

            } else {
                builder.append(toTranslate);
            }
        }

        return builder.toString();
    }
}
