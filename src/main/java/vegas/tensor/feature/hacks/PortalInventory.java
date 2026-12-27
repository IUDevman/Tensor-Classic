package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.constant.PortalCloseGUIEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.modifiers.cancellable.EventConstantCancellable;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 04-04-2026
 */

@Hack.Info(name = "PortalInventory", category = Category.Player, description = "Allows you to open your inventory in portals.")
public final class PortalInventory extends Hack {

    @SuppressWarnings("unused")
    private final EventAction<PortalCloseGUIEvent> portalCloseGUIEventAction = this.addHackEventAction(new EventAction<>(PortalCloseGUIEvent.class, EventConstantCancellable::cancel));
}
