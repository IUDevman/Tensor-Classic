package vegas.tensor.backend.mixins;

import net.minecraft.src.BlockTorch;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.misc.imp.Globals;

import java.util.Random;

/**
 * @author Hoosiers
 * @since 12-30-2026
 */

@Mixin(value = BlockTorch.class, priority = MixinPriority.VALUE)
public final class BlockTorchMixin implements Globals {

    @Inject(method = "randomDisplayTick", at = @At("HEAD"), cancellable = true)
    private void tensor_onRandomDisplayTick(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.isAntiJitterEnabled()) {
            int blockMetadata = world.getBlockMetadata(x, y, z);

            if (blockMetadata == 1) {
                world.spawnParticle("smoke", x + 0.23D, y + 0.92D, z + 0.50D, 0.00D, 0.00D, 0.00D);
                world.spawnParticle("flame", x + 0.23D, y + 0.92D, z + 0.50D, 0.00D, 0.00D, 0.00D);

            } else if (blockMetadata == 2) {
                world.spawnParticle("smoke", x + 0.77D, y + 0.92D, z + 0.50D, 0.00D, 0.00D, 0.00D);
                world.spawnParticle("flame", x + 0.77D, y + 0.92D, z + 0.50D, 0.00D, 0.00D, 0.00D);

            } else if (blockMetadata == 3) {
                world.spawnParticle("smoke", x + 0.50D, y + 0.92D, z + 0.23D, 0.00D, 0.00D, 0.00D);
                world.spawnParticle("flame", x + 0.50D, y + 0.92D, z + 0.23D, 0.00D, 0.00D, 0.00D);

            } else if (blockMetadata == 4) {
                world.spawnParticle("smoke", x + 0.50D, y + 0.92D, z + 0.77D, 0.00D, 0.00D, 0.00D);
                world.spawnParticle("flame", x + 0.50D, y + 0.92D, z + 0.77D, 0.00D, 0.00D, 0.00D);

            } else {
                world.spawnParticle("smoke", x + 0.50D, y + 0.70D, z + 0.50D, 0.00D, 0.00D, 0.00D);
                world.spawnParticle("flame", x + 0.50D, y + 0.70D, z + 0.50D, 0.00D, 0.00D, 0.00D);
            }

            ci.cancel();
        }
    }
}
