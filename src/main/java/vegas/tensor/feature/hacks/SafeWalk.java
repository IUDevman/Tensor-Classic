package vegas.tensor.feature.hacks;

import net.minecraft.src.Material;
import vegas.tensor.backend.events.constant.MovementClipEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;

/**
 * @author Hoosiers
 * @since 04-05-2026
 */

@Hack.Info(name = "SafeWalk", category = Category.Movement, description = "Keeps you from falling off ledges.")
public final class SafeWalk extends Hack {

    public final BooleanSetting fluids = new BooleanSetting("Fluids", false, "Enable to prevent the player from falling off ledges into water/lava.");

    @SuppressWarnings("unused")
    private final EventAction<MovementClipEvent> movementClipEventAction = this.addHackEventAction(new EventAction<>(MovementClipEvent.class, event -> {
        if (!this.fluids.getValue() && this.isPlayerInFluids()) {
            return;
        }

        event.cancel();
    }));

    private boolean isPlayerInFluids() {
        boolean isInWater = this.getPlayer().isInWater();
        boolean isInLava = this.getPlayer().isInsideOfMaterial(Material.lava);

        return isInWater || isInLava;
    }
}
