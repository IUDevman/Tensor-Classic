package vegas.tensor.misc.imp.setting.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import vegas.tensor.misc.helpers.TensorLogger;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.setting.Setting;

import java.util.Arrays;

/**
 * @author Hoosiers
 * @since 05-20-2021
 */

public class EnumSetting implements Setting<Enum<?>> {

    private final String NAME;
    private final Enum<?> DEFAULT_VALUE;

    private Enum<?> VALUE;

    private final String[] ENUMDESCRIPTION;

    public EnumSetting(String NAME, Enum<?> VALUE, String[] ENUMDESCRIPTION) {
        this.NAME = NAME;
        this.DEFAULT_VALUE = VALUE;

        this.VALUE = VALUE;

        this.ENUMDESCRIPTION = ENUMDESCRIPTION;
    }

    @Override
    public String getValueTypeName() {
        return "Enum";
    }

    @Override
    public String getName() {
        return this.NAME;
    }

    @Override
    public Enum<?> getDefaultValue() {
        return this.DEFAULT_VALUE;
    }

    @Override
    public Enum<?> getValue() {
        return this.VALUE;
    }

    @Override
    public String getValueString(boolean color) {
        return (color ? ChatColor.AQUA.text() : "") + this.getValue().name();
    }

    @Override
    public void setValue(Enum<?> VALUE) {
        this.VALUE = VALUE;
    }

    @Override
    public void setValueFromString(String string) throws Exception {
        Enum<?>[] array = this.getEnumConstants();

        Arrays.stream(array).forEach(anEnum -> {
            if (anEnum.name().equalsIgnoreCase(string)) {
                this.setValue(anEnum);
            }
        });
    }

    public Enum<?>[] getEnumConstants() {
        return this.getValue().getDeclaringClass().getEnumConstants();
    }

    public void increment() {
        Enum<?>[] array = this.getEnumConstants();
        int index = getValue().ordinal() + 1;

        if (index >= array.length) index = 0;

        this.setValue(array[index]);
    }

    @Override
    public void load(JsonElement jsonElement) {
        try {
            this.setValueFromString(jsonElement.getAsString());
        } catch (Exception ignored) {
            this.getTensorLogger().log("Failed to load EnumSetting: " + this.getName() + " for hack: " + this.getHackNameForSetting() + "!", TensorLogger.Level.ERROR);
        }
    }

    @Override
    public void save(JsonObject jsonObject) {
        jsonObject.add(this.getName(), new JsonPrimitive(this.getValue().toString()));
    }

    @Override
    public String getDescription() {
        return "";
    }

    public String[] getEnumDescription() {
        return this.ENUMDESCRIPTION;
    }
}
