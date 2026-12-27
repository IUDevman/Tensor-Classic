package vegas.tensor.backend.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.src.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.TensorRedirect;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.constant.MovementClipEvent;
import vegas.tensor.backend.events.variable.EntityLightValueEvent;
import vegas.tensor.backend.events.variable.VelocityEvent;
import vegas.tensor.feature.hacks.Fullbright;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 04-02-2026
 */

@Mixin(value = Entity.class, priority = MixinPriority.VALUE)
public final class EntityMixin implements Globals {

    @Shadow
    public int entityId;

    @Shadow
    public float entityBrightness;

    @Inject(method = "applyEntityCollision", at = @At("HEAD"), cancellable = true)
    public void tensor_onApplyEntityCollision(Entity entity, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(VelocityEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(VelocityEvent.class).withVariables(VelocityEvent.Type.ENTITY).call(true, event -> {

            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }

    @TensorRedirect
    @WrapOperation(method = "moveEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Entity;isSneaking()Z"))
    public boolean tensor_onMoveEntityInvokeIsSneaking(Entity entity, Operation<Boolean> original) {
        if (this.failsNullCheck()) {
            return entity.isSneaking();
        }

        if (!this.shouldCallEvent(MovementClipEvent.class)) {
            return entity.isSneaking();
        }

        MovementClipEvent event = EventCache.getCachedEvent(MovementClipEvent.class).call(true);

        if (event.isCancelled()) {
            return true;
        }

        return entity.isSneaking();
    }

    @Inject(method = "getEntityBrightness", at = @At("HEAD"), cancellable = true)
    public void tensor_onGetEntityBrightness(float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.entityBrightness == 1F) {
            return;
        }

        if (this.isXrayEnabled()) {
            return;
        }

        if (!this.shouldCallEvent(EntityLightValueEvent.class)) {
            return;
        }

        Fullbright fullbright = this.getHackManager().getHack(Fullbright.class);

        if (fullbright != null && fullbright.isEnabled() && !fullbright.ugandaMode.getValue()) {
            return;
        }

        if (this.entityId == this.getPlayer().entityId) {
            return;
        }

        EventCache.getCachedEvent(EntityLightValueEvent.class).withVariables(this.entityId).call(true, event -> {
            if (event.isCancelled()) {
                cir.setReturnValue(1F);
            }
        });
    }
}
