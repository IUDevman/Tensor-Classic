package vegas.tensor.backend.mixins;

import net.minecraft.src.Entity;
import net.minecraft.src.EntityItem;
import net.minecraft.src.RenderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.constant.RenderItemEvent;
import vegas.tensor.backend.events.variable.RenderEntityEvent;
import vegas.tensor.misc.imp.render.Render3D;

/**
 * @author Hoosiers
 * @since 03-29-2026
 */

@Mixin(value = RenderManager.class, priority = MixinPriority.VALUE)
public final class RenderManagerMixin implements Render3D {

    @Unique
    private boolean hasChams = false;

    @Inject(method = "renderEntity", at = @At("HEAD"), cancellable = true)
    public void tensor_onRenderEntityHead(Entity entity, float partialTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (entity == null) {
            return;
        }

        if (entity instanceof EntityItem && this.shouldCallEvent(RenderItemEvent.class)) {
            EventCache.getCachedEvent(RenderItemEvent.class).call(true, event -> {

                if (event.isCancelled()) {
                    ci.cancel();
                }
            });
        }

        if (this.isXrayEnabled()) {
            return;
        }

        this.hasChams = false;

        if (!this.shouldCallEvent(RenderEntityEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(RenderEntityEvent.class).withVariables(entity).call(true, event -> {

            if (event.isCancelled()) {
                this.hasChams = true;
                this.startChamsGL();
            }
        });
    }

    @Inject(method = "renderEntity", at = @At("TAIL"), cancellable = true)
    public void tensor_onRenderEntityTail(Entity entity, float partialTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.hasChams) {
            this.finishChamsGL();
            this.hasChams = false;
        }
    }
}
