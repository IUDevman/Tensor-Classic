package vegas.tensor.misc.helpers.text;

import java.util.HashMap;

/**
 * @author Hoosiers
 * @since 12-20-2026
 */

public final class Translit {

    private Translit() {

    }

    private static final HashMap<Character, String> GENERAL_TRANSLIT = new HashMap<>();

    private static final HashMap<Character, String> RUSSIAN_TRANSLIT = new HashMap<>();
    private static final HashMap<Character, String> BULGARIAN_TRANSLIT = new HashMap<>();
    private static final HashMap<Character, String> UKRAINIAN_TRANSLIT = new HashMap<>();
    private static final HashMap<Character, String> GREEK_TRANSLIT = new HashMap<>();

    public static String postTranslit(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        if (GENERAL_TRANSLIT.isEmpty()) {
            GENERAL_TRANSLIT.put('À', "A");
            GENERAL_TRANSLIT.put('Á', "A");
            GENERAL_TRANSLIT.put('Â', "A");
            GENERAL_TRANSLIT.put('Ã', "A");
            GENERAL_TRANSLIT.put('Ą', "A");
            GENERAL_TRANSLIT.put('ą', "a");
            GENERAL_TRANSLIT.put('ã', "a");
            GENERAL_TRANSLIT.put('Ć', "C");
            GENERAL_TRANSLIT.put('ć', "c");
            GENERAL_TRANSLIT.put('Č', "C");
            GENERAL_TRANSLIT.put('č', "c");
            GENERAL_TRANSLIT.put('Ď', "D");
            GENERAL_TRANSLIT.put('ď', "d");
            GENERAL_TRANSLIT.put('È', "E");
            GENERAL_TRANSLIT.put('Ê', "E");
            GENERAL_TRANSLIT.put('Ë', "E");
            GENERAL_TRANSLIT.put('Ę', "E");
            GENERAL_TRANSLIT.put('Ě', "E");
            GENERAL_TRANSLIT.put('É', "E");
            GENERAL_TRANSLIT.put('ę', "e");
            GENERAL_TRANSLIT.put('é', "e");
            GENERAL_TRANSLIT.put('è', "e");
            GENERAL_TRANSLIT.put('ë', "e");
            GENERAL_TRANSLIT.put('ě', "e");
            GENERAL_TRANSLIT.put('Ğ', "G");
            GENERAL_TRANSLIT.put('ğ', "g");
            GENERAL_TRANSLIT.put('Ì', "I");
            GENERAL_TRANSLIT.put('Í', "I");
            GENERAL_TRANSLIT.put('Î', "I");
            GENERAL_TRANSLIT.put('Ï', "I");
            GENERAL_TRANSLIT.put('İ', "I");
            GENERAL_TRANSLIT.put('ı', "i");
            GENERAL_TRANSLIT.put('Ł', "L");
            GENERAL_TRANSLIT.put('ł', "l");
            GENERAL_TRANSLIT.put('Ń', "N");
            GENERAL_TRANSLIT.put('ń', "n");
            GENERAL_TRANSLIT.put('Ň', "N");
            GENERAL_TRANSLIT.put('ň', "n");
            GENERAL_TRANSLIT.put('Ò', "O");
            GENERAL_TRANSLIT.put('Ó', "O");
            GENERAL_TRANSLIT.put('Ô', "O");
            GENERAL_TRANSLIT.put('Õ', "O");
            GENERAL_TRANSLIT.put('õ', "o");
            GENERAL_TRANSLIT.put('Œ', "OE");
            GENERAL_TRANSLIT.put('œ', "oe");
            GENERAL_TRANSLIT.put('Ř', "R");
            GENERAL_TRANSLIT.put('ř', "r");
            GENERAL_TRANSLIT.put('Ś', "S");
            GENERAL_TRANSLIT.put('ś', "s");
            GENERAL_TRANSLIT.put('Ş', "S");
            GENERAL_TRANSLIT.put('ş', "s");
            GENERAL_TRANSLIT.put('Š', "S");
            GENERAL_TRANSLIT.put('š', "s");
            GENERAL_TRANSLIT.put('Ť', "T");
            GENERAL_TRANSLIT.put('ť', "t");
            GENERAL_TRANSLIT.put('Ù', "U");
            GENERAL_TRANSLIT.put('Ú', "U");
            GENERAL_TRANSLIT.put('Û', "U");
            GENERAL_TRANSLIT.put('Ů', "U");
            GENERAL_TRANSLIT.put('ů', "u");
            GENERAL_TRANSLIT.put('Ý', "Y");
            GENERAL_TRANSLIT.put('ý', "y");
            GENERAL_TRANSLIT.put('Ÿ', "Y");
            GENERAL_TRANSLIT.put('Ź', "Z");
            GENERAL_TRANSLIT.put('ź', "z");
            GENERAL_TRANSLIT.put('Ż', "Z");
            GENERAL_TRANSLIT.put('ż', "z");
            GENERAL_TRANSLIT.put('Ž', "Z");
            GENERAL_TRANSLIT.put('ž', "z");
            GENERAL_TRANSLIT.put('ß', "ss");
            GENERAL_TRANSLIT.put('Ă', "A");
            GENERAL_TRANSLIT.put('ă', "a");
            GENERAL_TRANSLIT.put('Đ', "D");
            GENERAL_TRANSLIT.put('đ', "d");
            GENERAL_TRANSLIT.put('Ơ', "O");
            GENERAL_TRANSLIT.put('ơ', "o");
            GENERAL_TRANSLIT.put('Ư', "U");
            GENERAL_TRANSLIT.put('ư', "u");
            GENERAL_TRANSLIT.put('ê', "e");
            GENERAL_TRANSLIT.put('ô', "o");
            GENERAL_TRANSLIT.put('ả', "a");
            GENERAL_TRANSLIT.put('ạ', "a");
            GENERAL_TRANSLIT.put('ắ', "a");
            GENERAL_TRANSLIT.put('ằ', "a");
            GENERAL_TRANSLIT.put('ặ', "a");
            GENERAL_TRANSLIT.put('ấ', "a");
            GENERAL_TRANSLIT.put('ầ', "a");
            GENERAL_TRANSLIT.put('ậ', "a");
            GENERAL_TRANSLIT.put('ế', "e");
            GENERAL_TRANSLIT.put('ề', "e");
            GENERAL_TRANSLIT.put('ệ', "e");
            GENERAL_TRANSLIT.put('ố', "o");
            GENERAL_TRANSLIT.put('ồ', "o");
            GENERAL_TRANSLIT.put('ộ', "o");
            GENERAL_TRANSLIT.put('ớ', "o");
            GENERAL_TRANSLIT.put('ờ', "o");
            GENERAL_TRANSLIT.put('ợ', "o");
            GENERAL_TRANSLIT.put('ứ', "u");
            GENERAL_TRANSLIT.put('ừ', "u");
            GENERAL_TRANSLIT.put('ự', "u");
            GENERAL_TRANSLIT.put('ỷ', "y");
            GENERAL_TRANSLIT.put('ỵ', "y");
            GENERAL_TRANSLIT.put('“', "\"");
            GENERAL_TRANSLIT.put('”', "\"");
            GENERAL_TRANSLIT.put('‘', "'");
            GENERAL_TRANSLIT.put('’', "'");
            GENERAL_TRANSLIT.put('–', "-");
            GENERAL_TRANSLIT.put('—', "-");
            GENERAL_TRANSLIT.put('…', "...");
        }

        return transliterate(text, GENERAL_TRANSLIT);
    }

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

