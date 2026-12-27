package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.variable.Packet10FlyingEvent;
import vegas.tensor.backend.mixins.accessors.EntityAccessor;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 03-26-2026
 */

@Hack.Info(name = "NoFall", category = Category.Player, description = "Prevents the player from taking fall damage.")
public final class NoFall extends Hack {

    @Override
    public void onClientTick() {
        if (((EntityAccessor) this.getPlayer()).tensor_getFallDistance() > 2.5F) {
            ((EntityAccessor) this.getPlayer()).tensor_setFallDistance(0F);
        }
    }

    @SuppressWarnings("unused")
    private final EventAction<Packet10FlyingEvent> packet10FlyingEventAction = this.addHackEventAction(new EventAction<>(Packet10FlyingEvent.class, event -> event.packet.onGround = true));
}
