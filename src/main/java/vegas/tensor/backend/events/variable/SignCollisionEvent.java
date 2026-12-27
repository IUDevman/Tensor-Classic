package vegas.tensor.backend.events.variable;

import vegas.tensor.misc.event.imp.modifiers.cancellable.EventVariableCancellable;

/**
 * @author Hoosiers
 * @since 06-10-2026
 */

public final class SignCollisionEvent extends EventVariableCancellable<SignCollisionEvent> {

    public int signY;

    @Override
    public SignCollisionEvent withVariables(Object... variables) {
        this.signY = (int) variables[0];

        return super.withVariables(variables);
    }
}
