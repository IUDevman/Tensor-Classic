package vegas.tensor.backend.mixins;

import net.minecraft.src.AxisAlignedBB;
import net.minecraft.src.Block;
import net.minecraft.src.BlockPortal;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.feature.hacks.AutoTunnel;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 05-08-2026
 */

@Mixin(value = BlockPortal.class, priority = MixinPriority.VALUE)
public final class BlockPortalMixin implements Globals {

    @Inject(method = "getRenderBlockPass", at = @At("HEAD"), cancellable = true)
    public void tensor_getRenderBlockPass(CallbackInfoReturnable<Integer> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.isXrayEnabled()) {
            return;
        }

        if (!this.getXray().opacity.getValue()) {
            return;
        }

        if (this.getXray().isOnXrayList(Block.portal.blockID)) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "getCollisionBoundingBoxFromPool", at = @At("HEAD"), cancellable = true)
    public void tensor_onGetCollisionBoundingBoxFromPool(World world, int x, int y, int z, CallbackInfoReturnable<AxisAlignedBB> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        AutoTunnel autoTunnel = this.getHackManager().getHack(AutoTunnel.class);

        if (autoTunnel != null && autoTunnel.isEnabled()) {
            boolean isBadPortal = autoTunnel.isBadPortal(x, y, z);

            if (isBadPortal) {
                cir.setReturnValue(AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1));
            }
        }
    }
}
