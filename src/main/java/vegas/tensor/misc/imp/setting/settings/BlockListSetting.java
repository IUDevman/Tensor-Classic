package vegas.tensor.misc.imp.setting.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.src.Block;
import vegas.tensor.misc.helpers.TensorLogger;
import vegas.tensor.misc.helpers.block.BlockList;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.setting.Setting;

import java.util.ArrayList;

/**
 * @author Hoosiers
 * @since 03-27-2026
 */

public class BlockListSetting implements Setting<BlockList> {

    private final String NAME;

    private final BlockList VALUE;

    private final String DESCRIPTION;

    private final ArrayList<Integer> OPTIONS_LIST;

    public BlockListSetting(String NAME, BlockList VALUE, String DESCRIPTION) {
        this.NAME = NAME;

        this.VALUE = VALUE;

        this.DESCRIPTION = DESCRIPTION;

        this.OPTIONS_LIST = this.getBlockIDNumbers();
    }

    public BlockListSetting(String NAME, BlockList VALUE, ArrayList<Integer> OPTIONS_LIST, String DESCRIPTION) {
        this.NAME = NAME;

        this.VALUE = VALUE;

        this.DESCRIPTION = DESCRIPTION;

        this.OPTIONS_LIST = OPTIONS_LIST;
    }

    @Override
    public String getValueTypeName() {
        return "BlockList";
    }

    @Override
    public String getName() {
        return this.NAME;
    }

    @Deprecated
    @Override
    public BlockList getDefaultValue() {
        return null;
    }

    @Override
    public BlockList getValue() {
        return this.VALUE;
    }

    @Override
    public String getValueString(boolean color) {
        return (color ? ChatColor.AQUA.text() : "") + this.getValue().saveBlockListToString();
    }

    @Deprecated
    @Override
    public void setValue(BlockList VALUE) {

    }

    @Override
    public void setValueFromString(String string) throws Exception {
        this.getValue().loadBlockListFromString(string, true);
    }

    public void addBlock(Block block) {
        this.getValue().addToBlockList(block);
        this.hasChanged();

    }

    public void addBlock(int blockID) {
        this.getValue().addToBlockList(blockID, true);
        this.hasChanged();
    }

    public void removeBlock(Block block) {
        this.getValue().removeFromBlockList(block);
        this.hasChanged();
    }

    public void removeBlock(int blockID) {
        this.getValue().removeFromBlockList(blockID);
        this.hasChanged();
    }

    public void hasChanged() {

    }

    public boolean containsBlock(Block block) {
        return this.getValue().containsBlock(block);
    }

    public boolean containsBlock(int blockID) {
        return this.getValue().containsBlock(blockID);
    }

    public ArrayList<Integer> getOptionsList() {
        return this.OPTIONS_LIST;
    }

    private ArrayList<Integer> getBlockIDNumbers() {
        ArrayList<Integer> toReturn = new ArrayList<>();

        for (Block block : Block.blocksList) {
            if (block == null) {
                continue;
            }

            toReturn.add(block.blockID);
        }

        return toReturn;
    }

    @Override
    public void load(JsonElement jsonElement) {
        try {
            String value = jsonElement.getAsString();

            if (!value.equals("null")) {
                this.setValueFromString(value);
            }
        } catch (Exception ignored) {
            this.getTensorLogger().log("Failed to load BlockListSetting: " + this.getName() + " for hack: " + this.getHackNameForSetting() + "!", TensorLogger.Level.ERROR);
        }
    }

    @Override
    public void save(JsonObject jsonObject) {

        String value = this.getValue().saveBlockListToString();

        if (value == null || value.isEmpty() || value.equals(" ") || value.equals("_")) {
            value = "null";
        }

        jsonObject.add(this.getName(), new JsonPrimitive(value));
    }

    @Override
    public void reset() {
        /* removed reset 04-08-26 */
    }

    @Override
    public String getDescription() {
        return this.DESCRIPTION;
    }
}
