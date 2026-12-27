package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.variable.WorldTimeEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.EventPriority;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.hack.render.Render3DHack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.EnumSetting;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

/**
 * @author Hoosiers
 * @since 12-12-2026
 */

@Hack.Info(name = "WorldTime", category = Category.Render, description = "Allows you to set a constant world time.")
public final class WorldTime extends Render3DHack {

    public final IntegerSetting time = new IntegerSetting("Time", 6000, 0, 24000, "Ticks", "The time to set constant. 6000 ticks is approximately 12:00pm and 18000 is approximately 12:00am.");
    public final BooleanSetting rotateTime = new BooleanSetting("Rotate Time", false, "Makes the time of day spin at a defined rate") {

        @Override
        public void setValue(Boolean value) {
            super.setValue(value);

            if (this.failsNullCheck()) {
                return;
            }

            WorldTime worldTime = this.getHackManager().getHack(WorldTime.class);

            if (worldTime != null && worldTime.isEnabled()) {
                worldTime.resetRotatedTime();
            }
        }
    };
    public final IntegerSetting rate = new IntegerSetting("Rotate Rate", 4000, 100, 18000, "Ticks Per Second", "How many ticks the world time will advance per second.");
    public final EnumSetting rotateRange = new EnumSetting("Rotate Range", RotateMode.Full, new String[]{
            "This is the range of times rotate will cover..",
            "Full® Rotates an entire Minecraft day.",
            "Stars® Rotates only the time when stars are visible."
    });

    private long rotatedTime = 0L;
    private long timeMS = System.currentTimeMillis();

    @Override
    public void onEnable(boolean isNull) {
        this.resetRotatedTime();
    }

    @Override
    public void onRender3D(float renderPartialTicks) {
        if (!this.rotateTime.getValue()) {
            return;
        }

        long diffMS = System.currentTimeMillis() - this.timeMS;

        this.timeMS = System.currentTimeMillis();

        double fraction = (double) diffMS / 1000;
        long diffTime = (long) (fraction * this.rate.getValue());

        long newRotatedTime = this.rotatedTime + diffTime;

        if (this.rotateRange.getValue().equals(RotateMode.Full)) {
            if (newRotatedTime > 24000) {
                newRotatedTime = newRotatedTime - 24000;
            }

        } else {
            if (newRotatedTime > 22000) {
                newRotatedTime = (newRotatedTime - 22000) + 14000;
            }
        }

        if (newRotatedTime > 24000) {
            newRotatedTime = 24000;
        } else if (newRotatedTime < 0) {
            newRotatedTime = 0;
        }

        this.rotatedTime = newRotatedTime;
    }

    @SuppressWarnings("unused")
    private final EventAction<WorldTimeEvent> worldTimeEventAction = this.addHackEventAction(new EventAction<>(WorldTimeEvent.class, EventPriority.Highest, event -> {
        if (event.isCancelled()) {
            return;
        }

        event.newTime = this.rotateTime.getValue() ? this.rotatedTime : this.time.getValue();
        event.cancel();
    }));

    public void resetRotatedTime() {
        this.timeMS = System.currentTimeMillis();
        this.rotatedTime = 0L;
    }

    public enum RotateMode {
        Full,
        Stars
    }
}
