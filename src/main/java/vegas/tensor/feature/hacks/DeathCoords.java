package vegas.tensor.feature.hacks;

import net.minecraft.src.GuiGameOver;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 04-05-2026
 */

@Hack.Info(name = "DeathCoords", category = Category.Misc, description = "Posts into chat the last known coordinates of your player on death.")
public final class DeathCoords extends Hack {

    private boolean messaged = false;

    @Override
    public void onEnable(boolean isNull) {
        this.messaged = false;
    }

    @Override
    public void onClientTick() {

        if (this.getMinecraft().currentScreen instanceof GuiGameOver) {

            if (!this.messaged) {
                this.sendClientMessageWithHeader(ChatColor.RED.text() + "You died at x = " + ChatColor.AQUA.text()
                        + ((int) this.getPlayer().posX) + ChatColor.RED.text() + ", y = " + ChatColor.AQUA.text()
                        + ((int) this.getPlayer().posY) + ChatColor.RED.text() + ", z = " + ChatColor.AQUA.text()
                        + ((int) this.getPlayer().posZ) + ChatColor.RED.text() + "!");
            }

            this.messaged = true;

        } else {
            this.messaged = false;
        }
    }
}
