package vegas.tensor.backend.mixins;

import net.minecraft.src.EntityClientPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.constant.DropCurrentItemEvent;
import vegas.tensor.backend.events.variable.UpdateClientPlayerActionEvent;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 04-11-2026
 */

@Mixin(value = EntityClientPlayerMP.class, priority = MixinPriority.VALUE)
public abstract class EntityClientPlayerMPMixin implements Globals {

    @Shadow
    protected abstract void sendInventoryChanged();

    @Shadow
    private int field_9380_bx;

    @Inject(method = "func_4056_N", at = @At("HEAD"), cancellable = true)
    public void tensor_onUpdateClientPlayerActions(CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(UpdateClientPlayerActionEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(UpdateClientPlayerActionEvent.class).withVariables(false).call(true, event -> {

            if (event.isCancelled()) {
                if (event.shouldUpdateInventory && this.field_9380_bx++ == 20) {
                    this.sendInventoryChanged();
                    this.field_9380_bx = 0;
                }
                ci.cancel();
            }
        });
    }

    @Inject(method = "dropCurrentItem", at = @At("HEAD"), cancellable = true)
    public void tensor_onDropCurrentItem(CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(DropCurrentItemEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(DropCurrentItemEvent.class).call(true, event -> {

            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }
}
