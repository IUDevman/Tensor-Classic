package vegas.tensor.backend.mixins;

import net.minecraft.src.Block;
import net.minecraft.src.BlockFire;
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

@Mixin(value = BlockFire.class, priority = MixinPriority.VALUE)
public final class BlockFireMixin implements Globals {

    @Inject(method = "randomDisplayTick", at = @At("HEAD"), cancellable = true)
    private void tensor_onRandomDisplayTick(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.isAntiJitterEnabled()) {
            int randomInt = random.nextInt(24);

            if (randomInt == 0) {
                world.playSoundEffect(x + 0.50D, y + 0.50D, z + 0.50D, "fire.fire", 1.00F + random.nextFloat(), (random.nextFloat() * 0.70F) + 0.30F);
            }

            if (!world.isBlockNormalCube(x, y - 1, z) && !Block.fire.canBlockCatchFire(world, x, y - 1, z)) {

                if (Block.fire.canBlockCatchFire(world, x - 1, y, z)) {
                    world.spawnParticle("largesmoke", x + (random.nextDouble() * 0.10D), y + random.nextDouble(), z + random.nextDouble(), 0.00F, 0.00F, 0.00F);
                    world.spawnParticle("largesmoke", x + (random.nextDouble() * 0.10D), y + random.nextDouble(), z + random.nextDouble(), 0.00F, 0.00F, 0.00F);
                }

                if (Block.fire.canBlockCatchFire(world, x + 1, y, z)) {
                    world.spawnParticle("largesmoke", (x + 1) - (random.nextDouble() * 0.10D), y + random.nextDouble(), z + random.nextDouble(), 0.00F, 0.00F, 0.00F);
                    world.spawnParticle("largesmoke", (x + 1) - (random.nextDouble() * 0.10D), y + random.nextDouble(), z + random.nextDouble(), 0.00F, 0.00F, 0.00F);
                }

                if (Block.fire.canBlockCatchFire(world, x, y, z - 1)) {
                    world.spawnParticle("largesmoke", x + random.nextDouble(), y + random.nextDouble(), z + (random.nextDouble() * 0.10D), 0.00F, 0.00F, 0.00F);
                    world.spawnParticle("largesmoke", x + random.nextDouble(), y + random.nextDouble(), z + (random.nextDouble() * 0.10D), 0.00F, 0.00F, 0.00F);
                }

                if (Block.fire.canBlockCatchFire(world, x, y, z + 1)) {
                    world.spawnParticle("largesmoke", x + random.nextDouble(), y + random.nextDouble(), (z + 1) - (random.nextDouble() * 0.10D), 0.00F, 0.00F, 0.00F);
                    world.spawnParticle("largesmoke", x + random.nextDouble(), y + random.nextDouble(), (z + 1) - (random.nextDouble() * 0.10D), 0.00F, 0.00F, 0.00F);
                }

                if (Block.fire.canBlockCatchFire(world, x, y + 1, z)) {
                    world.spawnParticle("largesmoke", x + random.nextDouble(), (y + 1) - (random.nextDouble() * 0.10D), z + random.nextDouble(), 0.00F, 0.00F, 0.00F);
                    world.spawnParticle("largesmoke", x + random.nextDouble(), (y + 1) - (random.nextDouble() * 0.10D), z + random.nextDouble(), 0.00F, 0.00F, 0.00F);
                }

            } else {
                world.spawnParticle("largesmoke", x + random.nextDouble(), y + (random.nextDouble() * 0.50D) + 0.50D, z + random.nextDouble(), 0.00F, 0.00F, 0.00F);
                world.spawnParticle("largesmoke", x + random.nextDouble(), y + (random.nextDouble() * 0.50D) + 0.50D, z + random.nextDouble(), 0.00F, 0.00F, 0.00F);
                world.spawnParticle("largesmoke", x + random.nextDouble(), y + (random.nextDouble() * 0.50D) + 0.50D, z + random.nextDouble(), 0.00F, 0.00F, 0.00F);
            }

            ci.cancel();
        }
    }
}
