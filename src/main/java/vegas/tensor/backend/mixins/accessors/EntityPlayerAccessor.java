package vegas.tensor.backend.mixins.accessors;

import net.minecraft.src.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import vegas.tensor.backend.MixinPriority;

/**
 * @author Hoosiers
 * @since 12-26-2026
 */

@Mixin(value = EntityPlayer.class, priority = MixinPriority.VALUE)
public interface EntityPlayerAccessor {

    @Invoker(value = "jump")
    void tensor_Jump();
}
