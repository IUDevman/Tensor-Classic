package vegas.tensor.feature.hacks;

import vegas.tensor.backend.mixins.ItemRendererMixin;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.DoubleSetting;

/**
 * @author Hoosiers
 * @since 12-15-2026
 */

@Hack.Info(name = "ViewModel", category = Category.Render, description = "Changes how your hand or held item is rendered in first-person.")
public final class ViewModel extends Hack {

    public final BooleanSetting renderHand = new BooleanSetting("Render Empty Hand", false, "Enable to render your hand if you are not holding any items.");
    public final DoubleSetting x = new DoubleSetting("X Offset", 0.0, -2.0, 2.0, 2, "None", "How far to offset the item x axis.");
    public final DoubleSetting y = new DoubleSetting("Y Offset", 0.2, -2.0, 2.0, 2, "None", "How far to offset the item y axis.");
    public final DoubleSetting z = new DoubleSetting("Z Offset", -1.2, -2.0, 2.0, 2, "None", "How far to offset the item z axis.");
    public final DoubleSetting scale = new DoubleSetting("Scale", 0.80, 0.5, 1.5, 2, "None", "Modifies the scale of the item size.");
    public final BooleanSetting applyHandScale = new BooleanSetting("Scale Empty Hand", false, "Enable to apply scaling to your empty hand.");

    /**
     * @see ItemRendererMixin
     */
}
