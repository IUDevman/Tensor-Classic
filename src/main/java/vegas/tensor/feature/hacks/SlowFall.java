package vegas.tensor.feature.hacks;

import net.minecraft.src.Material;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.DoubleSetting;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

/**
 * @author Hoosiers
 * @since 12-30-2026
 */

@Hack.Info(name = "SlowFall", category = Category.Movement, description = "Slows the rate in which the player falls. Probably will get you kicked lol.")
public final class SlowFall extends Hack {

    public final DoubleSetting multiplier = new DoubleSetting("Multiplier", 0.5, 0.0, 1.0, 1, "None", "The amount of slowdown you should experience when falling. Lower = slower.");
    public final IntegerSetting groundTime = new IntegerSetting("Ground Time", 12, 1, 20, "Ticks", "This is the amount of ticks that the hack will wait after jumping before activating slow fall.");
    public final IntegerSetting maxAirTime = new IntegerSetting("Max Air Time", 60, 10, 500, "Ticks", "How long slow fall should be applied (20 ticks = 1 second).");

    private int ticksInFlight = 0;
    private boolean paused = false;

    private int ticksSinceGround = 0;

    @Override
    public void onDisable(boolean isNull) {
        this.resetTimers();
    }

    @Override
    public void onClientTick() {
        if (this.getPlayer().isDead || this.getPlayer().onGround) {
            this.resetTimers();
            return;
        }

        boolean inWater = this.getPlayer().isInWater();
        boolean inLava = this.getPlayer().isInsideOfMaterial(Material.lava);

        if (inWater || inLava) {
            this.resetTimers();
            return;
        }

        HephFreecam hephFreecam = this.getHackManager().getHack(HephFreecam.class);
        if (hephFreecam != null && hephFreecam.isEnabled()) {
            this.resetTimers();
            return;
        }

        BlatantFly blatantFly = this.getHackManager().getHack(BlatantFly.class);
        if (blatantFly != null && blatantFly.isEnabled()) {
            this.resetTimers();
            return;
        }

        if (this.paused) {
            this.ticksSinceGround = 0;
            return;
        }

        if (this.ticksSinceGround < this.groundTime.getValue()) {
            this.ticksInFlight++;
            this.ticksSinceGround++;
            return;
        }

        this.ticksSinceGround++;

        if (this.ticksInFlight > this.maxAirTime.getValue()) {
            this.paused = true;
            return;
        }

        this.ticksInFlight++;

        if (this.getPlayer().motionY < 0) {
            this.getPlayer().motionY *= this.multiplier.getValue();
        }
    }

    private void resetTimers() {
        this.ticksInFlight = 0;
        this.paused = false;

        this.ticksSinceGround = 0;
    }
}
