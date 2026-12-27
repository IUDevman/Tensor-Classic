package vegas.tensor.misc.gui.imp.elements.settings;

import org.lwjgl.input.Keyboard;
import vegas.tensor.misc.gui.TensorGUI;
import vegas.tensor.misc.gui.imp.elements.HackElement;
import vegas.tensor.misc.gui.imp.elements.KeyPressElement;
import vegas.tensor.misc.gui.imp.elements.SettingElement;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.setting.Setting;
import vegas.tensor.misc.imp.setting.settings.DoubleSetting;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

import java.awt.*;
import java.util.Arrays;

/**
 * @author Hoosiers
 * @since 05-04-2021
 */

public final class DoubleSettingElement extends SettingElement implements KeyPressElement {

    private final DoubleSetting doubleSetting;
    private boolean searching = false;
    private String value = "";

    public DoubleSettingElement(HackElement hackElement, DoubleSetting doubleSetting, IntegerSetting x, IntegerSetting y, IntegerSetting scrollY, int posX, int posY) {
        super(hackElement, x, y, scrollY, posX, posY);
        this.doubleSetting = doubleSetting;
    }

    @Override
    public Setting<?> getSetting() {
        return this.doubleSetting;
    }

    public boolean isSearching() {
        return this.searching;
    }

    public void setSearching(boolean searching) {
        this.searching = searching;
        this.value = "";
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
        return getX().getValue().intValue() + getXPos();
    }

    @Override
    public int getPosY() {
        return getY().getValue().intValue() + getScrollY().getValue().intValue() + getYPos();
    }

    @Override
    public void render(TensorGUI tensorGUI, Color fillColor, Color selectedFillColor, Color outLineColor) {
        int minX = this.getPosX();
        int minY = this.getPosY();
        int maxX = this.getPosX() + this.getWidth();
        int maxY = this.getPosY() + this.getHeight();
        int midX = this.getPosX() + (this.getWidth() / 2);

        this.startFlatGL(false);
        this.prepRectangle(this.isSearching() ? selectedFillColor.getRGB() : fillColor.getRGB());

        this.genRectangleVertices(minX + 1, minY, maxX - 1, maxY);

        this.swapRectangleColor(outLineColor.getRGB());

        this.genRectangleVertices(minX, minY, minX + 1, maxY);
        this.genRectangleVertices(maxX - 1, minY, maxX, maxY);

        this.finishRectangle();
        this.finishFlatGL(false);

        String text = this.doubleSetting.getName() + " (" + this.doubleSetting.getFormattedFromValue(this.doubleSetting.getMin()) + " -> " + this.doubleSetting.getFormattedFromValue(this.doubleSetting.getMax()) + ") : " + ChatColor.LIGHT_GRAY.text() + (this.isSearching() ? (this.value.equalsIgnoreCase("") ? "..." : this.value) : this.doubleSetting.getValueString(false));

        if (tensorGUI.clickGUI.shouldRenderOnTheLeft()) {
            this.drawString(text, minX + 3, minY + 3, Color.WHITE.getRGB());

        } else {
            this.drawCenteredString(text, midX, minY + 3, Color.WHITE.getRGB());
        }
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        this.getHackElement().settingElements.forEach(settingElement -> {

            if (settingElement != this && settingElement instanceof KeyPressElement) {

                KeyPressElement element = (KeyPressElement) settingElement;

                if (element.isSearching()) {
                    element.setSearching(false);
                }
            }
        });

        this.setSearching(!this.isSearching());
    }

    @Override
    public void onKeyPressed(char letter, int key) {
        if (!this.isSearching()) {
            return;
        }

        if (key == Keyboard.KEY_DELETE || key == Keyboard.KEY_ESCAPE) {
            this.setSearching(false);
            return;
        }

        if (key == Keyboard.KEY_RETURN) {

            if (this.value.equals("")) {
                setSearching(false);
                return;
            }

            try {
                this.doubleSetting.setValueFromString(this.value);

                this.value = "";
                this.setSearching(false);

            } catch (Exception ignored) {
                this.value = "";
                this.setSearching(false);
                return;
            }
        }

        if (Arrays.stream(this.acceptedKeys()).noneMatch(value -> value == key)) {
            return;
        }

        if (key == Keyboard.KEY_BACK) {
            if (this.value.length() < 1) return;
            this.value = this.value.substring(0, this.value.length() - 1);
            return;
        }

        if (this.value.length() >= this.doubleSetting.getFormattedFromValue(this.doubleSetting.getMax()).length()) {
            return;
        }

        String name = Keyboard.getKeyName(key);

        if (name.equalsIgnoreCase("PERIOD")) {
            name = ".";
        } else if (name.equalsIgnoreCase("MINUS")) {
            name = "-";
        }

        this.value += name;
    }

    private int[] acceptedKeys() {
        return new int[]{
                Keyboard.KEY_0,
                Keyboard.KEY_1,
                Keyboard.KEY_2,
                Keyboard.KEY_3,
                Keyboard.KEY_4,
                Keyboard.KEY_5,
                Keyboard.KEY_6,
                Keyboard.KEY_7,
                Keyboard.KEY_8,
                Keyboard.KEY_9,
                Keyboard.KEY_PERIOD,
                Keyboard.KEY_MINUS,
                Keyboard.KEY_BACK
        };
    }
}