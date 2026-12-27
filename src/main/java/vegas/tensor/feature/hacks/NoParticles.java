package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.constant.ParticleEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.modifiers.cancellable.EventConstantCancellable;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 04-07-2026
 */

@Hack.Info(name = "NoParticles", category = Category.Render, description = "Prevents the rendering of particles.")
public final class NoParticles extends Hack {

    @SuppressWarnings("unused")
    private final EventAction<ParticleEvent> particleEventAction = this.addHackEventAction(new EventAction<>(ParticleEvent.class, EventConstantCancellable::cancel));
}
