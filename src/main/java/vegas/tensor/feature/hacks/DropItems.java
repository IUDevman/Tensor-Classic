package vegas.tensor.feature.hacks;

import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.Packet102WindowClick;
import vegas.tensor.misc.helpers.block.BlockList;
import vegas.tensor.misc.helpers.inventory.ItemList;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.*;

/**
 * @author Hoosiers
 * @since 12-22-2026
 */

@Hack.Info(name = "DropItems", category = Category.Player, description = "Automatically drop defined junk items.")
public final class DropItems extends Hack {

    public final BooleanSetting screenStop = new BooleanSetting("Stop In Inv Screens", true, "Enable to prevent the hack from dropping in inventory screens.");
    public final EnumSetting dropMode = new EnumSetting("Mode", Mode.All, new String[]{
            "This defines what slots the hack should check for droppable items.",
            "All® Hack checks all slots (0-35).",
            "Hotbar® Hack checks only slots in the hotbar (0-8).",
            "Inventory® Hack checks only slots in the inventory (9-35).",
            "Custom® Hack checks from a defined start slot to a defined end slot."
    });
    public final IntegerSetting customStart = new IntegerSetting("Custom Start", 27, 0, 35, "Slot", "This is the slot to start checking drops in Custom Mode.") {

        @Override
        public void setValue(Integer value) {
            if (this.getHackManager() == null) {
                super.setValue(value);
                return;
            }

            DropItems dropItems = this.getHackManager().getHack(DropItems.class);

            if (dropItems != null && dropItems.customEnd != null) {
                int end = dropItems.customEnd.getValue();

                if (value > end) {
                    value = end;
                }
            }

            super.setValue(value);
        }
    };
    public final IntegerSetting customEnd = new IntegerSetting("Custom End", 35, 0, 35, "Slot", "This is the slot to stop checking drops in Custom Mode.") {

        @Override
        public void setValue(Integer value) {
            if (this.getHackManager() == null) {
                super.setValue(value);
                return;
            }

            DropItems dropItems = this.getHackManager().getHack(DropItems.class);

            if (dropItems != null && dropItems.customStart != null) {
                int start = dropItems.customStart.getValue();

                if (value < start) {
                    value = start;
                }
            }

            super.setValue(value);
        }
    };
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

        if (this.screenStop.getValue() && this.isInInventoryScreen()) {
            return;
        }

        int toDrop = -1;

        int start = 0;
        int end = 36;

        switch ((Mode) this.dropMode.getValue()) {
            case Hotbar:
                end = 9;
                break;

            case Inventory:
                start = 9;
                break;

            case Custom:
                start = this.customStart.getValue();
                end = this.customEnd.getValue() + 1;

                if (start > 35) {
                    start = 35;
                }

                if (end <= start) {
                    end = start + 1;
                }

                if (end > 36) {
                    end = 36;
                }

                break;
        }

        for (int i = start; i < end; i++) {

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
        return this.isItemJunk(stack.getItem(), false);
    }

    public boolean isItemJunk(Item item, boolean hotBarRefill) {
        if (hotBarRefill && this.dropMode.getValue().equals(Mode.Inventory)) {
            return false;
        }

        if (hotBarRefill && this.dropMode.getValue().equals(Mode.Custom) && this.customStart.getValue() > 8) {
            return false;
        }

        int id = item.shiftedIndex;

        if (id < 256) {
            return this.blockList.containsBlock(id);

        } else {
            return this.itemList.containsItem(id);
        }
    }

    public enum Mode {
        All,
        Hotbar,
        Inventory,
        Custom
    }
}