        return transliterate(text, RUSSIAN_TRANSLIT);
    }

    public static String bulgarianToTranslit(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        if (BULGARIAN_TRANSLIT.isEmpty()) {
            BULGARIAN_TRANSLIT.put('а', "a");
            BULGARIAN_TRANSLIT.put('А', "A");
            BULGARIAN_TRANSLIT.put('б', "b");
            BULGARIAN_TRANSLIT.put('Б', "B");
            BULGARIAN_TRANSLIT.put('в', "v");
            BULGARIAN_TRANSLIT.put('В', "V");
            BULGARIAN_TRANSLIT.put('г', "g");
            BULGARIAN_TRANSLIT.put('Г', "G");
            BULGARIAN_TRANSLIT.put('д', "d");
            BULGARIAN_TRANSLIT.put('Д', "D");
            BULGARIAN_TRANSLIT.put('е', "e");
            BULGARIAN_TRANSLIT.put('Е', "E");
            BULGARIAN_TRANSLIT.put('ж', "zh");
            BULGARIAN_TRANSLIT.put('Ж', "Zh");
            BULGARIAN_TRANSLIT.put('з', "z");
            BULGARIAN_TRANSLIT.put('З', "Z");
            BULGARIAN_TRANSLIT.put('и', "i");
            BULGARIAN_TRANSLIT.put('И', "I");
            BULGARIAN_TRANSLIT.put('й', "y");
            BULGARIAN_TRANSLIT.put('Й', "Y");
            BULGARIAN_TRANSLIT.put('к', "k");
            BULGARIAN_TRANSLIT.put('К', "K");
            BULGARIAN_TRANSLIT.put('л', "l");
            BULGARIAN_TRANSLIT.put('Л', "L");
            BULGARIAN_TRANSLIT.put('м', "m");
            BULGARIAN_TRANSLIT.put('М', "M");
            BULGARIAN_TRANSLIT.put('н', "n");
            BULGARIAN_TRANSLIT.put('Н', "N");
            BULGARIAN_TRANSLIT.put('о', "o");
            BULGARIAN_TRANSLIT.put('О', "O");
            BULGARIAN_TRANSLIT.put('п', "p");
            BULGARIAN_TRANSLIT.put('П', "P");
            BULGARIAN_TRANSLIT.put('р', "r");
            BULGARIAN_TRANSLIT.put('Р', "R");
            BULGARIAN_TRANSLIT.put('с', "s");
            BULGARIAN_TRANSLIT.put('С', "S");
            BULGARIAN_TRANSLIT.put('т', "t");
            BULGARIAN_TRANSLIT.put('Т', "T");
            BULGARIAN_TRANSLIT.put('у', "u");
            BULGARIAN_TRANSLIT.put('У', "U");
            BULGARIAN_TRANSLIT.put('ф', "f");
            BULGARIAN_TRANSLIT.put('Ф', "F");
            BULGARIAN_TRANSLIT.put('х', "h");
            BULGARIAN_TRANSLIT.put('Х', "H");
            BULGARIAN_TRANSLIT.put('ц', "ts");
            BULGARIAN_TRANSLIT.put('Ц', "Ts");
            BULGARIAN_TRANSLIT.put('ч', "ch");
            BULGARIAN_TRANSLIT.put('Ч', "Ch");
            BULGARIAN_TRANSLIT.put('ш', "sh");
            BULGARIAN_TRANSLIT.put('Ш', "Sh");
            BULGARIAN_TRANSLIT.put('щ', "sht");
            BULGARIAN_TRANSLIT.put('Щ', "Sht");
            BULGARIAN_TRANSLIT.put('ъ', "a");
            BULGARIAN_TRANSLIT.put('Ъ', "A");
            BULGARIAN_TRANSLIT.put('ь', "y");
            BULGARIAN_TRANSLIT.put('Ь', "Y");
            BULGARIAN_TRANSLIT.put('ю', "yu");
            BULGARIAN_TRANSLIT.put('Ю', "Yu");
            BULGARIAN_TRANSLIT.put('я', "ya");
            BULGARIAN_TRANSLIT.put('Я', "Ya");
        }

        return transliterate(text, BULGARIAN_TRANSLIT);
    }

    public static String ukrainianToTranslit(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        if (UKRAINIAN_TRANSLIT.isEmpty()) {
            UKRAINIAN_TRANSLIT.put('а', "a");
            UKRAINIAN_TRANSLIT.put('А', "A");
            UKRAINIAN_TRANSLIT.put('б', "b");
            UKRAINIAN_TRANSLIT.put('Б', "B");
            UKRAINIAN_TRANSLIT.put('в', "v");
            UKRAINIAN_TRANSLIT.put('В', "V");
            UKRAINIAN_TRANSLIT.put('г', "h");
            UKRAINIAN_TRANSLIT.put('Г', "H");
            UKRAINIAN_TRANSLIT.put('ґ', "g");
            UKRAINIAN_TRANSLIT.put('Ґ', "G");
            UKRAINIAN_TRANSLIT.put('д', "d");
            UKRAINIAN_TRANSLIT.put('Д', "D");
            UKRAINIAN_TRANSLIT.put('е', "e");
            UKRAINIAN_TRANSLIT.put('Е', "E");
            UKRAINIAN_TRANSLIT.put('є', "ye");
            UKRAINIAN_TRANSLIT.put('Є', "Ye");
            UKRAINIAN_TRANSLIT.put('ж', "zh");
            UKRAINIAN_TRANSLIT.put('Ж', "Zh");
            UKRAINIAN_TRANSLIT.put('з', "z");
            UKRAINIAN_TRANSLIT.put('З', "Z");
            UKRAINIAN_TRANSLIT.put('и', "y");
            UKRAINIAN_TRANSLIT.put('И', "Y");
            UKRAINIAN_TRANSLIT.put('і', "i");
            UKRAINIAN_TRANSLIT.put('І', "I");
            UKRAINIAN_TRANSLIT.put('ї', "yi");
            UKRAINIAN_TRANSLIT.put('Ї', "Yi");
            UKRAINIAN_TRANSLIT.put('й', "y");
            UKRAINIAN_TRANSLIT.put('Й', "Y");
            UKRAINIAN_TRANSLIT.put('к', "k");
            UKRAINIAN_TRANSLIT.put('К', "K");
            UKRAINIAN_TRANSLIT.put('л', "l");
            UKRAINIAN_TRANSLIT.put('Л', "L");
            UKRAINIAN_TRANSLIT.put('м', "m");
            UKRAINIAN_TRANSLIT.put('М', "M");
            UKRAINIAN_TRANSLIT.put('н', "n");
            UKRAINIAN_TRANSLIT.put('Н', "N");
            UKRAINIAN_TRANSLIT.put('о', "o");
            UKRAINIAN_TRANSLIT.put('О', "O");
            UKRAINIAN_TRANSLIT.put('п', "p");
            UKRAINIAN_TRANSLIT.put('П', "P");
            UKRAINIAN_TRANSLIT.put('р', "r");
            UKRAINIAN_TRANSLIT.put('Р', "R");
            UKRAINIAN_TRANSLIT.put('с', "s");
            UKRAINIAN_TRANSLIT.put('С', "S");
            UKRAINIAN_TRANSLIT.put('т', "t");
            UKRAINIAN_TRANSLIT.put('Т', "T");
            UKRAINIAN_TRANSLIT.put('у', "u");
            UKRAINIAN_TRANSLIT.put('У', "U");
            UKRAINIAN_TRANSLIT.put('ф', "f");
            UKRAINIAN_TRANSLIT.put('Ф', "F");
            UKRAINIAN_TRANSLIT.put('х', "kh");
            UKRAINIAN_TRANSLIT.put('Х', "Kh");
            UKRAINIAN_TRANSLIT.put('ц', "ts");
            UKRAINIAN_TRANSLIT.put('Ц', "Ts");
            UKRAINIAN_TRANSLIT.put('ч', "ch");
            UKRAINIAN_TRANSLIT.put('Ч', "Ch");
            UKRAINIAN_TRANSLIT.put('ш', "sh");
            UKRAINIAN_TRANSLIT.put('Ш', "Sh");
            UKRAINIAN_TRANSLIT.put('щ', "shch");
            UKRAINIAN_TRANSLIT.put('Щ', "Shch");
            UKRAINIAN_TRANSLIT.put('ь', "");
            UKRAINIAN_TRANSLIT.put('Ь', "");
            UKRAINIAN_TRANSLIT.put('ю', "yu");
            UKRAINIAN_TRANSLIT.put('Ю', "Yu");
            UKRAINIAN_TRANSLIT.put('я', "ya");
            UKRAINIAN_TRANSLIT.put('Я', "Ya");
        }

        return transliterate(text, UKRAINIAN_TRANSLIT);
    }

    public static String greekToTranslit(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        if (GREEK_TRANSLIT.isEmpty()) {
            GREEK_TRANSLIT.put('α', "a");
            GREEK_TRANSLIT.put('Α', "A");
            GREEK_TRANSLIT.put('β', "v");
            GREEK_TRANSLIT.put('Β', "V");
            GREEK_TRANSLIT.put('γ', "g");
            GREEK_TRANSLIT.put('Γ', "G");
            GREEK_TRANSLIT.put('δ', "d");
            GREEK_TRANSLIT.put('Δ', "D");
            GREEK_TRANSLIT.put('ε', "e");
            GREEK_TRANSLIT.put('Ε', "E");
            GREEK_TRANSLIT.put('ζ', "z");
            GREEK_TRANSLIT.put('Ζ', "Z");
            GREEK_TRANSLIT.put('η', "i");
            GREEK_TRANSLIT.put('Η', "I");
            GREEK_TRANSLIT.put('θ', "th");
            GREEK_TRANSLIT.put('Θ', "Th");
            GREEK_TRANSLIT.put('ι', "i");
            GREEK_TRANSLIT.put('Ι', "I");
            GREEK_TRANSLIT.put('κ', "k");
            GREEK_TRANSLIT.put('Κ', "K");
            GREEK_TRANSLIT.put('λ', "l");
            GREEK_TRANSLIT.put('Λ', "L");
            GREEK_TRANSLIT.put('μ', "m");
            GREEK_TRANSLIT.put('Μ', "M");
            GREEK_TRANSLIT.put('ν', "n");
            GREEK_TRANSLIT.put('Ν', "N");
            GREEK_TRANSLIT.put('ξ', "ks");
            GREEK_TRANSLIT.put('Ξ', "Ks");
            GREEK_TRANSLIT.put('ο', "o");
            GREEK_TRANSLIT.put('Ο', "O");
            GREEK_TRANSLIT.put('π', "p");
            GREEK_TRANSLIT.put('Π', "P");
            GREEK_TRANSLIT.put('ρ', "r");
            GREEK_TRANSLIT.put('Ρ', "R");
            GREEK_TRANSLIT.put('σ', "s");
            GREEK_TRANSLIT.put('Σ', "S");
            GREEK_TRANSLIT.put('ς', "s");
            GREEK_TRANSLIT.put('τ', "t");
            GREEK_TRANSLIT.put('Τ', "T");
            GREEK_TRANSLIT.put('υ', "y");
            GREEK_TRANSLIT.put('Υ', "Y");
            GREEK_TRANSLIT.put('φ', "f");
            GREEK_TRANSLIT.put('Φ', "F");
            GREEK_TRANSLIT.put('χ', "ch");
            GREEK_TRANSLIT.put('Χ', "Ch");
            GREEK_TRANSLIT.put('ψ', "ps");
            GREEK_TRANSLIT.put('Ψ', "Ps");
            GREEK_TRANSLIT.put('ω', "o");
            GREEK_TRANSLIT.put('Ω', "O");
            GREEK_TRANSLIT.put('ά', "a");
            GREEK_TRANSLIT.put('Ά', "A");
            GREEK_TRANSLIT.put('έ', "e");
            GREEK_TRANSLIT.put('Έ', "E");
            GREEK_TRANSLIT.put('ή', "i");
            GREEK_TRANSLIT.put('Ή', "I");
            GREEK_TRANSLIT.put('ί', "i");
            GREEK_TRANSLIT.put('Ί', "I");
            GREEK_TRANSLIT.put('ό', "o");
            GREEK_TRANSLIT.put('Ό', "O");
            GREEK_TRANSLIT.put('ύ', "y");
            GREEK_TRANSLIT.put('Ύ', "Y");
            GREEK_TRANSLIT.put('ώ', "o");
            GREEK_TRANSLIT.put('Ώ', "O");
            GREEK_TRANSLIT.put('ϊ', "i");
            GREEK_TRANSLIT.put('Ϊ', "I");
            GREEK_TRANSLIT.put('ϋ', "y");
            GREEK_TRANSLIT.put('Ϋ', "Y");
            GREEK_TRANSLIT.put('ΐ', "i");
            GREEK_TRANSLIT.put('ΰ', "y");
        }

        return transliterate(text, GREEK_TRANSLIT);
    }

    private static String transliterate(String input, HashMap<Character, String> translationMap) {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < input.length(); i++) {
            char toTranslate = input.charAt(i);

            String translated = translationMap.get(toTranslate);

            builder.append(translated != null ? translated : toTranslate);
        }

        return builder.toString();
    }
}
