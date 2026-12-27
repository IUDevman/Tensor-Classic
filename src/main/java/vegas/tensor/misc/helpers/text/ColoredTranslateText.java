package vegas.tensor.misc.helpers.text;

/**
 * @author Hoosiers
 * @since 12-20-2026
 */

public final class ColoredTranslateText {

    public final String original;
    public final String name;
    public final String toTranslate;
    public final String color;

    public ColoredTranslateText(String original, String name, String toTranslate, String color) {
        this.original = original;
        this.name = name;
        this.toTranslate = toTranslate;
        this.color = color;
    }
}
