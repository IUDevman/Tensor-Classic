package vegas.tensor.backend.mixins;

import net.minecraft.src.Entity;
import net.minecraft.src.EntityFallingSand;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.PlayerControllerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.variable.AttackEntityEvent;
import vegas.tensor.backend.events.variable.ReachDistanceEvent;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 04-23-2026
 */

@Mixin(value = PlayerControllerMP.class, priority = MixinPriority.VALUE)
public final class PlayerControllerMPMixin implements Globals {

    @Inject(method = "attackEntity", at = @At("HEAD"))
    public void tensor_onAttackEntity(EntityPlayer player, Entity target, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.getPlayer() != player) {
            return;
        }

        if (target == null || target instanceof EntityFallingSand) {
            return;
        }

        if (!this.shouldCallEvent(AttackEntityEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(AttackEntityEvent.class).withVariables(target).call(true);
    }

    @Inject(method = "getBlockReachDistance", at = @At("HEAD"), cancellable = true)
    public void tensor_onGetBlockReachDistance(CallbackInfoReturnable<Float> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(ReachDistanceEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(ReachDistanceEvent.class).withVariables().call(true, event -> {

            if (event.isCancelled()) {
                cir.setReturnValue((float) event.newDistance);
            }
        });
    }
}
