package vegas.tensor.backend.events.variable;

import vegas.tensor.misc.event.imp.modifiers.cancellable.EventVariableCancellable;

/**
 * @author Hoosiers
 * @since 03-19-2026
 */

public final class ChatSentEvent extends EventVariableCancellable<ChatSentEvent> {

    public String ARGS;
    public boolean isEncrypted;

    @Override
    public ChatSentEvent withVariables(Object... variables) {
        this.ARGS = (String) variables[0];
        this.isEncrypted = false;

        return super.withVariables(variables);
    }
}
