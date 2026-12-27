package vegas.tensor.backend.mixins;

import net.minecraft.src.Vec3D;
import net.minecraft.src.WorldProviderHell;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.feature.hacks.CustomSky;
import vegas.tensor.misc.imp.Globals;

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
