package vegas.tensor.misc.gui.imp;

import vegas.tensor.misc.gui.TensorGUI;
import vegas.tensor.misc.imp.render.Render2D;

import java.awt.*;

/**
 * @author Hoosiers
 * @since 05-03-2021
 */

public interface Element extends Render2D {

    int getWidth();

    int getHeight();

    int getPosX();

    int getPosY();

    void render(TensorGUI tensorGUI, Color fillColor, Color selectedFillColor, Color outLineColor);

    void onClick(double mouseX, double mouseY);
}
