package vegas.tensor.backend.mixins;

import net.minecraft.src.AxisAlignedBB;
import net.minecraft.src.BlockFluid;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.constant.FluidInteractEvent;
import vegas.tensor.backend.events.variable.FluidCollisionEvent;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 04-05-2026
 */

@Mixin(value = BlockFluid.class, priority = MixinPriority.VALUE)
public final class BlockFluidMixin implements Globals {

    @Inject(method = "getCollisionBoundingBoxFromPool", at = @At("HEAD"), cancellable = true)
    public void tensor_onGetCollisionBoundingBoxFromPool(World world, int x, int y, int z, CallbackInfoReturnable<AxisAlignedBB> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(FluidCollisionEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(FluidCollisionEvent.class).withVariables(x, y, z).call(true, event -> {

            if (event.isCancelled()) {
                cir.setReturnValue(AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1));
            }
        });
    }

    @Inject(method = "canCollideCheck", at = @At("HEAD"), cancellable = true)
    public void tensor_onCanCollideCheck(int blockID, boolean flag, CallbackInfoReturnable<Boolean> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(FluidInteractEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(FluidInteractEvent.class).call(true, event -> {

            if (event.isCancelled()) {
                cir.setReturnValue(true);
            }
        });
    }
}
