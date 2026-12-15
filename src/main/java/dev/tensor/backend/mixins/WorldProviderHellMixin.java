package dev.tensor.backend.mixins;

import dev.tensor.backend.MixinPriority;
import dev.tensor.feature.hacks.CustomSky;
import dev.tensor.misc.imp.Globals;
import net.minecraft.src.Vec3D;
import net.minecraft.src.WorldProviderHell;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * @author Hoosiers
 * @since 12-14-2026
 */

@Mixin(value = WorldProviderHell.class, priority = MixinPriority.VALUE)
public final class WorldProviderHellMixin implements Globals {

    @Inject(method = "func_4096_a", at = @At("HEAD"), cancellable = true)
    public void tensor_onGetSkyColor4(float celestialAngle, float randomTicks, CallbackInfoReturnable<Vec3D> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        CustomSky customSky = this.getHackManager().getHack(CustomSky.class);

        if (customSky == null || !customSky.isEnabled()) {
            return;
        }

        cir.setReturnValue(customSky.getCustomColor());
    }
}
