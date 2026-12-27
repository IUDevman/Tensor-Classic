package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.variable.ChatSentEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.EventPriority;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 03-20-2026
 */

@Hack.Info(name = "GreenText", category = Category.Misc, description = "Puts a '>' in front of sent messages, making them appear green colored on many servers.")
public final class GreenText extends Hack {

    @SuppressWarnings("unused")
    private final EventAction<ChatSentEvent> chatSentEventAction = this.addHackEventAction(new EventAction<>(ChatSentEvent.class, EventPriority.Low, event -> {
        if (event.isCancelled()) {
            return;
        }

        if (event.isEncrypted) {
            return;
        }

        String message = event.ARGS;

        if (!message.startsWith(">") && !message.startsWith("/") && !message.startsWith(this.getHackManager().getHack(Commands.class).prefix.getValue())) {
            if (event.ARGS.length() + 1 > 100) {
                return;
            }

            event.ARGS = ">" + event.ARGS;
        }
    }));
}
