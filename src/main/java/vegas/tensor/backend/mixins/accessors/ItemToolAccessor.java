package vegas.tensor.backend.mixins.accessors;

import net.minecraft.src.EnumToolMaterial;
import net.minecraft.src.ItemTool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import vegas.tensor.backend.MixinPriority;

/**
 * @author Hoosiers
 * @since 04-13-2026
 */

@Mixin(value = ItemTool.class, priority = MixinPriority.VALUE)
public interface ItemToolAccessor {

    @Accessor(value = "toolMaterial")
    EnumToolMaterial tensor_getToolMaterial();
}
