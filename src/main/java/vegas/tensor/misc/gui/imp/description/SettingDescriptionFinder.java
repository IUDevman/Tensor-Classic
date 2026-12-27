package vegas.tensor.misc.gui.imp.description;

import vegas.tensor.misc.gui.imp.description.imp.ColorSettingDescription;
import vegas.tensor.misc.gui.imp.description.imp.EnumSettingDescription;
import vegas.tensor.misc.gui.imp.description.imp.NumberSettingDescription;
import vegas.tensor.misc.gui.imp.description.imp.SimpleSettingDescription;
import vegas.tensor.misc.gui.imp.elements.SettingElement;
import vegas.tensor.misc.gui.imp.elements.settings.ColorSettingElement;
import vegas.tensor.misc.imp.setting.NumberSetting;
import vegas.tensor.misc.imp.setting.Setting;
import vegas.tensor.misc.imp.setting.settings.*;

/**
 * @author Hoosiers
 * @since 09-20-2026
 */

public final class SettingDescriptionFinder {

    public static GUIDescription getDescriptionForSetting(SettingElement settingElement) {

        Setting<?> setting = settingElement.getSetting();

        if (setting instanceof BooleanSetting) {
            return new SimpleSettingDescription(setting, SimpleSettingDescription.DescriptionModifier.NONE);
        }

        if (setting instanceof IntegerSetting || setting instanceof DoubleSetting) {
            return new NumberSettingDescription((NumberSetting<?>) setting);
        }

        if (setting instanceof BlockListSetting || setting instanceof ItemListSetting || setting instanceof EntityTypeListSetting || setting instanceof PacketTypeListSetting || setting instanceof SpammerListSetting || setting instanceof StringSetting || setting instanceof WaypointListSetting) {
            return new SimpleSettingDescription(setting, SimpleSettingDescription.DescriptionModifier.OPEN_PANEL);
        }

        if (setting instanceof GeneralButtonSetting) {
            return new SimpleSettingDescription(setting, ((GeneralButtonSetting) setting).getValue().equals(GeneralButtonSetting.ButtonType.ACCOUNTS) ? SimpleSettingDescription.DescriptionModifier.OPEN_PANEL : SimpleSettingDescription.DescriptionModifier.CLICK_ACTION);
        }

        if (setting instanceof EnumSetting) {
            return new EnumSettingDescription((EnumSetting) setting);
        }

        if (setting instanceof ColorSetting && settingElement instanceof ColorSettingElement) {
            return new ColorSettingDescription((ColorSettingElement) settingElement);
        }

        return null;
    }

    private SettingDescriptionFinder() {

    }
}
