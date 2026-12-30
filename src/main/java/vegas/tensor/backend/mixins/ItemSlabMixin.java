package vegas.tensor.backend.mixins;

import net.minecraft.src.BlockStep;
import net.minecraft.src.ItemBlock;
import net.minecraft.src.ItemSlab;
import net.minecraft.src.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 12-30-2026
 */

@Mixin(value = ItemSlab.class, priority = MixinPriority.VALUE)
public final class ItemSlabMixin extends ItemBlock implements Globals {

    public ItemSlabMixin(int blockID) {
        super(blockID);
    }

    //Fixes vanilla crash with some slabs having invalid names.
    @Inject(method = "getItemNameIS", at = @At("HEAD"), cancellable = true)
    public void tensor_onGetItemNameIS(ItemStack itemStack, CallbackInfoReturnable<String> cir) {
        int itemDamage = itemStack.getItemDamage();

        if (itemDamage < 0) {
            //Doesn't really matter what we put here it won't show up anyway.
            cir.setReturnValue("§c" + super.getItemName() + " (Glitched)");
            return;
        }

        if (itemDamage >= BlockStep.field_22037_a.length) {
            //Doesn't really matter what we put here it won't show up anyway.
            cir.setReturnValue("§c" + super.getItemName() + " (Glitched)");
            return;
        }

        cir.setReturnValue(super.getItemName() + "." + BlockStep.field_22037_a[itemDamage]);
    }
}
