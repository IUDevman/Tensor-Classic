package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.constant.ViewBobEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.modifiers.cancellable.EventConstantCancellable;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 03-28-2026
 */

@Hack.Info(name = "NoViewBob", category = Category.Render, description = "Prevents your hand/held item from bobbing up and down when moving.")
public final class NoViewBob extends Hack {

    @SuppressWarnings("unused")
    private final EventAction<ViewBobEvent> viewBobEventAction = this.addHackEventAction(new EventAction<>(ViewBobEvent.class, EventConstantCancellable::cancel));
}
