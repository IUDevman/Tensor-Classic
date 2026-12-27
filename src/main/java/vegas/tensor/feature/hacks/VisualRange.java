package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.constant.ChangeWorldEvent;
import vegas.tensor.backend.events.variable.PlayerJoinLeaveWorldEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.helpers.block.BoxPos;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.EnumSetting;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

import java.util.ArrayList;

/**
 * @author Hoosiers
 * @since 04-24-2026
 */

@Hack.Info(name = "VisualRange", category = Category.Combat, description = "Sends a chat message when players enter your visual (render distance) range.")
public final class VisualRange extends Hack {

    public final BooleanSetting antiSpam = new BooleanSetting("Anti Spam", false, "Enable to ensure that your chat isn't flooded if too many players enter your render distance at once.");
    public final IntegerSetting startUpDelayTicks = new IntegerSetting("Anti Spam Ticks", 5, 1, 20, "Ticks", "The amount of time between adding notifications to the chat. Ones in between are skipped.");
    public final EnumSetting playerColor = new EnumSetting("Player Color", ChatColor.GOLD, new String[]{
            "This is what the player name color will be in the message."
    });
    public final EnumSetting friendColor = new EnumSetting("Friend Color", ChatColor.AQUA, new String[]{
            "This is what the friend name color will be in the message."
    });

    private final ArrayList<String> loadedEntityNames = new ArrayList<>();

    private int startUpTicks = 0;
    private boolean shouldMessage = false;

    @Override
    public void onDisable(boolean isNull) {
        this.loadedEntityNames.clear();

        this.startUpTicks = 0;
        this.shouldMessage = false;
    }

    @Override
    public void onClientTick() {
        if (!this.shouldMessage && this.startUpTicks < this.startUpDelayTicks.getValue()) {
            this.startUpTicks++;
        } else if (!this.shouldMessage) {
            this.shouldMessage = true;
        }
    }

    @SuppressWarnings("unused")
    private final EventAction<ChangeWorldEvent> changeWorldEventAction = this.addHackEventAction(new EventAction<>(ChangeWorldEvent.class, event -> this.loadedEntityNames.clear()));

    @SuppressWarnings("unused")
    private final EventAction<PlayerJoinLeaveWorldEvent> playerJoinLeaveWorldEventAction = this.addHackEventAction(new EventAction<>(PlayerJoinLeaveWorldEvent.class, event -> {
        String name = event.otherPlayerMP.username;

        if (event.otherPlayerMP.isDead || event.otherPlayerMP.health <= 0) {
            this.loadedEntityNames.remove(name);
            return;
        }

        boolean isFriend = this.getFriendManager().isFriend(name);

        BoxPos boxPos = new BoxPos((int) event.otherPlayerMP.posX, (int) event.otherPlayerMP.posY, (int) event.otherPlayerMP.posZ);

        switch (event.type) {
            case JOIN:
                if (!this.loadedEntityNames.contains(name)) {
                    this.loadedEntityNames.add(name);

                    if (this.shouldMessage()) {
                        this.sendVRMessage(isFriend, name, boxPos, true);
                    }
                }
                break;
            case KILL_OR_LEAVE:
                if (this.loadedEntityNames.contains(name)) {
                    this.loadedEntityNames.remove(name);

                    if (this.shouldMessage()) {
                        this.sendVRMessage(isFriend, name, boxPos, false);
                    }
                }
                break;
        }
    }));

    private boolean shouldMessage() {
        if (!this.antiSpam.getValue()) {
            return true;
        }

        return this.shouldMessage;
    }

    private void sendVRMessage(boolean friend, String name, BoxPos position, boolean firstSeen) {
        String player = (friend ? "Friend" : "Player") + " ";
        String seen = " has " + (firstSeen ? ChatColor.GREEN.text() + "entered" : ChatColor.RED.text() + "left") + ChatColor.DEFAULT.text() + " your visual range ";

        double playerX = this.getPlayer().posX;
        double playerY = this.getPlayer().posY;
        double playerZ = this.getPlayer().posZ;

        HephFreecam freecam = this.getHackManager().getHack(HephFreecam.class);

        if (freecam != null && freecam.isEnabled()) {
            playerX = freecam.oldX;
            playerY = freecam.oldY;
            playerZ = freecam.oldZ;
        }

        int distance = (int) this.getDistance(position.x - playerX, position.y - playerY, position.z - playerZ);

        String coords = "at [" + ChatColor.YELLOW.text() + position.x + ChatColor.DEFAULT.text() +
                ", " + ChatColor.YELLOW.text() + position.y + ChatColor.DEFAULT.text() + ", " +
                ChatColor.YELLOW.text() + position.z + ChatColor.DEFAULT.text() + "; d = " +
                ChatColor.YELLOW.text() + distance + ChatColor.DEFAULT.text() + "]";

        String toSend = player + (friend ? ((ChatColor) this.friendColor.getValue()).text() : ((ChatColor) this.playerColor.getValue()).text()) + name + ChatColor.DEFAULT.text() + seen + coords + "!";

        this.sendClientMessageWithHeader(toSend);
    }
}
