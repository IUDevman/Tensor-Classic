package vegas.tensor.misc.gui.imp.elements.settings;

import org.lwjgl.input.Keyboard;
import vegas.tensor.misc.gui.TensorGUI;
import vegas.tensor.misc.gui.imp.description.ColorHoveredOver;
import vegas.tensor.misc.gui.imp.elements.HackElement;
import vegas.tensor.misc.gui.imp.elements.KeyPressElement;
import vegas.tensor.misc.gui.imp.elements.SettingElement;
import vegas.tensor.misc.gui.imp.elements.settings.buttons.ColorSettingButton;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.setting.Setting;
import vegas.tensor.misc.imp.setting.settings.ColorNoAlphaSetting;
import vegas.tensor.misc.imp.setting.settings.ColorSetting;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

import java.awt.*;
import java.util.Arrays;

/**
 * @author Hoosiers
 * @since 05-04-2021
 */

public final class ColorSettingElement extends SettingElement implements KeyPressElement {

    public final ColorSetting colorSetting;
    public final ColorSettingButton colorButton;
    private boolean searchingR = false;
    private boolean searchingG = false;
    private boolean searchingB = false;
    private boolean searchingA = false;
    public boolean disabledAlpha = false;
    private String value = "";

    public ColorSettingElement(HackElement hackElement, ColorSetting colorSetting, IntegerSetting x, IntegerSetting y, IntegerSetting scrollY, int posX, int posY) {
        super(hackElement, x, y, scrollY, posX, posY);
        this.colorSetting = colorSetting;
        ColorSettingButton colorButton = new ColorSettingButton(hackElement.categoryElement.tensorGUI, hackElement.categoryElement.tensorGUI.clickGUI, hackElement, this);

        if (colorSetting instanceof ColorNoAlphaSetting) {
            this.disabledAlpha = true;
            colorButton.hasAlpha = false;
        }

        this.colorButton = colorButton;
    }

    @Override
    public Setting<?> getSetting() {
        return this.colorSetting;
    }

    @Override
    public boolean isSearching() {
        if (this.searchingR) {
            return true;
        } else if (this.searchingB) {
            return true;
        } else if (this.searchingG) {
            return true;
        } else {
            return this.searchingA;
        }
    }

    @Override
    public void setSearching(boolean searching) {
        if (!searching) {
            this.clearSearching();
        }
    }

    private void clearSearching() {
        this.searchingR = false;
        this.searchingG = false;
        this.searchingB = false;
        this.searchingA = false;
        this.value = "";
    }

    @Override
    public int getWidth() {
        return 204;
    }

