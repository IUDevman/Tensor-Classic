package vegas.tensor.backend.mixins;

import net.minecraft.src.EffectRenderer;
import net.minecraft.src.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.constant.ParticleEvent;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 04-07-2026
 */

@Mixin(value = EffectRenderer.class, priority = MixinPriority.VALUE)
public final class EffectRendererMixin implements Globals {

    @Inject(method = "renderParticles", at = @At("HEAD"), cancellable = true)
    public void tensor_onRenderParticles(Entity entity, float partialTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(ParticleEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(ParticleEvent.class).call(true, event -> {

            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }
}
