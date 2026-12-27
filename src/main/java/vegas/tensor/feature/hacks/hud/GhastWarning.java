package vegas.tensor.feature.hacks.hud;

import net.minecraft.src.EntityFireball;
import vegas.tensor.backend.events.constant.ChangeWorldEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.hack.render.HUDObject;
import vegas.tensor.misc.imp.hack.render.RenderOrder;
import vegas.tensor.misc.imp.setting.settings.ColorNoAlphaSetting;
import vegas.tensor.misc.imp.setting.settings.DoubleSetting;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

import java.awt.*;

/**
 * @author Hoosiers
 * @since 06-14-2026
 */

@Hack.Info(name = "GhastWarning", category = Category.HUD, description = "Displays a warning whenever a fireball has been shot by a Ghast.")
public final class GhastWarning extends Hack implements HUDObject {

    @Override
    public RenderOrder getRenderOrder() {
        return RenderOrder.HUD_Text;
    }

    public final IntegerSetting x = new IntegerSetting("X", 100, 0, this.getMaxX(), "None", "Where the HUD object should begin rendering on the screen X axis.");
    public final IntegerSetting y = new IntegerSetting("Y", 0, 0, this.getMaxY(), "None", "Where the HUD object should begin rendering on the screen Y axis.");
    public final DoubleSetting scale = new DoubleSetting("Scale", 1.0, 0.5, 3.0, 1, "None", "How big the HUD object should be.");
    public final ColorNoAlphaSetting color = new ColorNoAlphaSetting("Color", new Color(255, 0, 0, 255), "Sets the color of the warning text.");

    @Override
    public IntegerSetting getMinX() {
        return this.x;
    }

    @Override
    public IntegerSetting getMinY() {
        return this.y;
    }

    @Override
    public DoubleSetting getScale() {
        return this.scale;
    }

    @Override
    public int getWidth() {
        return this.stringWidth("Ghast fireball incoming!");
    }

    @Override
    public int getHeight() {
        return 12;
    }

    @Override
    public int getWidthScaled() {
        return (int) (this.getWidth() * this.scale.getValue());
    }

    @Override
    public int getHeightScaled() {
        return (int) (this.getHeight() * this.scale.getValue());
    }

    private boolean hasFireBall = false;

    @Override
    public void onEnable(boolean isNull) {
        this.hasFireBall = false;
    }

    @Override
    public void onClientTick() {
        if (!this.isNetherNullSafe()) {
            this.hasFireBall = false;
            return;
        }

        this.hasFireBall = this.getFilteredLoadedEntities().stream().filter(entity -> entity instanceof EntityFireball).findFirst().orElse(null) != null;
    }

    @Override
    public void render() {
        if (!this.hasFireBall) {
            return;
        }

        this.prepareScale();

        this.drawString("Ghast fireball incoming!", 1, 1, this.color.getValueRainbow().getRGB());

        this.finishScale();
    }

    @SuppressWarnings("unused")
    EventAction<ChangeWorldEvent> changeWorldEventAction = this.addHackEventAction(new EventAction<>(ChangeWorldEvent.class, event -> this.hasFireBall = false));
}
