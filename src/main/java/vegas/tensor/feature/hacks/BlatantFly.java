package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.variable.VelocityEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

/**
 * @author Hoosiers
 * @since 05-08-2026
 */

/**
 * Pretty much just HephFreecam but without the camera part.
 * Ported over for the > rare < servers that do not use NoCheat
 *
 * @credit q7e
 * @source https://github.com/qe7/Hephaestus
 */

@Hack.Info(name = "BlatantFly", category = Category.Movement, description = "Allows the player to fly. Not for servers with anticheat.")
public final class BlatantFly extends Hack {

    public final IntegerSetting horizontalSpeed = new IntegerSetting("Horizontal Speed", 10, 1, 40, "Blocks Per Second", "Horizontal (forward) flight speed.");
    public final IntegerSetting verticalSpeed = new IntegerSetting("Vertical Speed", 8, 1, 40, "Blocks Per Second", "Vertical (up/down) flight speed.");

    @Override
    public void onClientTick() {
        this.getPlayer().onGround = true;

        this.getPlayer().motionY = 0.0;

        if (this.getMinecraft().currentScreen != null) {
            InventoryMove invMove = this.getHackManager().getHack(InventoryMove.class);
            if (invMove == null || !invMove.isEnabled() || invMove.shouldNotMove()) {
                this.setPlayerFlyingHorizontalSpeed(0.0);
                return;
            }
        }

        float hSpeed = horizontalSpeed.getValue() / 20.0F;
        float vSpeed = verticalSpeed.getValue() / 20.0F;

        if (this.getPlayer().movementInput.jump) {
            this.getPlayer().motionY += vSpeed;

        } else if (this.getPlayer().movementInput.sneak) {
            this.getPlayer().motionY -= vSpeed;
        }

        if (this.isPlayerMoving2D()) {
            this.setPlayerFlyingHorizontalSpeed(hSpeed);

        } else {
            this.setPlayerFlyingHorizontalSpeed(0.0);
        }
    }

    @SuppressWarnings("unused")
    private final EventAction<VelocityEvent> velocityEventAction = this.addHackEventAction(new EventAction<>(VelocityEvent.class, event -> {
        if (event.type.equals(VelocityEvent.Type.BLOCK) || event.type.equals(VelocityEvent.Type.FLUID)) {
            event.cancel();
        }
    }));
}
