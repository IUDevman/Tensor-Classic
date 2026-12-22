package dev.tensor.feature.hacks;

import dev.tensor.backend.events.constant.DropCurrentItemEvent;
import dev.tensor.misc.event.EventAction;
import dev.tensor.misc.imp.hack.Category;
import dev.tensor.misc.imp.hack.Hack;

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
