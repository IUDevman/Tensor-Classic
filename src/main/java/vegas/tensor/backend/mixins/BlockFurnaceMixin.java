package vegas.tensor.backend.mixins;

import net.minecraft.src.BlockFurnace;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Final;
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

@Mixin(value = BlockFurnace.class, priority = MixinPriority.VALUE)
public final class BlockFurnaceMixin implements Globals {

    @Shadow
    @Final
    private boolean isActive;

    @Inject(method = "randomDisplayTick", at = @At("HEAD"), cancellable = true)
    private void tensor_onRandomDisplayTick(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.isAntiJitterEnabled()) {

            if (!this.isActive) {
                ci.cancel();
                return;
            }

            int blockMetadata = world.getBlockMetadata(x, y, z);

            if (blockMetadata == 4) {
                world.spawnParticle("smoke", x - 0.02D, y + ((random.nextDouble() * 6.00D) / 16.00D), y + 0.50D + (random.nextDouble() * 0.60D - 0.30D), 0.00D, 0.00D, 0.00D);
                world.spawnParticle("flame", x - 0.02D, y + ((random.nextDouble() * 6.00D) / 16.00D), y + 0.50D + (random.nextDouble() * 0.60D - 0.30D), 0.00D, 0.00D, 0.00D);

            } else if (blockMetadata == 5) {
                world.spawnParticle("smoke", x + 1.02D, y + ((random.nextDouble() * 6.00D) / 16.00D), y + 0.50D + (random.nextDouble() * 0.60D - 0.30D), 0.00D, 0.00D, 0.00D);
                world.spawnParticle("flame", x + 1.02D, y + ((random.nextDouble() * 6.00D) / 16.00D), y + 0.50D + (random.nextDouble() * 0.60D - 0.30D), 0.00D, 0.00D, 0.00D);

            } else if (blockMetadata == 2) {
                world.spawnParticle("smoke", x + 0.50D + (random.nextDouble() * 0.60D - 0.30D), y + ((random.nextDouble() * 6.00D) / 16.00D), y + 0.50D - 0.52D, 0.00D, 0.00D, 0.00D);
                world.spawnParticle("flame", x + 0.50D + (random.nextDouble() * 0.60D - 0.30D), y + ((random.nextDouble() * 6.00D) / 16.00D), y + 0.50D - 0.52D, 0.00D, 0.00D, 0.00D);

            } else if (blockMetadata == 3) {
                world.spawnParticle("smoke", x + 0.50D + (random.nextDouble() * 0.60D - 0.30D), y + ((random.nextDouble() * 6.00D) / 16.00D), y + 0.50D + 0.52D, 0.00D, 0.00D, 0.00D);
                world.spawnParticle("flame", x + 0.50D + (random.nextDouble() * 0.60D - 0.30D), y + ((random.nextDouble() * 6.00D) / 16.00D), y + 0.50D + 0.52D, 0.00D, 0.00D, 0.00D);

            }

            ci.cancel();
        }
    }
}
