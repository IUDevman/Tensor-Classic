package vegas.tensor.feature.hacks;

import net.minecraft.src.Material;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;

/**
 * @author Hoosiers
 * @since 12-26-2026
 */

@Hack.Info(name = "Strafe", category = Category.Movement, description = "Adjusts your player speed to where you are pointing.")
public final class Strafe extends Hack {

    public final BooleanSetting sneak = new BooleanSetting("Sneak", false, "Enable to strafe while sneaking.");
    public final BooleanSetting fluids = new BooleanSetting("Fluids", true, "Enable to strafe while in water/lava.");

    @Override
    public void onClientTick() {
        HephFreecam freecam = this.getHackManager().getHack(HephFreecam.class);

        if (freecam != null && freecam.isEnabled()) {
            return;
        }

        BlatantFly blatantFly = this.getHackManager().getHack(BlatantFly.class);

        if (blatantFly != null && blatantFly.isEnabled()) {
            return;
        }

        if (this.getPlayer().isDead) {
            return;
        }

        if (!this.isPlayerMoving2D()) {
            return;
        }

        if (!this.sneak.getValue() && this.getPlayer().isSneaking()) {
            return;
        }

        boolean inWater = this.getPlayer().isInWater();
        boolean inLava = this.getPlayer().isInsideOfMaterial(Material.lava);

        if (!this.fluids.getValue() && (inWater || inLava)) {
            return;
        }

        this.setPlayerFlyingHorizontalSpeed(Math.sqrt(this.squaredD(this.getPlayer().motionX) + this.squaredD(this.getPlayer().motionZ)));
    }
}
