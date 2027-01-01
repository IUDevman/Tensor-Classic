package vegas.tensor.backend.mixins;

import net.java.games.input.ControllerEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 12-31-2026
 */

@Mixin(value = ControllerEnvironment.class, priority = MixinPriority.VALUE, remap = false)
public final class ControllerEnvironmentMixin implements Globals {

    /*
    Ok so Beta 1.7.3 has an issue where if any of your peripherals are disconnected, this will fill the logs with exceptions.
    The log gets so big the game crashes.
    This is a problem if you are doing something like AFK tunneling, and you turn your headset off, or it runs out of battery.
    So we cancel this to prevent the crash.
     */
    @Inject(method = "log", at = @At("HEAD"), cancellable = true, remap = false)
    private static void tensor_onLog(String msg, CallbackInfo ci) {
        ci.cancel();
    }
}
