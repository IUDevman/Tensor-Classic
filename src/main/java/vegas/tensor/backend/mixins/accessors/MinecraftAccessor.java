package vegas.tensor.backend.mixins.accessors;

import net.minecraft.client.Minecraft;
import net.minecraft.src.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import vegas.tensor.backend.MixinPriority;

/**
 * @author Hoosiers
 * @since 03-28-2026
 */

@Mixin(value = Minecraft.class, priority = MixinPriority.VALUE)
public interface MinecraftAccessor {

    @Accessor(value = "timer")
    Timer tensor_getTimer();
}
