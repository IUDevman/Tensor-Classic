package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.constant.SocketInitEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.modifiers.cancellable.EventConstantCancellable;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;

/**
 * @author Hoosiers
 * @since 04-18-2026
 */

@Hack.Info(name = "TCPNoDelay", category = Category.Misc, description = "Turns off Nagle's algorithm. Probably retarded.")
public final class TCPNoDelay extends Hack {

    @Override
    public void onEnable(boolean isNull) {
        if (!isNull && this.isMultiplayer()) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + "TCPNoDelay: Relog to fully enable hack!");
        }
    }

    @Override
    public void onDisable(boolean isNull) {
        if (!isNull && this.isMultiplayer()) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + "TCPNoDelay: Relog to fully disable hack!");
        }
    }

    @SuppressWarnings("unused")
    private final EventAction<SocketInitEvent> socketInitEventAction = this.addHackEventAction(new EventAction<>(SocketInitEvent.class, EventConstantCancellable::cancel));
}
