package vegas.tensor.feature.hacks;

import net.minecraft.src.Material;
import vegas.tensor.backend.mixins.accessors.EntityPlayerAccessor;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

/**
 * @author Hoosiers
 * @since 12-26-2026
 */

@Hack.Info(name = "AutoJump", category = Category.Movement, description = "Automatically jumps for you while moving.")
public final class AutoJump extends Hack {

    public final IntegerSetting delay = new IntegerSetting("Tick Delay", 12, 5, 100, "Ticks", "The amount of time between jumps.");
    public final BooleanSetting sneak = new BooleanSetting("Sneak", false, "Enable to jump while sneaking.");
    public final BooleanSetting fluids = new BooleanSetting("Fluids", false, "Enable to jump while in water/lava.");

    private int delayTicks = 0;

    @Override
    public void onEnable(boolean isNull) {
        this.delayTicks = this.delay.getValue();
    }

    @Override
    public void onClientTick() {
        if (this.delayTicks < this.delay.getValue()) {
            this.delayTicks++;
            return;
        }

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

        if (!this.getPlayer().onGround) {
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

        ((EntityPlayerAccessor) this.getPlayer()).tensor_Jump();
        this.delayTicks = 0;
    }
}
