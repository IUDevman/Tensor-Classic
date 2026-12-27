package vegas.tensor.backend.events.variable;

import vegas.tensor.misc.event.imp.modifiers.cancellable.EventVariableCancellable;

/**
 * @author Hoosiers
 * @since 12-26-2026
 */

public final class ReachDistanceEvent extends EventVariableCancellable<ReachDistanceEvent> {

    public double newDistance = -1;

    @Override
    public ReachDistanceEvent withVariables(Object... variables) {
        this.newDistance = -1;

        return super.withVariables(variables);
    }
}
