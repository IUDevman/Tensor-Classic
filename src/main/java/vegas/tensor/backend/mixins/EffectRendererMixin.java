package vegas.tensor.backend.mixins;

import net.minecraft.src.EffectRenderer;
import net.minecraft.src.Entity;
import net.minecraft.src.EnumMovingObjectType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.constant.BlockBreakParticleEvent;
import vegas.tensor.backend.events.constant.GeneralParticleEvent;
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

        if (!this.shouldCallEvent(GeneralParticleEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(GeneralParticleEvent.class).call(true, event -> {

            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }

    @Inject(method = "addBlockHitEffects", at = @At("HEAD"), cancellable = true)
    public void tensor_onAddBlockHitEffects(int x, int y, int z, int direction, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(BlockBreakParticleEvent.class)) {
            return;
        }

        if (this.getMinecraft().objectMouseOver == null) {
            return;
        }

        if (this.getMinecraft().objectMouseOver.typeOfHit != EnumMovingObjectType.TILE) {
            return;
        }

        int mouseX = this.getMinecraft().objectMouseOver.blockX;
        int mouseY = this.getMinecraft().objectMouseOver.blockY;
        int mouseZ = this.getMinecraft().objectMouseOver.blockZ;

        if (mouseX == x && mouseY == y && mouseZ == z) {

            EventCache.getCachedEvent(BlockBreakParticleEvent.class).call(true, event -> {

                if (event.isCancelled()) {
                    ci.cancel();
                }
            });
        }
    }

    @Inject(method = "addBlockDestroyEffects", at = @At("HEAD"), cancellable = true)
    public void tensor_onAddBlockDestroyEffects(int x, int y, int z, int blockID, int direction, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(BlockBreakParticleEvent.class)) {
            return;
        }

        if (this.getMinecraft().objectMouseOver == null) {
            return;
        }

        if (this.getMinecraft().objectMouseOver.typeOfHit != EnumMovingObjectType.TILE) {
            return;
        }

        int mouseX = this.getMinecraft().objectMouseOver.blockX;
        int mouseY = this.getMinecraft().objectMouseOver.blockY;
        int mouseZ = this.getMinecraft().objectMouseOver.blockZ;

        if (mouseX == x && mouseY == y && mouseZ == z) {

            EventCache.getCachedEvent(BlockBreakParticleEvent.class).call(true, event -> {

                if (event.isCancelled()) {
                    ci.cancel();
                }
            });
        }
    }
}
