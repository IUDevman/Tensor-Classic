package vegas.tensor.backend.mixins.accessors;

import net.minecraft.src.NetworkManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import vegas.tensor.backend.MixinPriority;

import java.net.Socket;

/**
 * @author Hoosiers
 * @since 04-09-2026
 */

@Mixin(value = NetworkManager.class, priority = MixinPriority.VALUE)
public interface NetworkManagerAccessor {

    @Accessor(value = "networkSocket")
    Socket tensor_getNetworkSocket();
}
