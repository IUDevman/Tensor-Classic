package vegas.tensor.feature.hacks;

import net.minecraft.src.Entity;
import net.minecraft.src.EntityOtherPlayerMP;
import net.minecraft.src.EnumMovingObjectType;
import net.minecraft.src.MovingObjectPosition;
import vegas.tensor.backend.events.variable.MouseEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;

/**
 * @author Hoosiers
 * @since 04-12-2026
 */

@Hack.Info(name = "MiddleClickFriend", category = Category.Misc, description = "Modifies the friend list when middle clicking players.")
public final class MiddleClickFriend extends Hack {

    public final BooleanSetting onlyAdd = new BooleanSetting("Only Add", true, "Enable to only add friends on middle click, not remove them.");

    @SuppressWarnings("unused")
    private final EventAction<MouseEvent> mouseEventAction = this.addHackEventAction(new EventAction<>(MouseEvent.class, event -> {
        if (!event.eventButtonState || event.eventButton != 2) {
            return;
        }

        MovingObjectPosition result = this.getMinecraft().objectMouseOver;

        if (result == null) {
            return;
        }

        if (!result.typeOfHit.equals(EnumMovingObjectType.ENTITY)) {
            return;
        }

        Entity entity = result.entityHit;

        if (!(entity instanceof EntityOtherPlayerMP)) {
            return;
        }

        EntityOtherPlayerMP playerMP = (EntityOtherPlayerMP) entity;

        boolean isFriend = this.getFriendManager().isFriend(playerMP);

        if (!isFriend) {
            this.getFriendManager().addFriend(playerMP);
            this.sendClientMessageWithHeader(ChatColor.DEFAULT.text() + "Added friend '" + ChatColor.GREEN.text() + playerMP.username + ChatColor.DEFAULT.text() + "' to the friends list!");
            return;
        }

        if (!this.onlyAdd.getValue()) {
            this.getFriendManager().removeFriend(playerMP);
            this.sendClientMessageWithHeader(ChatColor.DEFAULT.text() + "Removed friend '" + ChatColor.RED.text() + playerMP.username + ChatColor.DEFAULT.text() + "' from the friends list!");
        }
    }));
}
