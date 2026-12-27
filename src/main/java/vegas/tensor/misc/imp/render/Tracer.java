package vegas.tensor.misc.imp.render;

/**
 * @author Hoosiers
 * @since 12-22-2026
 */

public final class Tracer {

    public final float sX;
    public final float sY;
    public final int color;
    public final int width;

    public Tracer(float sX, float sY, int color, int width) {
        this.sX = sX;
        this.sY = sY;
        this.color = color;
        this.width = width;
    }
}
