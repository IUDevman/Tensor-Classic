package vegas.tensor.backend.mixins.accessors;

import net.minecraft.src.PlayerControllerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import vegas.tensor.backend.MixinPriority;

/**
 * @author Hoosiers
 * @since 04-16-2026
 */

@Mixin(value = PlayerControllerMP.class, priority = MixinPriority.VALUE)
public interface PlayerControllerMPAccessor {

    @Accessor(value = "blockHitDelay")
    int tensor_getBlockHitDelay();

    @Accessor(value = "blockHitDelay")
    void tensor_setBlockHitDelay(int blockHitDelay);

    @Accessor(value = "curBlockDamageMP")
    float tensor_getCurBlockDamageMP();
}
