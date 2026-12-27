package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.constant.KnockbackEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.modifiers.cancellable.EventConstantCancellable;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 04-02-2026
 */

@Hack.Info(name = "AntiKnockback", category = Category.Combat, description = "Prevents knockback from being attacked and explosions.")
public final class AntiKnockback extends Hack {

    @SuppressWarnings("unused")
    private final EventAction<KnockbackEvent> knockbackEventAction = this.addHackEventAction(new EventAction<>(KnockbackEvent.class, EventConstantCancellable::cancel));
}
