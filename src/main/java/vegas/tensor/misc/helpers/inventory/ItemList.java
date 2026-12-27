package vegas.tensor.misc.helpers.inventory;

import net.minecraft.src.Item;
import vegas.tensor.misc.imp.Globals;

import java.util.ArrayList;

/**
 * @author Hoosiers
 * @since 12-22-2026
 */

public final class ItemList implements Globals {

    private final ArrayList<String> itemListDefault;
    private final ArrayList<String> itemList;

    public ItemList(ArrayList<String> itemList) {
        this.itemListDefault = new ArrayList<>(itemList);
        this.itemList = new ArrayList<>(itemList);
    }

    public void addItemToList(Item item) {
        if (item == null) {
            return;
        }

        int itemID = item.shiftedIndex;

        this.addToItemList(itemID);
    }

    public void addToItemList(int itemID) {
        if (itemID < 256) {
            return;
        }

        String itemString = String.valueOf(itemID);

        if (!this.itemList.contains(itemString)) {
            this.itemList.add(itemString);
        }
    }

    public void removeFromItemList(Item item) {
        if (item == null) {
            return;
        }

        this.removeFromItemList(item.shiftedIndex);
    }

    public void removeFromItemList(int itemID) {
        this.itemList.remove(String.valueOf(itemID));
    }

    public void clearItemList() {
        this.itemList.clear();
    }

    public void resetItemList() {
        this.clearItemList();
        this.itemList.addAll(this.itemListDefault);
    }

    public boolean containsItem(Item item) {
        if (item == null) {
            return false;
        }

        return this.containsItem(item.shiftedIndex);
    }

    public boolean containsItem(int itemID) {
        if (itemID < 256) {
            return false;
        }

        return this.itemList.contains(String.valueOf(itemID));
    }

    public void loadItemListFromString(String toLoad) {
        this.clearItemList();

        if (toLoad == null || toLoad.isEmpty() || toLoad.equalsIgnoreCase(" ") || toLoad.equalsIgnoreCase("_")) {
            return;
        }

        if (toLoad.equalsIgnoreCase("null")) {
            return;
        }

        String[] pooled = toLoad.split("_");

        for (int i = 0; i < pooled.length; i++) {
            String toConvert = pooled[i];

            if (toConvert == null || toConvert.isEmpty()) {
                continue;
            }

            int found = Integer.parseInt(toConvert);

            if (found < 256) {
                continue;
            }

            this.addToItemList(found);
        }
    }

    public String saveItemListToString() {
        if (this.itemList.isEmpty()) {
            return "null";
        }

        StringBuilder list = new StringBuilder();

        this.itemList.forEach(integer -> list.append(integer).append("_"));

        String toReturn = list.toString();
        toReturn = toReturn.substring(0, toReturn.length() - 1);

        return toReturn;
    }

    private static final ArrayList<String> CUSTOM = new ArrayList<>();

    public static ArrayList<String> CUSTOM() {
        return new ArrayList<>(CUSTOM);
    }
}
