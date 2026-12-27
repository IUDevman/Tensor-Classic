package vegas.tensor.feature.hacks;

import net.minecraft.src.GuiGameOver;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 04-05-2026
 */

@Hack.Info(name = "AutoRespawn", category = Category.Misc, description = "Automatically respawns the player after death")
public final class AutoRespawn extends Hack {

    @Override
    public void onClientTick() {
        if (this.getMinecraft().currentScreen instanceof GuiGameOver) {
            this.getPlayer().respawnPlayer();
        }
    }
}
