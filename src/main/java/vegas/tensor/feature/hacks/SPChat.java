package vegas.tensor.feature.hacks;

import org.lwjgl.input.Keyboard;
import vegas.tensor.misc.helpers.extensions.TensorSPGuiChat;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 09-10-2026
 */

@Hack.Info(name = "SPChat", category = Category.Client, enabled = true, drawn = false, description = "Allows for commands to be used in singleplayer.")
public final class SPChat extends Hack {

    @Override
    public void onClientTick() {
        if (this.isMultiplayer()) {
            return;
        }

        if (this.getMinecraft().currentScreen != null) {
            return;
        }

        if (this.getPlayer().isDead) {
            return;
        }

        if (Keyboard.isKeyDown(this.getMinecraft().gameSettings.keyBindChat.keyCode)) {
            this.getMinecraft().displayGuiScreen(new TensorSPGuiChat());
        }
    }
}
