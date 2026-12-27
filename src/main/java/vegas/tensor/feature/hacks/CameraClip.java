package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.constant.CameraClipEvent;
import vegas.tensor.backend.events.variable.MouseEvent;
import vegas.tensor.backend.mixins.accessors.EntityRendererAccessor;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.DoubleSetting;

/**
 * @author Hoosiers
 * @since 04-12-2026
 */

@Hack.Info(name = "CameraClip", category = Category.Render, description = "Customize the third person camera behavior.")
public final class CameraClip extends Hack {

    public final BooleanSetting clipThroughWalls = new BooleanSetting("Clip Through Walls", true, "Allow the camera to render behind walls.");
    public final BooleanSetting distance = new BooleanSetting("Custom Distance", true, "Enable to be able to det the camera distance in the following setting.");
    public final DoubleSetting distanceValue = new DoubleSetting("Distance Length", 10.0, 1.0, 50.0, 1, "Blocks", "How far away the custom camera distance should be.");
    public final BooleanSetting scroll = new BooleanSetting("Scroll Distance", true, "Allows you to adjust the distance length by scrolling your mouse wheel. Must have Custom Distance enabled.");
    public final DoubleSetting scrollSensitivity = new DoubleSetting("Scroll Sensitivity", 0.4, 0.1, 1.0, 1, "None", "How fast should scrolling change the distance. Higher value = faster.");

    private final float defaultDistance = 4.0F;

    @Override
    public void onDisable(boolean isNull) {
        if (!isNull && ((EntityRendererAccessor) this.getMinecraft().entityRenderer).tensor_getCameraDistance() != this.defaultDistance) {
            ((EntityRendererAccessor) this.getMinecraft().entityRenderer).tensor_setCameraDistance(this.defaultDistance);
        }
    }

    @Override
    public void onClientTick() {
        if (!this.getMinecraft().gameSettings.thirdPersonView) {
            return;
        }

        if (this.distance.getValue()) {

            float newDistance = this.getNewDistance();

            if (((EntityRendererAccessor) this.getMinecraft().entityRenderer).tensor_getCameraDistance() != newDistance) {
                ((EntityRendererAccessor) this.getMinecraft().entityRenderer).tensor_setCameraDistance(newDistance);
            }
        } else if (((EntityRendererAccessor) this.getMinecraft().entityRenderer).tensor_getCameraDistance() != this.defaultDistance) {
            ((EntityRendererAccessor) this.getMinecraft().entityRenderer).tensor_setCameraDistance(defaultDistance);
        }
    }

    @SuppressWarnings("unused")
    private final EventAction<CameraClipEvent> cameraClipEventAction = this.addHackEventAction(new EventAction<>(CameraClipEvent.class, event -> {
        if (this.clipThroughWalls.getValue()) {
            event.cancel();
        }
    }));

    @SuppressWarnings("unused")
    private final EventAction<MouseEvent> mouseEventAction = this.addHackEventAction(new EventAction<>(MouseEvent.class, event -> {
        if (event.dWheel == 0) {
            return;
        }

        if (!this.scroll.getValue() || !this.distance.getValue()) {
            return;
        }

        if (!this.getMinecraft().gameSettings.thirdPersonView) {
            return;
        }

        double newDistance = this.distanceValue.getValue() + ((this.scrollSensitivity.getValue() / 100) * event.dWheel);
        this.distanceValue.setValue(newDistance);
    }));

    private float getNewDistance() {
        double distance = this.distanceValue.getValue();

        return (float) distance;
    }
}
