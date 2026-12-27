package vegas.tensor.feature.hacks;

import net.minecraft.src.Packet130UpdateSign;
import vegas.tensor.backend.events.variable.SignEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.StringSetting;

/**
 * @author Hoosiers
 * @since 04-17-2026
 */

@Hack.Info(name = "AutoSign", category = Category.Misc, description = "Automatically fills in sign text when placing.")
public final class AutoSign extends Hack {

    public final StringSetting lineOne = new StringSetting("Line 1", "Tensor :)", "Text to be put on line 1.");
    public final StringSetting lineTwo = new StringSetting("Line 2", "Tensor :D", "Text to be pup on line 2.");
    public final StringSetting lineThree = new StringSetting("Line 3", "Tensor :)", "Text to be put on line 3.");
    public final StringSetting lineFour = new StringSetting("Line 4", "Tensor :D", "Text to be put on line 4.");

    @SuppressWarnings("unused")
    private final EventAction<SignEvent> signEventAction = this.addHackEventAction(new EventAction<>(SignEvent.class, event -> {
        event.tileEntitySign.signText[0] = this.lineOne.getValue();
        event.tileEntitySign.signText[1] = this.lineTwo.getValue();
        event.tileEntitySign.signText[2] = this.lineThree.getValue();
        event.tileEntitySign.signText[3] = this.lineFour.getValue();

        event.tileEntitySign.onInventoryChanged();

        this.sendPacket(new Packet130UpdateSign(event.tileEntitySign.xCoord, event.tileEntitySign.yCoord, event.tileEntitySign.zCoord, event.tileEntitySign.signText));

        event.cancel();
    }));
}
