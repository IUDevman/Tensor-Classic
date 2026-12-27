package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.constant.CloseInventoryEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.modifiers.cancellable.EventConstantCancellable;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 04-01-2026
 */

@Hack.Info(name = "XCarry", category = Category.Player, description = "Carry items in your crafting inventory.")
public final class XCarry extends Hack {

    @SuppressWarnings("unused")
    private final EventAction<CloseInventoryEvent> closeInventoryEventAction = this.addHackEventAction(new EventAction<>(CloseInventoryEvent.class, EventConstantCancellable::cancel));
}
