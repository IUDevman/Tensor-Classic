package vegas.tensor.backend.mixins;

import net.minecraft.src.InventoryPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.feature.hacks.LongHotbar;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 12-26-2026
 */

@Mixin(value = InventoryPlayer.class, priority = MixinPriority.VALUE)
public final class InventoryPlayerMixin implements Globals {

    @Shadow
    public int currentItem;

    @Inject(method = "changeCurrentItem", at = @At("HEAD"), cancellable = true)
    public void tensor_onChangeCurrentItem(int mouseButton, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        LongHotbar longHotbar = this.getHackManager().getHack(LongHotbar.class);

        if (longHotbar != null && longHotbar.isEnabled()) {

            if (mouseButton == 0) {
                return;
            }

            int scroll = mouseButton > 0 ? 1 : -1;

            for (this.currentItem -= scroll; this.currentItem < 0; this.currentItem += 10) {

            }

            while (this.currentItem >= 10) {
                this.currentItem -= 10;
            }

            ci.cancel();
        }
    }
}
