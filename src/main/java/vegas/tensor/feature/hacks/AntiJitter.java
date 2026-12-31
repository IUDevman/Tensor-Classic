package vegas.tensor.feature.hacks;

import vegas.tensor.backend.mixins.RenderListMixin;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 12-20-2026
 */

@Hack.Info(name = "AntiJitter", category = Category.Render, description = "Prevents the world rendering jitter when far from spawn.", enabled = true)
public final class AntiJitter extends Hack {

    /**
     * @see vegas.tensor.backend.mixins.BlockFireMixin
     * @see vegas.tensor.backend.mixins.BlockFurnaceMixin
     * @see vegas.tensor.backend.mixins.BlockRedstoneRepeaterMixin
     * @see vegas.tensor.backend.mixins.BlockRedstoneTorchMixin
     * @see vegas.tensor.backend.mixins.BlockTorchMixin
     * @see vegas.tensor.backend.mixins.RenderBlocksMixin
     * @see RenderListMixin
     */
}
