package vegas.tensor.backend.events.variable;

import net.minecraft.src.Packet10Flying;
import vegas.tensor.misc.event.imp.modifiers.cancellable.EventVariableCancellable;

/**
 * @author Hoosiers
 * @since 03-26-2026
 */

public final class Packet10FlyingEvent extends EventVariableCancellable<Packet10FlyingEvent> {

    public Packet10Flying packet;

    @Override
    public Packet10FlyingEvent withVariables(Object... variables) {
        this.packet = (Packet10Flying) variables[0];

        return super.withVariables(variables);
    }
}
