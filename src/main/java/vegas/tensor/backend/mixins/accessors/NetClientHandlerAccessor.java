package vegas.tensor.backend.mixins.accessors;

import net.minecraft.src.NetClientHandler;
import net.minecraft.src.NetworkManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import vegas.tensor.backend.MixinPriority;

/**
 * @author Hoosiers
 * @since 04-09-2026
 */

@Mixin(value = NetClientHandler.class, priority = MixinPriority.VALUE)
public interface NetClientHandlerAccessor {

    @Accessor(value = "netManager")
    NetworkManager tensor_getNetManager();
}
