package vegas.tensor.misc.imp.setting.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.src.Item;
import vegas.tensor.misc.helpers.TensorLogger;
import vegas.tensor.misc.helpers.inventory.ItemList;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.setting.Setting;

import java.util.ArrayList;

/**
 * @author Hoosiers
 * @since 12-22-2026
 */

public class ItemListSetting implements Setting<ItemList> {

    private final String NAME;

    private final ItemList VALUE;

    private final String DESCRIPTION;

    private final ArrayList<Integer> OPTIONS_LIST;

    public ItemListSetting(String NAME, ItemList VALUE, String DESCRIPTION) {
        this.NAME = NAME;

        this.VALUE = VALUE;

        this.DESCRIPTION = DESCRIPTION;

        this.OPTIONS_LIST = this.getItemIDNumbers();
    }

    public ItemListSetting(String NAME, ItemList VALUE, ArrayList<Integer> OPTIONS_LIST, String DESCRIPTION) {
        this.NAME = NAME;

        this.VALUE = VALUE;

        this.DESCRIPTION = DESCRIPTION;

        this.OPTIONS_LIST = OPTIONS_LIST;
    }

    @Override
    public String getValueTypeName() {
        return "ItemList";
    }

    @Override
    public String getName() {
        return this.NAME;
    }

    @Deprecated
    @Override
    public ItemList getDefaultValue() {
        return null;
    }

    @Override
    public ItemList getValue() {
        return this.VALUE;
    }

    @Override
    public String getValueString(boolean color) {
        return (color ? ChatColor.AQUA.text() : "") + this.getValue().saveItemListToString();
    }

    public void addItem(Item item) {
        this.getValue().addItemToList(item);
        this.hasChanged();

    }

    public void addItem(int itemID) {
        this.getValue().addToItemList(itemID);
        this.hasChanged();
    }

    public void removeItem(Item item) {
        this.getValue().removeFromItemList(item);
        this.hasChanged();
    }

    public void removeItem(int itemID) {
        this.getValue().removeFromItemList(itemID);
        this.hasChanged();
    }

    public void hasChanged() {

    }

    public boolean containsItem(Item item) {
        return this.getValue().containsItem(item);
    }

    public boolean containsItem(int itemID) {
        return this.getValue().containsItem(itemID);
    }

    public ArrayList<Integer> getOptionsList() {
        return this.OPTIONS_LIST;
    }

    private ArrayList<Integer> getItemIDNumbers() {
        ArrayList<Integer> toReturn = new ArrayList<>();

        for (Item item : Item.itemsList) {
            if (item == null) {
                continue;
            }

            int itemID = item.shiftedIndex;

            if (itemID >= 256) {
                toReturn.add(itemID);
            }
        }

        return toReturn;
    }

    @Deprecated
    @Override
    public void setValue(ItemList VALUE) {

    }

    @Override
    public void setValueFromString(String string) throws Exception {
        this.getValue().loadItemListFromString(string);
    }

    @Override
    public void load(JsonElement jsonElement) {
        try {
            this.setValueFromString(jsonElement.getAsString());

        } catch (Exception ignored) {
            this.getTensorLogger().log("Failed to load ItemListSetting: " + this.getName() + " for hack: " + this.getHackNameForSetting() + "!", TensorLogger.Level.ERROR);
        }
    }

    @Override
    public void save(JsonObject jsonObject) {
        String value = this.getValue().saveItemListToString();

        if (value.isEmpty() || value.equals(" ") || value.equals("_")) {
            value = "null";
        }

        jsonObject.add(this.getName(), new JsonPrimitive(value));
    }

    @Override
    public void reset() {

    }

    @Override
    public String getDescription() {
        return this.DESCRIPTION;
    }
}
