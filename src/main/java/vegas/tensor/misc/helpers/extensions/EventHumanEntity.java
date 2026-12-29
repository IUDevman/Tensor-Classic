package vegas.tensor.misc.helpers.extensions;

import net.minecraft.src.EntityMob;
import net.minecraft.src.World;

/**
 * @author Hoosiers
 * @since 12-28-2026
 */

public final class EventHumanEntity extends EntityMob {

    /**
     * On 2beta2t, during special events the server will spawn human mobs.
     * Unfortunately, they are EntityMobs with no extension (creeper, zombie, etc).
     * Therefore, we cannot search for them in KillAura/Tracers/EntityESP/Etc.
     * To fix this, I must cast any instances of EntityMob without extensions to this class.
     *
     * @see vegas.tensor.backend.mixins.NetClientHandlerMixin
     */
    public EventHumanEntity(World world) {
        super(world);
    }
}
