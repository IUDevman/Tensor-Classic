package vegas.tensor.backend.mixins;

import net.minecraft.src.BlockRedstoneTorch;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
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

@Mixin(value = BlockRedstoneTorch.class, priority = MixinPriority.VALUE)
public final class BlockRedstoneTorchMixin implements Globals {

    @Shadow
    private boolean torchActive;

    @Inject(method = "randomDisplayTick", at = @At("HEAD"), cancellable = true)
    private void tensor_onRandomDisplayTick(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.isAntiJitterEnabled()) {

            if (!this.torchActive) {
                ci.cancel();
                return;
            }

            int blockMetadata = world.getBlockMetadata(x, y, z);

            if (blockMetadata == 1) {
                world.spawnParticle("reddust", x + 0.23D + ((random.nextDouble() - 0.50D) * 0.20D), y + 0.92D + ((random.nextDouble() - 0.50D) * 0.20D), z + 0.50D + ((random.nextDouble() - 0.50D) * 0.20D), 0.00D, 0.00D, 0.00D);

            } else if (blockMetadata == 2) {
                world.spawnParticle("reddust", x + 0.57D + ((random.nextDouble() - 0.50D) * 0.20D), y + 0.92D + ((random.nextDouble() - 0.50D) * 0.20D), z + 0.50D + ((random.nextDouble() - 0.50D) * 0.20D), 0.00D, 0.00D, 0.00D);

            } else if (blockMetadata == 3) {
                world.spawnParticle("reddust", x + 0.50D + ((random.nextDouble() - 0.50D) * 0.20D), y + 0.92D + ((random.nextDouble() - 0.50D) * 0.20D), z + 0.23D + ((random.nextDouble() - 0.50D) * 0.20D), 0.00D, 0.00D, 0.00D);

            } else if (blockMetadata == 4) {
                world.spawnParticle("reddust", x + 0.50D + ((random.nextDouble() - 0.50D) * 0.20D), y + 0.92D + ((random.nextDouble() - 0.50D) * 0.20D), z + 0.770D + ((random.nextDouble() - 0.50D) * 0.20D), 0.00D, 0.00D, 0.00D);

            } else {
                world.spawnParticle("reddust", x + 0.50D + ((random.nextDouble() - 0.50D) * 0.20D), y + 0.70D + ((random.nextDouble() - 0.50D) * 0.20D), z + 0.50D + ((random.nextDouble() - 0.50D) * 0.20D), 0.00D, 0.00D, 0.00D);
            }

            ci.cancel();
        }
    }
}
