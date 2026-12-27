package vegas.tensor.misc.gui.imp.elements.settings.buttons.object.objects;

import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import vegas.tensor.misc.gui.TensorGUI;
import vegas.tensor.misc.gui.imp.elements.settings.buttons.ItemListSettingButton;
import vegas.tensor.misc.gui.imp.elements.settings.buttons.object.ButtonSettingObject;
import vegas.tensor.misc.imp.render.Render2D;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

import java.awt.*;

/**
 * @author Hoosiers
 * @since 03-28-2026
 */

public final class ItemIDSettingObject implements ButtonSettingObject, Render2D {

    public static final int DUMMY_ID = -1;

    public final int itemID;
    private final ItemListSettingButton button;
    private final IntegerSetting x;
    private final IntegerSetting y;
    private final IntegerSetting scrollY;
    private final int offSetX;
    private final int offSetY;

    private boolean hovered = false;

    public ItemIDSettingObject(int tensorID, ItemListSettingButton button, IntegerSetting x, IntegerSetting y, IntegerSetting scrollY, int offsetX, int offsetY, int row, int column) {
        this.itemID = tensorID;
        this.button = button;
        this.x = x;
        this.y = y;
        this.scrollY = scrollY;

        this.offSetX = ((row - 1) * this.getWidth()) + offsetX;
        this.offSetY = (column * this.getWidth()) + offsetY;
    }

    @Override
    public int getWidth() {
        return 42;
    }

    @Override
    public int getHeight() {
        return 42;
    }

    @Override
    public int getPosX() {
        return this.x.getValue() + this.offSetX;
    }

    @Override
    public int getPosY() {
        return this.y.getValue() + this.scrollY.getValue() + this.offSetY;
    }

    @Override
    public void render(TensorGUI tensorGUI, Color fillColor, Color selectedFillColor, Color outLineColor) {
        if (this.hovered) {
            fillColor = selectedFillColor;
            outLineColor = outLineColor.darker();
        }

        this.drawRectangle(this.getPosX(), this.getPosY(), this.getPosX() + this.getWidth(), this.getPosY() + this.getHeight(), this.isEnabled() ? outLineColor.getRGB() : fillColor.getRGB());

        if (this.itemID == DUMMY_ID) {
            return;
        }

        if (this.itemID >= Item.itemsList.length) {
            return;
        }

        Item item = Item.itemsList[this.itemID];

        if (item != null) {

            ItemStack itemStack = new ItemStack(Item.itemsList[this.itemID]);

            this.startItemGL();

            try {
                this.renderItem(itemStack, this.getPosX() + 1, this.getPosY() + 11, 3, 2, 2D, 0.25D);

            } catch (Exception ignored) {
            }

            this.finishItemGL();
        }

        this.drawString(String.valueOf(this.itemID), this.getPosX() + 2, this.getPosY() + 2, Color.WHITE.getRGB());
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.itemID == DUMMY_ID) {
            return;
        }

        if (this.isEnabled()) {
            this.button.itemListSetting.removeItem(itemID);
        } else {
            this.button.itemListSetting.addItem(itemID);
        }
    }

    @Override
    public void onHovered(int mouseX, int mouseY) {
        if (this.isHovered(this.getPosX(), this.getPosY(), this.getPosX() + this.getWidth(), this.getPosY() + this.getHeight(), mouseX, mouseY) && !this.hovered) {
            if (this.itemID != DUMMY_ID) {
                this.hovered = true;
            }

            this.button.resetHover(this);
        }
    }

    @Override
    public boolean hovered() {
        return this.hovered;
    }

    @Override
    public void setHovered(boolean hovered) {
        this.hovered = hovered;
    }

    private boolean isEnabled() {
        return this.button.itemListSetting.containsItem(itemID);
    }
}
