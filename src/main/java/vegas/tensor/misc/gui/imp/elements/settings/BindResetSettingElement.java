package vegas.tensor.misc.gui.imp.elements.settings;

import org.lwjgl.input.Keyboard;
import vegas.tensor.misc.gui.TensorGUI;
import vegas.tensor.misc.gui.imp.elements.HackElement;
import vegas.tensor.misc.gui.imp.elements.KeyPressElement;
import vegas.tensor.misc.gui.imp.elements.SettingElement;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.Setting;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

import java.awt.*;

/**
 * @author Hoosiers
 * @since 05-11-2021
 */

public final class BindResetSettingElement extends SettingElement implements KeyPressElement {

    private final Hack hack;
    private boolean searching = false;

    public BindResetSettingElement(HackElement hackElement, Hack hack, IntegerSetting x, IntegerSetting y, IntegerSetting scrollY, int posX, int posY) {
        super(hackElement, x, y, scrollY, posX, posY);

        this.hack = hack;
    }

    @Override
    public boolean isSearching() {
        return this.searching;
    }

    @Override
    public void setSearching(boolean searching) {
        this.searching = searching;
    }

    @Override
    public int getWidth() {
        return SettingElement.width;
    }

    @Override
    public int getHeight() {
        return 30;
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
        this.prepRectangle(fillColor.getRGB());

        this.genRectangleVertices(minX + 1, minY + 1, maxX - 1, maxY);

        this.swapRectangleColor(outLineColor.getRGB());

        this.genRectangleVertices(minX, minY + 1, minX + 1, maxY);
        this.genRectangleVertices(maxX - 1, minY + 1, maxX, maxY);
        this.genRectangleVertices(minX, minY, maxX, minY + 1);

        this.finishRectangle();
        this.finishFlatGL(false);

        String text = "Keybind : " + ChatColor.LIGHT_GRAY.text() + (this.isSearching() ? "[...]" : "[" + Keyboard.getKeyName(hack.BIND) + "]");

        if (tensorGUI.clickGUI.shouldRenderOnTheLeft()) {
            this.drawString(text, minX + 3, minY + 3, Color.YELLOW.getRGB());
            this.drawString(ChatColor.LIGHT_GRAY.text() + "Reset", minX + 3, minY + 18, Color.WHITE.getRGB());

        } else {
            this.drawCenteredString(text, midX, minY + 3, Color.YELLOW.getRGB());
            this.drawCenteredString(ChatColor.LIGHT_GRAY.text() + "Reset", midX, minY + 18, Color.WHITE.getRGB());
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

        if (mouseY > this.getPosY() + 15) {
            if (this.isSearching()) {
                this.setSearching(false);
            }

            this.hack.reset(true);

            this.hack.getSettings().forEach(Setting::reset);
            return;
        }

        this.setSearching(!this.isSearching());
    }

    @Override
    public void onKeyPressed(char letter, int key) {
        if (!isSearching()) {
            return;
        }

        if (key == Keyboard.KEY_DELETE) {
            this.hack.BIND = Keyboard.KEY_NONE;
            this.setSearching(false);
            return;
        }

        if (key != Keyboard.KEY_ESCAPE && key != Keyboard.KEY_RETURN) {
            this.hack.BIND = key;
        }

        this.setSearching(false);
    }
}