package vegas.tensor.backend.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.src.RenderList;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.TensorRedirect;
import vegas.tensor.feature.hacks.AntiJitter;
import vegas.tensor.misc.imp.Globals;

import java.nio.IntBuffer;

/**
 * @author Hoosiers
 * @since 12-20-2026
 */

@Mixin(value = RenderList.class, priority = MixinPriority.VALUE)
public final class RenderListMixin implements Globals {

    @Shadow
    private boolean field_1235_h;

    @Shadow
    private IntBuffer field_1236_g;

    @Shadow
    private int field_1242_a;

    @Shadow
    private int field_1241_b;

    @Shadow
    private int field_1240_c;

    @Shadow
    private float field_1239_d;

    @Shadow
    private float field_1238_e;

    @Shadow
    private float field_1237_f;

    @Unique
    private double dX;

    @Unique
    private double dY;

    @Unique
    private double dZ;

    @Inject(method = "func_861_a", at = @At("HEAD"), cancellable = true)
    private void tensor_onFunc_861_a(int x, int y, int z, double dX, double dY, double dZ, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        AntiJitter antiJitter = this.getHackManager().getHack(AntiJitter.class);

        if (antiJitter != null && antiJitter.isEnabled()) {
            this.field_1235_h = true;
            this.field_1236_g.clear();
            this.field_1242_a = x;
            this.field_1241_b = y;
            this.field_1240_c = z;

            this.dX = dX;
            this.dY = dY;
            this.dZ = dZ;

            ci.cancel();
        }
    }

    @TensorRedirect
    @WrapOperation(method = "func_860_a", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V", remap = false))
    private void tensor_onFunc_860_aInvokeTranslate(float x, float y, float z, Operation<Void> original) {
        if (this.failsNullCheck()) {
            return;
        }

        AntiJitter antiJitter = this.getHackManager().getHack(AntiJitter.class);

        if (antiJitter != null && antiJitter.isEnabled()) {
            GL11.glTranslated(this.field_1242_a - this.dX, this.field_1241_b - this.dY, this.field_1240_c - this.dZ);

        } else {
            GL11.glTranslatef((float) this.field_1242_a - this.field_1239_d, (float) this.field_1241_b - this.field_1238_e, (float) this.field_1240_c - this.field_1237_f);
        }
    }
}
