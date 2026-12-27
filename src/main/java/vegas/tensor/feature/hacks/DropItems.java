package vegas.tensor.feature.hacks;

import net.minecraft.src.*;
import vegas.tensor.misc.gui.TensorGUI;
import vegas.tensor.misc.gui.TensorHUDEditor;
import vegas.tensor.misc.helpers.block.BlockList;
import vegas.tensor.misc.helpers.inventory.ItemList;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BlockListSetting;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;
import vegas.tensor.misc.imp.setting.settings.ItemListSetting;

/**
 * @author Hoosiers
 * @since 12-22-2026
 */

@Hack.Info(name = "DropItems", category = Category.Player, description = "Automatically drop defined junk items.")
public final class DropItems extends Hack {

    public final BooleanSetting screenStop = new BooleanSetting("Stop In Inv Screens", true, "Enable to prevent the hack from dropping in inventory screens.");
    public final BlockListSetting blockList = new BlockListSetting("Drop BlockIDs List", new BlockList(BlockList.CUSTOM()), "Set blocks to drop out of the inventory.");
    public final ItemListSetting itemList = new ItemListSetting("Drop ItemIDs List", new ItemList(ItemList.CUSTOM()), "Set items to drop out of the inventory.");
    public final IntegerSetting delay = new IntegerSetting("Tick Delay", 4, 0, 20, "Ticks", "The amount of time between dropping items.");

    private int delayTicks = 0;

    @Override
    public void onEnable(boolean isNull) {
        this.delayTicks = this.delay.getValue();
    }

    @Override
    public void onClientTick() {
        if (this.delayTicks < this.delay.getValue()) {
            this.delayTicks++;
            return;
        }

        if (this.screenStop.getValue() && this.getMinecraft().currentScreen != null &&
                !(this.getMinecraft().currentScreen instanceof TensorGUI) &&
                !(this.getMinecraft().currentScreen instanceof TensorHUDEditor) &&
                !(this.getMinecraft().currentScreen instanceof GuiIngameMenu) &&
                !(this.getMinecraft().currentScreen instanceof GuiChat)) {
            return;
        }

        int toDrop = -1;

        for (int i = 0; i < 36; i++) {

            ItemStack stack = this.getInventory().mainInventory[i];

            if (stack == null) {
                continue;
            }

            if (this.isItemStackJunk(stack)) {
                toDrop = i;
                break;
            }
        }

        if (toDrop != -1) {
            ItemStack toDropStack = this.getInventory().mainInventory[toDrop];

            Packet102WindowClick clickInv = new Packet102WindowClick(0, toDrop < 9 ? toDrop + 36 : toDrop, 0, false, toDropStack, this.getPlayer().inventorySlots.func_20111_a(this.getInventory()));
            this.sendPacket(clickInv);
            this.getPlayer().inventory.mainInventory[toDrop] = null;

            Packet102WindowClick clickNone = new Packet102WindowClick(0, -999, 0, false, null, this.getPlayer().inventorySlots.func_20111_a(this.getInventory()));
            this.sendPacket(clickNone);

            this.delayTicks = 0;
        }
    }

    private boolean isItemStackJunk(ItemStack stack) {
        return this.isItemJunk(stack.getItem());
    }

    public boolean isItemJunk(Item item) {
        int id = item.shiftedIndex;

        if (id < 256) {
            return this.blockList.containsBlock(id);

        } else {
            return this.itemList.containsItem(id);
        }
    }
}
