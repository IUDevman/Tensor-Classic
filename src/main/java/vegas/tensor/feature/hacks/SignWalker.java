package vegas.tensor.feature.hacks;

import org.lwjgl.input.Keyboard;
import vegas.tensor.backend.events.variable.SignCollisionEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

/**
 * @author Hoosiers
 * @since 06-09-2026
 */

@Hack.Info(name = "SignWalker", category = Category.Movement, description = "Allows for you to climb up and stand on signs.")
public final class SignWalker extends Hack {

    public final IntegerSetting offset = new IntegerSetting("Check Offset", -2, -3, -1, "Blocks", "Distance to modify sign bounding box. Allows you to walk through signs at your head or jump up pillars of them.");
    public final BooleanSetting sneak = new BooleanSetting("Sneak Down", false, "Enable to allow the player to fall through signs only when sneaking.");

    @SuppressWarnings("unused")
    private final EventAction<SignCollisionEvent> signCollisionEventAction = this.addHackEventAction(new EventAction<>(SignCollisionEvent.class, event -> {

        if (this.sneak.getValue() && this.getMinecraft().currentScreen == null && Keyboard.isKeyDown(this.getMinecraft().gameSettings.keyBindSneak.keyCode)) {
            return;
        }

        double playerY = this.getPlayer().posY;

        HephFreecam freecam = this.getHackManager().getHack(HephFreecam.class);

        if (freecam != null && freecam.isEnabled()) {
            playerY = freecam.oldY;
        }

        if (event.signY <= playerY + this.offset.getValue()) {
            event.cancel();
        }
    }));
}
