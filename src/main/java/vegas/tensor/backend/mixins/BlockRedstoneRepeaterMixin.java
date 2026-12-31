package vegas.tensor.backend.mixins;

import net.minecraft.src.BlockRedstoneRepeater;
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

@Mixin(value = BlockRedstoneRepeater.class, priority = MixinPriority.VALUE)
public final class BlockRedstoneRepeaterMixin implements Globals {

    @Shadow
    @Final
    private boolean isRepeaterPowered;

    @Shadow
    @Final
    public static double[] field_22024_a;

    @Inject(method = "randomDisplayTick", at = @At("HEAD"), cancellable = true)
    private void tensor_onRandomDisplayTick(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.isAntiJitterEnabled()) {

            if (!this.isRepeaterPowered) {
                ci.cancel();
                return;
            }

            int blockMetadata = world.getBlockMetadata(x, y, z);

            double offsetX = 0.00D;
            double offsetZ = 0.00D;

            int randomInt = random.nextInt(2);

            if (randomInt == 0) {
                switch (blockMetadata & 3) {
                    case 0:
                        offsetZ = -0.3125D;
                        break;

                    case 1:
                        offsetX = 0.3125D;
                        break;

                    case 2:
                        offsetZ = 0.3125D;
                        break;

                    case 3:
                        offsetX = -0.3125D;
                        break;
                }

            } else {
                int var = (blockMetadata & 12) >> 2;

                switch (blockMetadata & 3) {
                    case 0:
                        offsetZ = field_22024_a[var];
                        break;

                    case 1:
                        offsetX = -field_22024_a[var];
                        break;

                    case 2:
                        offsetZ = -field_22024_a[var];
                        break;

                    case 3:
                        offsetX = field_22024_a[var];
                        break;
                }
            }

            world.spawnParticle("reddust",
                    x + 0.50D + ((random.nextDouble() - 0.500D) * 0.20D) + offsetX,
                    y + 0.40D + ((random.nextDouble() - 0.50D) * 0.20D),
                    z + 0.50D + ((random.nextDouble() - 0.50D) * 0.20D) + offsetZ,
                    0.00D, 0.00D, 0.00D);

            ci.cancel();
        }
    }
}
