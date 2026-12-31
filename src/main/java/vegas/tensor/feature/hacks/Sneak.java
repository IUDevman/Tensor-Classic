package vegas.tensor.feature.hacks;

import net.minecraft.src.Packet19EntityAction;
import org.lwjgl.input.Keyboard;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.DoubleSetting;

/**
 * @author Hoosiers
 * @since 04-01-2026
 */

@Hack.Info(name = "Sneak", category = Category.Movement, description = "Causes the player to sneak server-sided.")
public final class Sneak extends Hack {

    public final BooleanSetting limitSpeed = new BooleanSetting("Limit Speed", true, "Disable to allow for normal walking speed. Does not work on servers with NoCheat.");
    public final DoubleSetting speedLimiter = new DoubleSetting("Limit Multiplier", 0.5, 0.0, 1.0, 1, "None", "The amount of slowdown you should experience. Lower = slower. Too high of values may cause rubberbanding on NoCheat servers.");

    @Override
    public void onDisable(boolean isNull) {
        if (!isNull && !Keyboard.isKeyDown(this.getMinecraft().gameSettings.keyBindSneak.keyCode)) {
            this.sendPacket(new Packet19EntityAction(this.getPlayer(), 2));
        }
    }

    @Override
    public void onClientTick() {
        if (this.getPlayer().isDead) {
            return;
        }

        if (this.limitSpeed.getValue()) {

            //Vanilla multiplier is 0.3; Max multiplier on NoCheat servers is 0.5.
            this.getPlayer().motionX *= this.speedLimiter.getValue();
            this.getPlayer().motionZ *= this.speedLimiter.getValue();
        }

        this.sendPacket(new Packet19EntityAction(this.getPlayer(), 1));
    }
}
