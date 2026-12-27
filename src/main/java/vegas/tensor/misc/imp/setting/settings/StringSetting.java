package vegas.tensor.misc.imp.setting.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import vegas.tensor.misc.helpers.TensorLogger;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.setting.Setting;

/**
 * @author Hoosiers
 * @since 03-18-2026
 */

public class StringSetting implements Setting<String> {

    private final String NAME;
    private final String DEFAULT_VALUE;

    private String VALUE;

    private final String DESCRIPTION;

    public StringSetting(String NAME, String VALUE, String DESCRIPTION) {
        this.NAME = NAME;
        this.DEFAULT_VALUE = VALUE;

        this.VALUE = VALUE;

        this.DESCRIPTION = DESCRIPTION;
    }

    @Override
    public String getValueTypeName() {
        return "String";
    }

    @Override
    public String getName() {
        return this.NAME;
    }

    @Override
    public String getDefaultValue() {
        return this.DEFAULT_VALUE;
    }

    @Override
    public String getValue() {
        return this.VALUE;
    }

    @Override
    public String getValueString(boolean color) {
        return (color ? ChatColor.AQUA.text() : "") + this.getValue();
    }

    @Override
    public void setValue(String VALUE) {
        this.VALUE = VALUE;
    }

    @Override
    public void setValueFromString(String string) throws Exception {

        if (!string.contains(" ")) {
            string = string.replace("_", " ");
        }

        this.setValue(string);
    }

    @Override
    public void load(JsonElement jsonElement) {
        try {
            this.setValueFromString(jsonElement.getAsString());
        } catch (Exception ignored) {
            this.getTensorLogger().log("Failed to load StringSetting: " + this.getName() + " for hack: " + this.getHackNameForSetting() + "!", TensorLogger.Level.ERROR);
        }
    }

    @Override
    public void save(JsonObject jsonObject) {
        jsonObject.add(this.getName(), new JsonPrimitive(this.getValue()));
    }

    @Override
    public String getDescription() {
        return this.DESCRIPTION;
    }
}
