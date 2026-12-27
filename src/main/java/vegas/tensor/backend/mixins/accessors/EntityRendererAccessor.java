package vegas.tensor.backend.mixins.accessors;

import net.minecraft.src.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import vegas.tensor.backend.MixinPriority;

/**
 * @author Hoosiers
 * @since 04-12-2026
 */

@Mixin(value = EntityRenderer.class, priority = MixinPriority.VALUE)
public interface EntityRendererAccessor {

    @Accessor(value = "field_22228_r")
    float tensor_getCameraDistance();

    @Accessor(value = "field_22228_r")
    void tensor_setCameraDistance(float cameraDistance);
}
