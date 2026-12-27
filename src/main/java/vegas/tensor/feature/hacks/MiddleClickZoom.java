package vegas.tensor.feature.hacks;

import org.lwjgl.input.Mouse;
import vegas.tensor.backend.events.constant.SmoothCameraEvent;
import vegas.tensor.backend.events.variable.FOVModifierEvent;
import vegas.tensor.backend.events.variable.MouseEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.EventPriority;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.DoubleSetting;

/**
 * @author Hoosiers
 * @since 05-03-2026
 */

@Hack.Info(name = "MiddleClickZoom", category = Category.Render, description = "Zooms your view like Optifine when middle click is engaged.")
public final class MiddleClickZoom extends Hack {

    public final BooleanSetting smoothCamera = new BooleanSetting("Smooth Camera", true, "Enable to make camera movements smoother. Honestly I can't tell a difference.");
    public final DoubleSetting multiplier = new DoubleSetting("Multiplier", 0.30, 0.01, 0.60, 2, "None", "How much the camera should zoom in. Lower values = more zoom.");
    public final BooleanSetting scroll = new BooleanSetting("Scroll Zoom", false, "Allow for the scroll wheel to adjust the Multiplier setting.");
    public final DoubleSetting scrollSensitivity = new DoubleSetting("Scroll Sensitivity", 0.4, 0.1, 1.0, 1, "None", "How much scrolling should change the Multiplier.");

    private boolean isZoomed = false;

    @Override
    public void onEnable(boolean isNull) {
        this.isZoomed = false;
    }

    @Override
    public void onClientTick() {
        if (this.getMinecraft().gameSettings.thirdPersonView) {
            this.isZoomed = false;
            return;
        }

        this.isZoomed = Mouse.isButtonDown(2) && this.getMinecraft().currentScreen == null;
    }

    @SuppressWarnings("unused")
    private final EventAction<MouseEvent> mouseEventAction = this.addHackEventAction(new EventAction<>(MouseEvent.class, event -> {
        if (!this.isZoomed) {
            return;
        }

        if (event.dWheel == 0) {
            return;
        }

        if (!this.scroll.getValue()) {
            return;
        }

        double multiplier = this.multiplier.getValue() + ((this.scrollSensitivity.getValue() / 1000) * event.dWheel);
        this.multiplier.setValue(multiplier);
    }));

    @SuppressWarnings("unused")
    private final EventAction<FOVModifierEvent> fovModifierEventAction = this.addHackEventAction(new EventAction<>(FOVModifierEvent.class, EventPriority.Lowest, event -> {
        if (this.isZoomed) {
            float fov = (float) (event.FOV * this.multiplier.getValue());

            if (fov < 1) {
                fov = 1;
            }

            event.FOV = fov;
            event.cancel();
        }
    }));

    @SuppressWarnings("unused")
    private final EventAction<SmoothCameraEvent> smoothCameraEventAction = this.addHackEventAction(new EventAction<>(SmoothCameraEvent.class, event -> {
        if (this.smoothCamera.getValue() && this.isZoomed) {
            event.cancel();
        }
    }));
}
