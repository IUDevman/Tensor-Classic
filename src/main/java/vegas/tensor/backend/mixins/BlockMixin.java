package vegas.tensor.backend.mixins;

import net.minecraft.src.Block;
import net.minecraft.src.IBlockAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 05-08-2026
 */

@Mixin(value = Block.class, priority = MixinPriority.VALUE)
public final class BlockMixin implements Globals {

    @Shadow
    @Final
    public int blockID;

    @Inject(method = "getBlockBrightness", at = @At("HEAD"), cancellable = true)
    public void tensor_onGetBlockBrightness(IBlockAccess iBlockAccess, int x, int y, int z, CallbackInfoReturnable<Float> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.isXrayEnabled()) {
            return;
        }

        if (!this.getXray().opacity.getValue()) {
            return;
        }

        cir.setReturnValue(1F);
    }

    @Inject(method = "getRenderBlockPass", at = @At("HEAD"), cancellable = true)
    public void tensor_onGetRenderBlockPass(CallbackInfoReturnable<Integer> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.isXrayEnabled()) {
            return;
        }

        if (!this.getXray().opacity.getValue()) {
            return;
        }

        if (this.getXray().isOpacityBlacklisted(this.blockID, false) || this.getXray().isBrokenOpacity(this.blockID)) {
            return;
        }

        if (!this.getXray().isOnXrayList(this.blockID)) {
            cir.setReturnValue(1);
        }
    }
}
