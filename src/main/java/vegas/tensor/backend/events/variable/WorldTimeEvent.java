package vegas.tensor.backend.events.variable;

import vegas.tensor.misc.event.imp.modifiers.cancellable.EventVariableCancellable;

/**
 * @author Hoosiers
 * @since 12-12-2026
 */

public final class WorldTimeEvent extends EventVariableCancellable<WorldTimeEvent> {

    public long newTime = -1L;

    @Override
    public WorldTimeEvent withVariables(Object... variables) {
        this.newTime = (long) variables[0];

        return super.withVariables(variables);
    }

    public boolean hasNewTime() {
        return this.newTime != -1L;
    }
}