    @Override
    public int getHeight() {
        return 75;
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
        int minX = this.getPosX();
        int minY = this.getPosY();
        int maxX = this.getPosX() + this.getWidth();
        int maxY = this.getPosY() + this.getHeight();
        int midX = this.getPosX() + (this.getWidth() / 2);

        this.startFlatGL(false);
        this.prepRectangle(this.colorSetting.getValueRainbow().getRGB());

        this.genRectangleVertices(minX + 1, minY, maxX - 1, maxY - 60);

        int prev = this.searchingR ? selectedFillColor.getRGB() : fillColor.getRGB();

        this.swapRectangleColor(prev);
        this.genRectangleVertices(minX + 1, minY + 15, maxX - 1, maxY - 45);

        int newG = this.searchingG ? selectedFillColor.getRGB() : fillColor.getRGB();

        if (newG != prev) {
            prev = newG;
            this.swapRectangleColor(prev);
        }

        this.genRectangleVertices(minX + 1, minY + 30, maxX - 1, maxY - 30);

        int newB = this.searchingB ? selectedFillColor.getRGB() : fillColor.getRGB();

        if (newB != prev) {
            prev = newB;
            this.swapRectangleColor(prev);
        }

        this.genRectangleVertices(minX + 1, minY + 45, maxX - 1, maxY - 15);

        int newA = this.searchingA ? selectedFillColor.getRGB() : fillColor.getRGB();

        if (newA != prev) {
            prev = newA;
            this.swapRectangleColor(prev);
        }

        this.genRectangleVertices(minX + 1, minY + 60, maxX - 1, maxY);

        this.swapRectangleColor(outLineColor.getRGB());

        this.genRectangleVertices(minX, minY, minX + 1, maxY);
        this.genRectangleVertices(maxX - 1, minY, maxX, maxY);

        this.finishRectangle();
        this.finishFlatGL(false);

        String name = this.colorSetting.getName() + " : (Click)";

        if (tensorGUI.clickGUI.shouldRenderOnTheLeft()) {
            this.drawString(name, minX + 3, minY + 3, (Color.WHITE.getRGB()));

            this.drawString("  > Red (0 -> 255) : " + ChatColor.LIGHT_GRAY.text() + (this.searchingR ? (this.value.equalsIgnoreCase("") ? "[...]" : this.value) : "[" + this.colorSetting.getValue().getRed() + "]"), minX + 3, minY + 18, Color.WHITE.getRGB());
            this.drawString("  > Green (0 -> 255) : " + ChatColor.LIGHT_GRAY.text() + (this.searchingG ? (this.value.equalsIgnoreCase("") ? "[...]" : this.value) : "[" + this.colorSetting.getValue().getGreen() + "]"), minX + 3, minY + 33, Color.WHITE.getRGB());
            this.drawString("  > Blue (0 -> 255) : " + ChatColor.LIGHT_GRAY.text() + (this.searchingB ? (this.value.equalsIgnoreCase("") ? "[...]" : this.value) : "[" + this.colorSetting.getValue().getBlue() + "]"), minX + 3, minY + 48, Color.WHITE.getRGB());
            this.drawString("  > Alpha (0 -> 255) : " + ChatColor.LIGHT_GRAY.text() + (this.disabledAlpha ? "[N/A]" : (this.searchingA ? (this.value.equalsIgnoreCase("") ? "[...]" : this.value) : "[" + this.colorSetting.getValue().getAlpha() + "]")), minX + 3, minY + 63, Color.WHITE.getRGB());

        } else {
            this.drawCenteredString(name, midX + 3, minY + 3, (Color.WHITE.getRGB()));

            this.drawCenteredString("  > Red (0 -> 255) : " + ChatColor.LIGHT_GRAY.text() + (this.searchingR ? (this.value.equalsIgnoreCase("") ? "[...]" : this.value) : "[" + this.colorSetting.getValue().getRed() + "]"), midX + 3, minY + 18, Color.WHITE.getRGB());
            this.drawCenteredString("  > Green (0 -> 255) : " + ChatColor.LIGHT_GRAY.text() + (this.searchingG ? (this.value.equalsIgnoreCase("") ? "[...]" : this.value) : "[" + this.colorSetting.getValue().getGreen() + "]"), midX + 3, minY + 33, Color.WHITE.getRGB());
            this.drawCenteredString("  > Blue (0 -> 255) : " + ChatColor.LIGHT_GRAY.text() + (this.searchingB ? (this.value.equalsIgnoreCase("") ? "[...]" : this.value) : "[" + this.colorSetting.getValue().getBlue() + "]"), midX + 3, minY + 48, Color.WHITE.getRGB());
            this.drawCenteredString("  > Alpha (0 -> 255) : " + ChatColor.LIGHT_GRAY.text() + (this.disabledAlpha ? "[N/A]" : (this.searchingA ? (this.value.equalsIgnoreCase("") ? "[...]" : this.value) : "[" + this.colorSetting.getValue().getAlpha() + "]")), midX + 3, minY + 63, Color.WHITE.getRGB());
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

        if (mouseY > getPosY() && mouseY <= getPosY() + 15) {
            this.colorButton.setActive(true);
            this.clearSearching();
        } else if (mouseY > getPosY() + 15 && mouseY <= getPosY() + 30) {
            this.searchingR = !this.searchingR;
            this.searchingG = false;
            this.searchingB = false;
            this.searchingA = false;
            this.value = "";
        } else if (mouseY > getPosY() + 30 && mouseY <= getPosY() + 45) {
            this.searchingR = false;
            this.searchingG = !this.searchingG;
            this.searchingB = false;
            this.searchingA = false;
            this.value = "";
        } else if (mouseY > getPosY() + 45 && mouseY <= getPosY() + 60) {
            this.searchingR = false;
            this.searchingG = false;
            this.searchingB = !this.searchingB;
            this.searchingA = false;
            this.value = "";
        } else if (mouseY > getPosY() + 60 && mouseY <= getPosY() + 75) {
            this.searchingR = false;
            this.searchingG = false;
            this.searchingB = false;

            if (!this.disabledAlpha) {
                this.searchingA = !this.searchingA;
            }

            this.value = "";
        } else {
            this.clearSearching();
        }
    }

    @Override
    public void onKeyPressed(char letter, int key) {
        if (!this.searchingR && !this.searchingG && !this.searchingB && !this.searchingA) return;

        if (key == Keyboard.KEY_DELETE || key == Keyboard.KEY_ESCAPE) {
            this.clearSearching();
            return;
        }

        if (key == Keyboard.KEY_RETURN) {

            if (this.value.equals("")) {
                this.clearSearching();
                return;
            }

            int value1 = Integer.parseInt(this.value);

            if (value1 > 255) value1 = 255;
            else if (value1 < 0) value1 = 0;

            this.setValue(value1);

            this.value = "";
            this.clearSearching();
        }

        if (Arrays.stream(this.acceptedKeys()).noneMatch(value -> value == key)) {
            return;
        }

        if (key == Keyboard.KEY_BACK) {
            if (this.value.length() < 1) return;
            this.value = this.value.substring(0, this.value.length() - 1);
            return;
        }

        if (this.value.length() >= 3) {
            return;
        }

        this.value += Keyboard.getKeyName(key);
    }

    private void setValue(int value) {
        Color oldColor = this.colorSetting.getValue();

        if (this.searchingR) {
            this.colorSetting.setValue(new Color(value, oldColor.getGreen(), oldColor.getBlue(), oldColor.getAlpha()));
        } else if (this.searchingG) {
            this.colorSetting.setValue(new Color(oldColor.getRed(), value, oldColor.getBlue(), oldColor.getAlpha()));
        } else if (this.searchingB) {
            this.colorSetting.setValue(new Color(oldColor.getRed(), oldColor.getGreen(), value, oldColor.getAlpha()));
        } else if (this.searchingA && !this.disabledAlpha) {
            this.colorSetting.setValue(new Color(oldColor.getRed(), oldColor.getGreen(), oldColor.getBlue(), value));
        }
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
                Keyboard.KEY_BACK
        };
    }

    public ColorHoveredOver getHoveredComponent(int mouseY) {
        int diffY = mouseY - this.getPosY();

        if (diffY <= 75 && diffY > 60) {
            return ColorHoveredOver.ALPHA;

        } else if (diffY <= 60 && diffY > 45) {
            return ColorHoveredOver.BLUE;

        } else if (diffY <= 45 && diffY > 30) {
            return ColorHoveredOver.GREEN;

        } else if (diffY <= 30 && diffY > 15) {
            return ColorHoveredOver.RED;

        } else {
            return ColorHoveredOver.TITLE;
        }
    }
}