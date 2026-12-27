package vegas.tensor.misc.imp.setting.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import vegas.tensor.misc.helpers.TensorLogger;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.setting.NumberSetting;

/**
 * @author Hoosiers
 * @since 03-18-2026
 */

public class IntegerSetting implements NumberSetting<Integer> {

    private final String NAME;
    private final int MIN_VALUE;
    private final int MAX_VALUE;
    private final int DEFAULT_VALUE;
    private final String UNITS;
    private final String DESCRIPTION;

    private int VALUE;

    public IntegerSetting(String NAME, int VALUE, int MIN_VALUE, int MAX_VALUE, String UNITS, String DESCRIPTION) {
        this.NAME = NAME;
        this.MIN_VALUE = MIN_VALUE;
        this.MAX_VALUE = MAX_VALUE;

        this.setValue(VALUE);

        this.DEFAULT_VALUE = this.VALUE;

        this.UNITS = UNITS;
        this.DESCRIPTION = DESCRIPTION;
    }

    public IntegerSetting(String NAME, int VALUE, int MIN_VALUE, int MAX_VALUE) {
        this.NAME = NAME;
        this.MIN_VALUE = MIN_VALUE;
        this.MAX_VALUE = MAX_VALUE;

        this.setValue(VALUE);

        this.DEFAULT_VALUE = this.VALUE;

        this.UNITS = "None";
        this.DESCRIPTION = "None";
    }

    @Override
    public String getValueTypeName() {
        return "Integer";
    }

    @Override
    public String getName() {
        return this.NAME;
    }

    @Override
    public Integer getDefaultValue() {
        return this.DEFAULT_VALUE;
    }

    @Override
    public Integer getValue() {
        return this.VALUE;
    }

    @Override
    public String getValueString(boolean color) {
        return (color ? ChatColor.AQUA.text() : "") + this.getValue().toString();
    }

    @Override
    public void setValue(Integer VALUE) {
        if (VALUE < this.getMin()) {
            VALUE = this.getMin();
        } else if (VALUE > this.getMax()) {
            VALUE = this.getMax();
        }

        this.VALUE = VALUE;
    }

    @Override
    public void setValueFromString(String string) throws Exception {
        int VALUE = Integer.parseInt(string);

        this.setValue(VALUE);
    }

    @Override
    public Integer getMin() {
        return this.MIN_VALUE;
    }

    @Override
    public Integer getMax() {
        return this.MAX_VALUE;
    }

    @Override
    public String getUnits() {
        return this.UNITS;
    }

    @Override
    public void load(JsonElement jsonElement) {
        try {
            this.setValueFromString(jsonElement.getAsString());
        } catch (Exception ignored) {
            this.getTensorLogger().log("Failed to load IntegerSetting: " + this.getName() + " for hack: " + this.getHackNameForSetting() + "!", TensorLogger.Level.ERROR);
        }
    }

    @Override
    public void save(JsonObject jsonObject) {
        jsonObject.add(this.getName(), new JsonPrimitive(this.getValue().toString()));
    }

    @Override
    public String getDescription() {
        return this.DESCRIPTION;
    }
}
