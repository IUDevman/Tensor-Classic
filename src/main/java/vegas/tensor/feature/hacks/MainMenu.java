package vegas.tensor.feature.hacks;

import vegas.tensor.misc.gui.TensorGUI;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.ColorNoAlphaSetting;

import java.awt.*;

/**
 * @author Hoosiers
 * @since 06-08-2026
 */

@Hack.Info(name = "MainMenu", category = Category.Client, enabled = true, messages = false, drawn = false, description = "Custom Tensor themed main menu for the game.")
public final class MainMenu extends Hack {

    public final ColorNoAlphaSetting color = new ColorNoAlphaSetting("Color", new Color(176, 24, 24, 255), "Sets the color that the main menu should be shaded to.");

    @Override
    public boolean isToggleable() {
        return !(this.getMinecraft().currentScreen instanceof TensorGUI && this.failsNullCheck());
    }

    public float[] getColorArray() {
        return new float[]{this.color.getValueRainbow().getRed() / 255F, this.color.getValueRainbow().getGreen() / 255F, this.color.getValueRainbow().getBlue() / 255F};
    }
}
