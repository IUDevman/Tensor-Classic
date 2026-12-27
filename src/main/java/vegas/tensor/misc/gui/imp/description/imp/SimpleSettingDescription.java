package vegas.tensor.misc.gui.imp.description.imp;

import vegas.tensor.misc.gui.imp.description.GUIDescription;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.setting.Setting;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;

import java.awt.*;
import java.util.ArrayList;

/**
 * @author Hoosiers
 * @since 09-20-2026
 */

public final class SimpleSettingDescription implements GUIDescription {

    private final Setting<?> setting;
    private final String combinedDescription;

    private ArrayList<String> descriptionOverflow = null;
    private int maxTextLength = 0;

    public SimpleSettingDescription(Setting<?> setting, DescriptionModifier modifier) {
        this.setting = setting;

        String combinedDescription = ChatColor.YELLOW.text() + this.setting.getName() + ":" + ChatColor.WHITE.text() + " " + this.setting.getDescription() + modifier.getModifier();

        if (this.setting instanceof BooleanSetting) {
            BooleanSetting booleanSetting = (BooleanSetting) this.setting;

            boolean defaultValue = booleanSetting.getDefaultValue();
            String defaultValueString = ChatColor.LIGHT_GRAY.text() + " Default value = " + (defaultValue ? ChatColor.GREEN.text() : ChatColor.RED.text()) + defaultValue + ChatColor.LIGHT_GRAY.text() + ".";

            combinedDescription += defaultValueString;
        }

        this.combinedDescription = combinedDescription;

        if (this.stringWidth(this.combinedDescription) > this.getMaxTextLength()) {
            this.descriptionOverflow = new ArrayList<>();

            this.addDescriptionToArray(this.combinedDescription, this.descriptionOverflow);

            for (String toTest : this.descriptionOverflow) {
                int testLength = this.stringWidth(toTest);

                if (testLength > this.maxTextLength) {
                    this.maxTextLength = testLength;
                }
            }
        }
    }

    @Override
    public Object getObject() {
        return this.setting;
    }

    @Override
    public void render(int posX, int posY, Color fillColor, Color outlineColor) {
        this.renderSimple(posX, posY, fillColor, outlineColor, this.combinedDescription, this.descriptionOverflow, this.maxTextLength);
    }

    public enum DescriptionModifier {
        NONE(""),
        OPEN_PANEL(" " + ChatColor.YELLOW.text() + "Click to open the setting panel!"),
        CLICK_ACTION(" " + ChatColor.YELLOW.text() + "Click to run the action!");

        private final String modifier;

        DescriptionModifier(String modifier) {
            this.modifier = modifier;
        }

        public String getModifier() {
            return this.modifier;
        }
    }
}
