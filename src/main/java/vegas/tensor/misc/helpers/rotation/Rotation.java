package vegas.tensor.misc.helpers.rotation;

/**
 * @author Hoosiers
 * @since 04-22-2026
 */

public final class Rotation {

    public final float pitch;
    public final float yaw;

    public boolean alwaysSendPacket;

    public Rotation(float pitch, float yaw) {
        this.pitch = pitch;
        this.yaw = yaw;

        this.alwaysSendPacket = false;
    }
}
