package vegas.tensor.backend.mixins;

import net.minecraft.src.Tessellator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 03-26-2026
 */

@Mixin(value = Tessellator.class, priority = MixinPriority.VALUE)
public abstract class TessellatorMixin implements Globals {

    @Shadow
    public abstract void setColorRGBA(int red, int green, int blue, int alpha);

    @Inject(method = "setColorOpaque", at = @At("HEAD"), cancellable = true)
    public void tensor_onSetColorOpaque(int red, int green, int blue, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.isXrayEnabled()) {
            return;
        }

        if (this.getXray().shouldRenderOpacity()) {
            this.setColorRGBA(red, green, blue, this.getXray().opacityValue.getValue());
            ci.cancel();
        }
    }
}