package vegas.tensor.backend.mixins.accessors;

import net.minecraft.src.GuiIngame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import vegas.tensor.backend.MixinPriority;

import java.util.List;

/**
 * @author Hoosiers
 * @since 04-11-2026
 */

@Mixin(value = GuiIngame.class, priority = MixinPriority.VALUE)
public interface GuiIngameAccessor {

    @SuppressWarnings("rawtypes")
    @Accessor(value = "chatMessageList")
    List tensor_getChatMessageList();
}
