package vegas.tensor.feature.hacks;

import org.lwjgl.input.Keyboard;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;

/**
 * @author Hoosiers
 * @since 04-02-2026
 */

@Hack.Info(name = "AutoWalk", category = Category.Movement, description = "Moves the player forward without input.")
public final class AutoWalk extends Hack {

    @Override
    public boolean shouldDisableOnDeath() {
        return this.toggleOnDeath.getValue();
    }

    @Override
    public boolean shouldDisableOnCloseGame() {
        return true;
    }

    public final BooleanSetting toggleOnDeath = new BooleanSetting("Toggle On Death", true, "Disables the hack on death.");
    public final BooleanSetting pauseForAutoTunnel = new BooleanSetting("Pause for AutoTunnel", true, "Enable to stop this hack from walking when AutoTunnel is enabled.");

    private boolean triggered = true;

    @Override
    public void onDisable(boolean isNull) {
        this.triggered = false;

        if (!isNull) {
            if (this.getMinecraft().currentScreen != null) {
                this.updateAutoWalk(false);
                return;
            }

            if (!Keyboard.isKeyDown(this.getMinecraft().gameSettings.keyBindForward.keyCode)) {
                this.updateAutoWalk(false);
            }
        }
    }

    @Override
    public void onClientTick() {
        if (this.pauseForAutoTunnel.getValue()) {
            AutoTunnel autoTunnel = this.getHackManager().getHack(AutoTunnel.class);

            if (autoTunnel != null && autoTunnel.isEnabled() && autoTunnel.walk.getValue()) {

                if (this.triggered && !Keyboard.isKeyDown(this.getMinecraft().gameSettings.keyBindForward.keyCode)) {
                    this.updateAutoWalk(false);
                }

                return;
            }
        }

        HephFreecam hephFreecam = this.getHackManager().getHack(HephFreecam.class);

        if (hephFreecam.isEnabled() && !Keyboard.isKeyDown(this.getMinecraft().gameSettings.keyBindForward.keyCode)) {
            this.updateAutoWalk(false);
            this.triggered = false;
            return;
        }


        if (this.getMinecraft().currentScreen != null) {
            InventoryMove inventoryMove = this.getHackManager().getHack(InventoryMove.class);

            if (inventoryMove != null && inventoryMove.isEnabled() && !inventoryMove.shouldNotMove()) {
                return;
            }

            this.updateAutoWalk(true);
            this.triggered = true;
            return;
        }

        this.updateAutoWalk(!Keyboard.isKeyDown(this.getMinecraft().gameSettings.keyBindBack.keyCode));
    }
}
