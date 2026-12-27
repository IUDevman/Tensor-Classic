package vegas.tensor.misc.gui.imp.elements.settings;

import vegas.tensor.misc.gui.TensorGUI;
import vegas.tensor.misc.gui.imp.elements.ButtonSetting;
import vegas.tensor.misc.gui.imp.elements.HackElement;
import vegas.tensor.misc.gui.imp.elements.KeyPressElement;
import vegas.tensor.misc.gui.imp.elements.SettingElement;
import vegas.tensor.misc.gui.imp.elements.settings.buttons.*;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.setting.Setting;
import vegas.tensor.misc.imp.setting.settings.*;

import java.awt.*;

/**
 * @author Hoosiers
 * @since 05-04-2021
 */

public final class ButtonSettingElement extends SettingElement {

    private final Setting<?> setting;

    public final ButtonSetting button;

    private long triggerTime;
    private long timeToRunMS;

    public ButtonSettingElement(HackElement hackElement, Setting<?> setting, IntegerSetting x, IntegerSetting y, IntegerSetting scrollY, int posX, int posY) {
        super(hackElement, x, y, scrollY, posX, posY);
        this.setting = setting;

        if (this.setting instanceof StringSetting) {
            this.button = new StringSettingButton(hackElement.categoryElement.tensorGUI, hackElement.categoryElement.tensorGUI.clickGUI, (StringSetting) setting);
        } else if (this.setting instanceof BlockListSetting) {
            this.button = new BlockListSettingButton(hackElement.categoryElement.tensorGUI, hackElement.categoryElement.tensorGUI.clickGUI, hackElement, (BlockListSetting) setting);
        } else if (this.setting instanceof ItemListSetting) {
            this.button = new ItemListSettingButton(hackElement.categoryElement.tensorGUI, hackElement.categoryElement.tensorGUI.clickGUI, hackElement, (ItemListSetting) setting);
        } else if (this.setting instanceof EntityTypeListSetting) {
            this.button = new EntityTypeListSettingButton(hackElement.categoryElement.tensorGUI, hackElement.categoryElement.tensorGUI.clickGUI, hackElement, (EntityTypeListSetting) setting);
        } else if (this.setting instanceof WaypointListSetting) {
            this.button = new WaypointListSettingButton(hackElement.categoryElement.tensorGUI, hackElement.categoryElement.tensorGUI.clickGUI, hackElement, (WaypointListSetting) setting);
        } else if (this.setting instanceof GeneralButtonSetting) {
            GeneralButtonSetting generalButtonSetting = ((GeneralButtonSetting) this.setting);
            GeneralButtonSetting.ButtonType type = generalButtonSetting.getValue();

            if (type.equals(GeneralButtonSetting.ButtonType.ACCOUNTS)) {
                this.button = new AccountListSettingButton(hackElement.categoryElement.tensorGUI, hackElement.categoryElement.tensorGUI.clickGUI, hackElement, generalButtonSetting);

            } else if (type.equals(GeneralButtonSetting.ButtonType.CLICK_ACTION)) {
                this.button = new ActionSettingButton(generalButtonSetting);

            } else {
                this.button = new DummySettingButton();
            }

        } else if (this.setting instanceof PacketTypeListSetting) {
            this.button = new PacketTypeListSettingButton(hackElement.categoryElement.tensorGUI, hackElement.categoryElement.tensorGUI.clickGUI, hackElement, (PacketTypeListSetting) setting);
        } else if (this.setting instanceof SpammerListSetting) {
            this.button = new SpammerListSettingButton(hackElement.categoryElement.tensorGUI, hackElement.categoryElement.tensorGUI.clickGUI, hackElement, (SpammerListSetting) setting);
        } else {
            this.button = new DummySettingButton();
        }
    }

    @Override
    public Setting<?> getSetting() {
        return this.setting;
    }

    @Override
    public int getWidth() {
        return SettingElement.width;
    }

    @Override
    public int getHeight() {
        return 15;
    }

    @Override
    public int getPosX() {
        return this.getX().getValue() + this.getXPos();
    }

    @Override
    public int getPosY() {
        return this.getY().getValue() + this.getScrollY().getValue() + this.getYPos();
    }

    @Override
    public void render(TensorGUI tensorGUI, Color fillColor, Color selectedFillColor, Color outLineColor) {
        int color = fillColor.getRGB();

        if (this.triggerTime != 0) {
            long diff = System.currentTimeMillis() - this.triggerTime;

            this.timeToRunMS -= diff;

            if (this.timeToRunMS > 0) {
                this.triggerTime = System.currentTimeMillis();
                color = selectedFillColor.getRGB();

            } else {
                this.triggerTime = 0;
            }
        }

        int minX = this.getPosX();
        int minY = this.getPosY();
        int maxX = this.getPosX() + this.getWidth();
        int maxY = this.getPosY() + this.getHeight();
        int midX = this.getPosX() + (this.getWidth() / 2);

        this.startFlatGL(false);
        this.prepRectangle(color);

        this.genRectangleVertices(minX + 1, minY, maxX - 1, maxY);

        this.swapRectangleColor(outLineColor.getRGB());

        this.genRectangleVertices(minX, minY, minX + 1, maxY);
        this.genRectangleVertices(maxX - 1, minY, maxX, maxY);

        this.finishRectangle();
        this.finishFlatGL(false);

        String click = "Click";

        if (this.button instanceof DummySettingButton) {
            click = "N/A";
        }

        String text = ChatColor.YELLOW.text() + setting.getName() + "§r : (" + click + ")";

        if (tensorGUI.clickGUI.shouldRenderOnTheLeft()) {
            this.drawString(text, minX + 3, minY + 3, Color.WHITE.getRGB());

        } else {
            this.drawCenteredString(text, midX, minY + 3, Color.WHITE.getRGB());
        }
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.button != null) {
            this.button.setActive(true);

            if (this.button instanceof ActionSettingButton) {
                this.triggerTime = System.currentTimeMillis();
                this.timeToRunMS = 200;
            }
        }

        this.getHackElement().settingElements.forEach(settingElement -> {

            if (settingElement instanceof KeyPressElement) {

                KeyPressElement element = (KeyPressElement) settingElement;

                if (element.isSearching()) {
                    element.setSearching(false);
                }
            }
        });
    }
}