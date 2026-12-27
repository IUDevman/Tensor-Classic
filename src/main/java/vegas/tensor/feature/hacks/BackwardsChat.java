package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.variable.ChatSentEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.EventPriority;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 03-24-2026
 */

@Hack.Info(name = "BackwardsChat", category = Category.Misc, description = "Funny hack that reverses any chats that you send.")
public final class BackwardsChat extends Hack {

    @SuppressWarnings("unused")
    private final EventAction<ChatSentEvent> chatSentEventAction = this.addHackEventAction(new EventAction<>(ChatSentEvent.class, EventPriority.Medium, event -> {
        if (event.isCancelled()) {
            return;
        }

        if (event.isEncrypted) {
            return;
        }

        String message = event.ARGS;

        if (!message.startsWith("/") && !message.startsWith(this.getHackManager().getHack(Commands.class).prefix.getValue())) {

            boolean greenText = false;

            if (message.startsWith(">") && message.length() > 1) {
                message = message.substring(1);
                greenText = true;
            }

            StringBuilder builder = new StringBuilder(message);

            event.ARGS = (greenText ? ">" : "") + builder.reverse();
        }
    }));
}
