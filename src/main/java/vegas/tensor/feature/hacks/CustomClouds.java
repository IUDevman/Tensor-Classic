package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.variable.RenderSkyEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.ColorNoAlphaSetting;

import java.awt.*;

/**
 * @author Hoosiers
 * @since 04-01-2026
 */

@Hack.Info(name = "CustomClouds", category = Category.Render, description = "Modifies cloud rendering and color.")
public final class CustomClouds extends Hack {

    public final BooleanSetting renderClouds = new BooleanSetting("Render Clouds", true, "Disable to not render clouds.");
    public final BooleanSetting customColor = new BooleanSetting("Custom Color", true, "Enable to render clouds in a defined color.");
    public final ColorNoAlphaSetting color = new ColorNoAlphaSetting("Color", new Color(255, 0, 0, 255), "Sets the custom color of clouds.");

    @SuppressWarnings("unused")
    private final EventAction<RenderSkyEvent> renderSkyEventAction = this.addHackEventAction(new EventAction<>(RenderSkyEvent.class, event -> {
        if (!event.type.equals(RenderSkyEvent.Type.CLOUDS)) {
            return;
        }

        if (!this.renderClouds.getValue()) {
            event.cancel();
            return;
        }

        if (this.customColor.getValue()) {
            event.setNewColor(this.color.getValueRainbow());
        }
    }));
}
