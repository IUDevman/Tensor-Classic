package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.constant.WeatherEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.modifiers.cancellable.EventConstantCancellable;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 03-20-2026
 */

@Hack.Info(name = "NoWeather", category = Category.Render, description = "Prevents weather rendering. Still does lightning.")
public final class NoWeather extends Hack {

    @SuppressWarnings("unused")
    private final EventAction<WeatherEvent> weatherEventAction = this.addHackEventAction(new EventAction<>(WeatherEvent.class, EventConstantCancellable::cancel));
}
