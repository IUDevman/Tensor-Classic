package vegas.tensor.feature.hacks;

import vegas.tensor.feature.managers.RotationManager;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.EnumSetting;

/**
 * @author Hoosiers
 * @since 04-22-2026
 */

@Hack.Info(name = "Rotations", category = Category.Client, enabled = true, description = "Global setting for how rotations are handled by the client.")
public final class Rotations extends Hack {

    public final EnumSetting mode = new EnumSetting("Mode", Mode.Packet, new String[]{
            "This defines global rotation type.",
            "Packet® Recommended. Sends a packet for every rotation change by the client.",
            "Intercept® Intercepts rotation packets and sets their rotation to where the client is rotating to.",
            "Client® Manually sets the client rotation including the camera."
    }) {

        @Override
        public void setValue(Enum<?> value) {
            super.setValue(value);

            if (this.failsNullCheck()) {
                return;
            }

            Rotations rotations = this.getHackManager().getHack(Rotations.class);

            if (rotations != null && rotations.isEnabled()) {
                rotations.updateRotation((Mode) value);
            }
        }
    };

    @Override
    public void onEnable(boolean isNull) {
        this.updateRotation((Mode) this.mode.getValue());
    }

    @Override
    public void onDisable(boolean isNull) {
        this.updateRotation(null);
    }

    public void updateRotation(Mode mode) {
        if (mode == null) {
            this.getRotationManager().setRotationMode(RotationManager.Mode.None);
            return;
        }

        switch (mode) {
            case Packet:
                this.getRotationManager().setRotationMode(RotationManager.Mode.Packet);
                break;
            case Intercept:
                this.getRotationManager().setRotationMode(RotationManager.Mode.Intercept);
                break;
            case Client:
                this.getRotationManager().setRotationMode(RotationManager.Mode.Client);
                break;
        }
    }

    public enum Mode {
        Packet,
        Intercept,
        Client
    }
}
