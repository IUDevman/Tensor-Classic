package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.variable.FOVModifierEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

/**
 * @author Hoosiers
 * @since 03-18-2026
 */

@Hack.Info(name = "FOV", category = Category.Render, description = "Adjusts the client field of view (FOV)")
public final class FOV extends Hack {

    public final IntegerSetting value = new IntegerSetting("Value", 90, 30, 120, "Degrees", "What your field of view should be. Higher values means you see more around you.");

    @SuppressWarnings("unused")
    private final EventAction<FOVModifierEvent> fovModifierEventAction = this.addHackEventAction(new EventAction<>(FOVModifierEvent.class, event -> {

        event.FOV = this.value.getValue();
        event.cancel();
    }));
}
