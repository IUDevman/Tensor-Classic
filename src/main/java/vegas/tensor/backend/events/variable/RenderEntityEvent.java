package vegas.tensor.backend.events.variable;

import net.minecraft.src.Entity;
import vegas.tensor.misc.event.imp.modifiers.cancellable.EventVariableCancellable;

/**
 * @author Hoosiers
 * @since 05-14-2026
 */

public final class RenderEntityEvent extends EventVariableCancellable<RenderEntityEvent> {

    public Entity entity;

    @Override
    public RenderEntityEvent withVariables(Object... variables) {
        this.entity = (Entity) variables[0];

        return super.withVariables(variables);
    }
}
