package vegas.tensor.feature.hacks;

import org.lwjgl.input.Keyboard;
import vegas.tensor.misc.gui.TensorHUDEditor;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.ColorSetting;
import vegas.tensor.misc.imp.setting.settings.EnumSetting;

import java.awt.*;

/**
 * @author Hoosiers
 * @since 03-25-2026
 */

@Hack.Info(name = "HUDEditor", category = Category.Client, bind = Keyboard.KEY_GRAVE, description = "Opens custom HUD editor to move around client HUD objects with your mouse.")
public final class HUDEditor extends Hack {

    @Override
    public boolean shouldDisableOnCloseGame() {
        return true;
    }

    public final BooleanSetting showDescriptions = new BooleanSetting("Show Descriptions", true, "Enable to show HUD Object descriptions when shift is held.");
    public final BooleanSetting renderDescriptionsWithNoOpacity = new BooleanSetting("No Opacity Descriptions", false, "Renders descriptions without opacity for better readability.");
    public final EnumSetting render = new EnumSetting("Render", RenderType.Both, new String[]{
            "This is how HUD objects will be rendered in the editor.",
            "Outline® Renders an outline around HUD object boundaries.",
            "Object® Renders all of the actual HUD objects.",
            "Both® Renders both the object and outline."
    });
    public final ColorSetting fillColor = new ColorSetting("Fill Color", new Color(0, 0, 0, 150), "Sets the color of description box fill.");
    public final ColorSetting outlineColor = new ColorSetting("Outline Color", new Color(62, 11, 10, 200), "Sets the color of HUD object and description box outlines.");

    private TensorHUDEditor tensorHUDEditor = null;

    @Override
    public void onEnable(boolean isNull) {
        if (isNull) {
            return;
        }

        if (this.getHackManager().getHack(ClickGUI.class).isEnabled()) {
            this.getHackManager().getHack(ClickGUI.class).toggle();
        }

        if (this.tensorHUDEditor == null) {
            this.tensorHUDEditor = new TensorHUDEditor(this);
        }

        this.getMinecraft().displayGuiScreen(this.tensorHUDEditor);
    }

    public boolean isRenderingInEditor() {
        if (!this.isEnabled()) {
            return false;
        }

        return !this.render.getValue().equals(RenderType.Outline);
    }

    public enum RenderType {
        Outline,
        Object,
        Both
    }
}
