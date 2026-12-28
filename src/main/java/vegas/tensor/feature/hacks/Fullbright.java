package vegas.tensor.feature.hacks;

import org.lwjgl.input.Keyboard;
import vegas.tensor.backend.events.constant.ChangeWorldEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.EventPriority;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.DoubleSetting;

/**
 * @author Hoosiers
 * @since 03-20-2026
 */

@Hack.Info(name = "Fullbright", category = Category.Render, bind = Keyboard.KEY_B, description = "Makes the world bright.")
public final class Fullbright extends Hack {

    public final DoubleSetting minBrightness = new DoubleSetting("Min Brightness", 1.00D, 0.01D, 1.00D, 2, "None", "This sets the minimum brightness for the world.") {

        @Override
        public void setValue(Double VALUE) {
            super.setValue(VALUE);

            if (!this.failsNullCheck() && !this.isXrayEnabled()) {
                Fullbright fullbright = this.getHackManager().getHack(Fullbright.class);

                if (fullbright != null && fullbright.isEnabled() && !fullbright.ugandaMode.getValue()) {
                    this.resetLightMap();

                    double newMin = this.getValue();

                    this.fillLightMap(false, (float) newMin);
                    this.resetWorld();
                }
            }
        }
    };
    public final BooleanSetting ugandaMode = new BooleanSetting("Uganda Mode", false, "Turn your world from Sweden to Africa.") {

        @Override
        public void setValue(Boolean VALUE) {
            boolean prevValue = this.getValue();

            super.setValue(VALUE);

            if (!this.failsNullCheck() && !this.isXrayEnabled()) {
                Fullbright fullbright = this.getHackManager().getHack(Fullbright.class);

                if (fullbright != null && fullbright.isEnabled()) {
                    double newMin = fullbright.minBrightness.getValue();

                    if (prevValue && newMin != 1D) {
                        this.resetLightMap();
                    }

                    fullbright.fillLightMap(VALUE, VALUE ? 1F : (float) newMin);
                    this.resetWorld();
                }
            }
        }
    };

    private boolean shouldTriggerLightMapUpdate = false;

    @Override
    public void onEnable(boolean isNull) {
        if (!isNull && !this.isXrayEnabled()) {
            double minVal = this.minBrightness.getValue();
            this.fillLightMap(this.ugandaMode.getValue(), this.ugandaMode.getValue() ? 1F : (float) minVal);
            this.resetWorld();
            return;
        }

        this.shouldTriggerLightMapUpdate = true;
    }

    @Override
    public void onDisable(boolean isNull) {
        if (!isNull && !this.isXrayEnabled()) {
            this.resetLightMap();
            this.resetWorld();
        }

        this.shouldTriggerLightMapUpdate = false;
    }

    @Override
    public void onClientTick() {
        if (this.shouldTriggerLightMapUpdate && !this.isXrayEnabled()) {
            double minVal = this.minBrightness.getValue();
            this.fillLightMap(this.ugandaMode.getValue(), this.ugandaMode.getValue() ? 1F : (float) minVal);
            this.shouldTriggerLightMapUpdate = false;
        }
    }

    @SuppressWarnings("unused")
    private final EventAction<ChangeWorldEvent> changeWorldEventAction = this.addHackEventAction(new EventAction<>(ChangeWorldEvent.class, EventPriority.Highest, event -> {
        if (!this.isXrayEnabled()) {
            double minVal = this.minBrightness.getValue();
            this.fillLightMap(this.ugandaMode.getValue(), this.ugandaMode.getValue() ? 1F : (float) minVal);
            this.resetWorld();
        }
    }));

    public void fillFBLightMap() {
        double minVal = this.minBrightness.getValue();

        if (minVal != 1F && !this.ugandaMode.getValue()) {
            this.resetLightMap();
        }

        this.fillLightMap(this.ugandaMode.getValue(), this.ugandaMode.getValue() ? 1F : (float) minVal);
    }
}
