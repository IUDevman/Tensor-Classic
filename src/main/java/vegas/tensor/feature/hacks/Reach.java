package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.variable.ReachDistanceEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.DoubleSetting;

/**
 * @author Hoosiers
 * @since 12-26-2026
 */

@Hack.Info(name = "Reach", category = Category.Combat, description = "Extends the distance you can attack entities and place blocks.")
public final class Reach extends Hack {

    //Thanks YawningCheese for looking this up for me... Max reach distance server side is 6 blocks.
    public final DoubleSetting distance = new DoubleSetting("Distance", 5.5, 4.0, 8.0, 1, "Blocks", "This is how far you can reach.");

    @SuppressWarnings("unused")
    private final EventAction<ReachDistanceEvent> reachDistanceEventAction = this.addHackEventAction(new EventAction<>(ReachDistanceEvent.class, event -> {
        event.newDistance = this.distance.getValue();
        event.cancel();
    }));
}
