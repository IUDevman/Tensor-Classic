package vegas.tensor.backend.events.variable;

import net.minecraft.src.TileEntitySign;
import vegas.tensor.misc.event.imp.modifiers.cancellable.EventVariableCancellable;

/**
 * @author Hoosiers
 * @since 04-17-2026
 */

public final class SignEvent extends EventVariableCancellable<SignEvent> {

    public TileEntitySign tileEntitySign;

    @Override
    public SignEvent withVariables(Object... variables) {
        this.tileEntitySign = (TileEntitySign) variables[0];

        return super.withVariables(variables);
    }
}
