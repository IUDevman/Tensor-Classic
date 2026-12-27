package vegas.tensor.backend.mixins;

import net.minecraft.src.EntityPlayer;
import net.minecraft.src.RenderPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.constant.NameTagEvent;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 04-06-2026
 */

@Mixin(value = RenderPlayer.class, priority = MixinPriority.VALUE)
public final class RenderPlayerMixin implements Globals {

    @Inject(method = "passSpecialRender(Lnet/minecraft/src/EntityPlayer;DDD)V", at = @At("HEAD"), cancellable = true)
    public void tensor_onPassSpecialRender(EntityPlayer entityPlayer, double x, double y, double z, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(NameTagEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(NameTagEvent.class).call(true, event -> {

            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }
}
