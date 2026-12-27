package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.constant.DropCurrentItemEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 12/19/2026
 */

@Hack.Info(name = "NoThrowNine", category = Category.Player, description = "Prevents you from throwing items out of your slot 9.")
public final class NoThrowNine extends Hack {

    @SuppressWarnings("unused")
    private final EventAction<DropCurrentItemEvent> dropCurrentItemEventAction = this.addHackEventAction(new EventAction<>(DropCurrentItemEvent.class, event -> {
        if (this.getPlayer().inventory.currentItem > 8) {
            event.cancel();
        }
    }));
}
