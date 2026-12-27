package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.constant.HurtCameraEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.modifiers.cancellable.EventConstantCancellable;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 03-20-2026
 */

@Hack.Info(name = "NoHurtCam", category = Category.Render, description = "Prevents the camera shake when taking damage.")
public final class NoHurtCam extends Hack {

    @SuppressWarnings("unused")
    private final EventAction<HurtCameraEvent> hurtCameraEventAction = this.addHackEventAction(new EventAction<>(HurtCameraEvent.class, EventConstantCancellable::cancel));
}
