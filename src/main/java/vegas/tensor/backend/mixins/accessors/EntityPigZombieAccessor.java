package vegas.tensor.backend.mixins.accessors;

import net.minecraft.src.EntityPigZombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import vegas.tensor.backend.MixinPriority;

/**
 * @author Hoosiers
 * @since 12-21-2026
 */

@Mixin(value = EntityPigZombie.class, priority = MixinPriority.VALUE)
public interface EntityPigZombieAccessor {

    @Accessor(value = "angerLevel")
    int tensor_getAngerLevel();
}
