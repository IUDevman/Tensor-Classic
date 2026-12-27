package vegas.tensor.backend.events.variable;

import vegas.tensor.misc.event.imp.modifiers.cancellable.EventVariableCancellable;

/**
 * @author Hoosiers
 * @since 12-17-2026
 */

public final class PacketChatReceivedEvent extends EventVariableCancellable<PacketChatReceivedEvent> {

    public String message;

    @Override
    public PacketChatReceivedEvent withVariables(Object... variables) {
        this.message = (String) variables[0];

        return super.withVariables(variables);
    }
}
