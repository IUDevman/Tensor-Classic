package vegas.tensor.backend.events.variable;

import net.minecraft.src.Entity;
import vegas.tensor.misc.event.imp.modifiers.EventVariable;

/**
 * @author Hoosiers
 * @since 04-23-2026
 */

public final class AttackEntityEvent extends EventVariable<AttackEntityEvent> {

    public Entity entityHit;

    @Override
    public AttackEntityEvent withVariables(Object... variables) {
        this.entityHit = (Entity) variables[0];

        return super.withVariables(variables);
    }
}
