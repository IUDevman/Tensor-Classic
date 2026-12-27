package vegas.tensor.feature.hacks;

import net.minecraft.src.Packet3Chat;
import vegas.tensor.backend.events.variable.ChatReceivedEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;
import vegas.tensor.misc.imp.setting.settings.StringSetting;

/**
 * @author Hoosiers
 * @since 03-21-2026
 */

@Hack.Info(name = "Greeter", category = Category.Misc, description = "Sends a cheeky welcome and goodbye message for players on your server.")
public final class Greeter extends Hack {

    public final BooleanSetting stopForSpammer = new BooleanSetting("Pause For Spammer", true, "Prevents greeter messages from being sent if the spammer is sending.");
    public final IntegerSetting delay = new IntegerSetting("Tick Delay", 20, 0, 100, "Ticks", "The amount of time between sending messages. Lower values may get you kicked for spamming.");
    public final BooleanSetting greenText = new BooleanSetting("Greentext", true, "Adds a '>' before greeter messages, making them green on most servers.");
    public final BooleanSetting join = new BooleanSetting("Join", true, "Send a message when players join the server.");
    public final StringSetting joinMessage = new StringSetting("Join Message", "Welcome {name} to the server! Hope you have a good time! ;)", "Message sent when a player joins the game.");
    public final BooleanSetting leave = new BooleanSetting("Leave", true, "Send a message when players leave the server.");
    public final StringSetting leaveMessage = new StringSetting("Leave Message", "Goodbye {name} from the server! Sorry to see you go! ;C", "Message sent when a player leaves the game.");

    private int messageDelay = 0;

    @Override
    public void onEnable(boolean nullCheck) {
        this.messageDelay = this.delay.getValue();
    }

    @Override
    public void onClientTick() {
        this.messageDelay++;
    }

    @SuppressWarnings("unused")
    private final EventAction<ChatReceivedEvent> chatReceivedEventAction = this.addHackEventAction(new EventAction<>(ChatReceivedEvent.class, event -> {
        if (this.shouldStopForSpammer()) {
            return;
        }

        String message = event.message;

        if (message == null) {
            return;
        }

        Type messageType = this.getType(message.toLowerCase());

        if (messageType == Type.None) {
            return;
        }

        String[] split = message.split(" ");

        if (split.length < 1) {
            return;
        }

        String playerName = split[0];

        if (playerName.startsWith("§")) {
            playerName = playerName.substring(2);
        }

        if (playerName.equalsIgnoreCase(this.getPlayer().username)) {
            return;
        }

        if (this.messageDelay >= this.delay.getValue()) {
            String greeter = (this.greenText.getValue() ? ">" : "");

            if (messageType == Type.Join && this.join.getValue()) {
                greeter += this.joinMessage.getValue().replace("{name}", playerName);

            } else if (messageType == Type.Leave && this.leave.getValue()) {
                greeter += this.leaveMessage.getValue().replace("{name}", playerName);
            }

            if (this.messageDelay < this.delay.getValue()) {
                return;
            }

            if (greeter.length() > 100) {
                return;
            }

            this.sendPacket(new Packet3Chat(greeter));

            this.messageDelay = 0;
        }
    }));

    private boolean shouldStopForSpammer() {
        if (!this.stopForSpammer.getValue()) {
            return false;
        }

        PhysicsSpammer physicsSpammer = this.getHackManager().getHack(PhysicsSpammer.class);

        return physicsSpammer.isEnabled();
    }

    private Type getType(String message) {
        if (message.contains("joined the game.")) {
            return Type.Join;
        } else if (message.contains("left the game.")) {
            return Type.Leave;
        } else {
            return Type.None;
        }
    }

    private enum Type {
        Join,
        Leave,
        None
    }
}
