package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.constant.RenderItemEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.modifiers.cancellable.EventConstantCancellable;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 03-29-2026
 */

@Hack.Info(name = "NoItemRender", category = Category.Render, description = "Prevents items from rendering their models or in the ESP")
public final class NoItemRender extends Hack {

    @SuppressWarnings("unused")
    private final EventAction<RenderItemEvent> renderItemEventAction = this.addHackEventAction(new EventAction<>(RenderItemEvent.class, EventConstantCancellable::cancel));
}
