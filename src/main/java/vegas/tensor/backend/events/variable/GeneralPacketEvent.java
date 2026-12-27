package vegas.tensor.backend.events.variable;

import net.minecraft.src.Packet;
import vegas.tensor.misc.event.imp.modifiers.cancellable.EventVariableCancellable;

/**
 * @author Hoosiers
 * @since 05-24-2026
 */

public final class GeneralPacketEvent extends EventVariableCancellable<GeneralPacketEvent> {

    public Type type;
    public Packet packet;

    @Override
    public GeneralPacketEvent withVariables(Object... variables) {
        this.type = (Type) variables[0];
        this.packet = (Packet) variables[1];

        return super.withVariables(variables);
    }

    public enum Type {
        OUTBOUND,
        INBOUND
    }
}
