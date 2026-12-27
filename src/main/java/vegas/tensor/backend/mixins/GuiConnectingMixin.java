package vegas.tensor.backend.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.src.GuiConnecting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 04-11-2026
 */

@Mixin(value = GuiConnecting.class, priority = MixinPriority.VALUE)
public final class GuiConnectingMixin implements Globals {

    @Inject(method = "<init>", at = @At("TAIL"))
    public void tensor_onInit(Minecraft minecraft, String lastServerName, int lastServerPort, CallbackInfo ci) {
        if (this.getAutoReconnect() != null) {
            this.getAutoReconnect().setServerLastName(lastServerName);
            this.getAutoReconnect().setServerLastPort(lastServerPort);
        }
    }
}
