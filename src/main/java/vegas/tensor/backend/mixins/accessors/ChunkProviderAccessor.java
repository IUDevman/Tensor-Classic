package vegas.tensor.backend.mixins.accessors;

import net.minecraft.src.ChunkProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import vegas.tensor.backend.MixinPriority;

import java.util.Map;

/**
 * @author Hoosiers
 * @since 09-19-2026
 */

@Mixin(value = ChunkProvider.class, priority = MixinPriority.VALUE)
public interface ChunkProviderAccessor {

    @Accessor(value = "chunkMap")
    Map tensor_getChunkMap();
}
