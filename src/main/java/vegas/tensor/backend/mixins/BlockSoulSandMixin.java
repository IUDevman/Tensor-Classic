package vegas.tensor.backend.mixins;

import net.minecraft.src.BlockSoulSand;
import net.minecraft.src.Entity;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.variable.VelocityEvent;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 04-02-2026
 */

@Mixin(value = BlockSoulSand.class, priority = MixinPriority.VALUE)
public final class BlockSoulSandMixin implements Globals {

    @Inject(method = "onEntityCollidedWithBlock", at = @At("HEAD"), cancellable = true)
    public void tensor_onOnEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(VelocityEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(VelocityEvent.class).withVariables(VelocityEvent.Type.SOUL_SAND).call(true, event -> {

            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }
}
