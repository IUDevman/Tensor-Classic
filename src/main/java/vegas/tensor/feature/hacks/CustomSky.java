package vegas.tensor.feature.hacks;

import net.minecraft.src.Vec3D;
import vegas.tensor.backend.mixins.RenderGlobalMixin;
import vegas.tensor.backend.mixins.WorldMixin;
import vegas.tensor.backend.mixins.WorldProviderHellMixin;
import vegas.tensor.backend.mixins.WorldProviderMixin;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.ColorNoAlphaSetting;

import java.awt.*;

/**
 * @author Hoosiers
 * @since 12-14-2026
 */

@Hack.Info(name = "CustomSky", category = Category.Render, description = "Allows you to customize the sky color and renders.")
public final class CustomSky extends Hack {

    public final BooleanSetting renderSun = new BooleanSetting("Render Sun", false, "Enable to render the sun.");
    public final BooleanSetting renderMoon = new BooleanSetting("Render Moon", false, "Enable to render the moon.");
    public final BooleanSetting renderStars = new BooleanSetting("Render Stars", false, "Enable to render stars.");
    public final ColorNoAlphaSetting overworldColor = new ColorNoAlphaSetting("Overworld Color", new Color(255, 220, 0), "The color for the sky to be rendered as in the overworld.");
    public final ColorNoAlphaSetting netherColor = new ColorNoAlphaSetting("Nether Color", new Color(175, 100, 100), "The color for the sky to be rendered as in the nether.");

    public Vec3D getCustomColor() {
        if (this.isNetherNullSafe()) {
            return Vec3D.createVector(this.netherColor.getValueRainbow().getRed() / 255F, this.netherColor.getValueRainbow().getGreen() / 255F, this.netherColor.getValueRainbow().getBlue() / 255F);
        }

        return Vec3D.createVector(this.overworldColor.getValueRainbow().getRed() / 255F, this.overworldColor.getValueRainbow().getGreen() / 255F, this.overworldColor.getValueRainbow().getBlue() / 255F);
    }

    /**
     * @see RenderGlobalMixin
     * @see WorldMixin
     * @see WorldProviderMixin
     * @see WorldProviderHellMixin
     */
}
