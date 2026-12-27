package vegas.tensor.misc.gui.imp.elements;

import vegas.tensor.feature.hacks.ClickGUI;
import vegas.tensor.misc.gui.TensorGUI;
import vegas.tensor.misc.gui.imp.Element;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

import java.awt.*;

/**
 * @author Hoosiers
 * @since 03-21-2026
 */

public final class PropertyElement implements Element {

    private final HackElement hackElement;
    private final Hack hack;
    private final IntegerSetting x;
    private final IntegerSetting y;
    private final IntegerSetting scrollY;
    private final int posX;
    private final int posY;

    public PropertyElement(HackElement hackElement, Hack hack, IntegerSetting x, IntegerSetting y, IntegerSetting scrollY, int posX, int posY) {
        this.hackElement = hackElement;
        this.hack = hack;
        this.x = x;
        this.y = y;
        this.scrollY = scrollY;
        this.posX = posX;
        this.posY = posY;
    }

    @Override
    public int getWidth() {
        return SettingElement.width;
    }

    @Override
    public int getHeight() {
        return 45;
    }

    @Override
    public int getPosX() {
        return this.x.getValue() + this.posX;
    }

    @Override
    public int getPosY() {
        return this.y.getValue() + this.scrollY.getValue() + this.posY;
    }

    @Override
    public void render(TensorGUI tensorGUI, Color fillColor, Color selectedFillColor, Color outLineColor) {
        int minX = this.getPosX();
        int minY = this.getPosY();
        int maxX = this.getPosX() + this.getWidth();
        int maxY = this.getPosY() + this.getHeight() - 1;
        int midX = this.getPosX() + (this.getWidth() / 2);

        this.startFlatGL(false);
        this.prepRectangle(fillColor.getRGB());

        this.genRectangleVertices(minX + 1, minY + 1, maxX - 1, maxY - 1);

        this.swapRectangleColor(outLineColor.getRGB());

        this.genRectangleVertices(minX, minY + 1, minX + 1, maxY - 1);
        this.genRectangleVertices(maxX - 1, minY + 1, maxX, maxY - 1);
        this.genRectangleVertices(minX, minY, maxX, minY + 1);
        this.genRectangleVertices(minX, maxY - 1, maxX, maxY + 1);

        this.finishRectangle();
        this.finishFlatGL(false);

        this.drawCenteredString("Enabled", midX, minY + 3, this.hack.isEnabled() ? Color.GREEN.getRGB() : Color.RED.getRGB());
        this.drawCenteredString("Drawn", midX, minY + 18, this.hack.DRAWN ? Color.GREEN.getRGB() : Color.RED.getRGB());
        this.drawCenteredString("Messages", midX, minY + 33, this.hack.MESSAGES ? Color.GREEN.getRGB() : Color.RED.getRGB());
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        this.hackElement.settingElements.forEach(settingElement -> {

            if (settingElement instanceof KeyPressElement) {

                KeyPressElement element = (KeyPressElement) settingElement;

                if (element.isSearching()) {
                    element.setSearching(false);
                }
            }
        });

        //Jank I know
        if (mouseY > this.getPosY() && mouseY < this.getPosY() + 15 && !(hack instanceof ClickGUI)) {
            hack.toggle();
        } else if (mouseY > this.getPosY() + 15 && mouseY < this.getPosY() + 30) {
            hack.DRAWN = !hack.DRAWN;
        } else if (mouseY > this.getPosY() + 30 && mouseY < this.getPosY() + 45) {
            hack.MESSAGES = !hack.MESSAGES;
        }
    }
}
