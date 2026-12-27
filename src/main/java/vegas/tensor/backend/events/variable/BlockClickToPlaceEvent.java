package vegas.tensor.backend.events.variable;

import vegas.tensor.misc.event.imp.modifiers.cancellable.EventVariableCancellable;

/**
 * @author Hoosiers
 * @since 04-16-2026
 */

public final class BlockClickToPlaceEvent extends EventVariableCancellable<BlockClickToPlaceEvent> {

    public int count;

    @Override
    public BlockClickToPlaceEvent withVariables(Object... variables) {
        this.count = (int) variables[0];

        return super.withVariables(variables);
    }
}
