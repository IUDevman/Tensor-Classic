package vegas.tensor.backend.events.variable;

import net.minecraft.src.Chunk;
import vegas.tensor.misc.event.imp.modifiers.EventVariable;

/**
 * @author Hoosiers
 * @since 09-19-2026
 */

public final class LoadChunkEvent extends EventVariable<LoadChunkEvent> {

    public Chunk chunk;

    @Override
    public LoadChunkEvent withVariables(Object... variables) {
        this.chunk = (Chunk) variables[0];

        return super.withVariables(variables);
    }
}
