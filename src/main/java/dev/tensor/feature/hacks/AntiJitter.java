package dev.tensor.feature.hacks;

import dev.tensor.misc.imp.hack.Category;
import dev.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 12-20-2026
 */

@Hack.Info(name = "AntiJitter", category = Category.Render, description = "Prevents the world rendering jitter when far from spawn.", enabled = true)
public final class AntiJitter extends Hack {

    /**
     * @see dev.tensor.backend.mixins.RenderListMixin
     */
}
