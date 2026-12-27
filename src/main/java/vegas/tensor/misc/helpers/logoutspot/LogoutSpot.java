package vegas.tensor.misc.helpers.logoutspot;

import vegas.tensor.feature.hacks.HephFreecam;
import vegas.tensor.misc.helpers.block.BoxPos;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 04-26-2026
 */

public final class LogoutSpot implements Globals {

    public final String username;
    public final BoxPos coords;
    private final long timeLogged;

    private final LogoutSpotRenderer render;

    private long diffTime = 0;

    public LogoutSpot(String username, BoxPos coords, long timeLogged) {
        this.username = username;
        this.coords = coords;
        this.timeLogged = timeLogged;

        this.render = new LogoutSpotRenderer(this);
    }

    public LogoutSpotRenderer getRender() {
        return this.render;
    }

    public int getDistance() {
        double posX = this.getPlayer().posX;
        double posY = this.getPlayer().posY;
        double posZ = this.getPlayer().posZ;

        HephFreecam freecam = this.getHackManager().getHack(HephFreecam.class);

        if (freecam != null && freecam.isEnabled()) {
            posX = freecam.oldX;
            posY = freecam.oldY;
            posZ = freecam.oldZ;
        }

        return (int) this.getDistance(coords.x - posX, coords.y - posY, coords.z - posZ);
    }

    public long getDiffTimeMS() {

        if (this.diffTime >= 100000) {
            return this.diffTime;
        }

        this.diffTime = System.currentTimeMillis() - this.timeLogged;

        return this.diffTime;
    }
}
