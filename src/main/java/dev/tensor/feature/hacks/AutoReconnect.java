package dev.tensor.feature.hacks;

import dev.tensor.TensorClassic;
import dev.tensor.backend.events.constant.ChangeWorldEvent;
import dev.tensor.misc.event.EventAction;
import dev.tensor.misc.imp.hack.Category;
import dev.tensor.misc.imp.hack.Hack;
import dev.tensor.misc.imp.render.Render2D;
import dev.tensor.misc.imp.setting.settings.ColorNoAlphaSetting;
import dev.tensor.misc.imp.setting.settings.IntegerSetting;
import net.minecraft.src.GuiConnecting;

import java.awt.*;

/**
 * @author Hoosiers
 * @since 04-11-2026
 */

@Hack.Info(name = "AutoReconnect", category = Category.Misc, description = "Automatically logs into the server when you get kicked. Note: Is somewhat broken.")
public final class AutoReconnect extends Hack implements Render2D {

    public final IntegerSetting delaySeconds = new IntegerSetting("Delay Seconds", 5, 1, 60, "Seconds", "Time between getting disconnected and logging back in.");
    public final ColorNoAlphaSetting textColor = new ColorNoAlphaSetting("Text Color", Color.YELLOW, "Sets the color of the message in the disconnect screen.");

    private String lastName;
    private int lastPort;

    private int addedDelay;

    private long startTime;

    private int secondsRemaining;
    private int initialSecondsRemaining;

    private boolean combatLogged = false;

    @SuppressWarnings("unused")
    private final EventAction<ChangeWorldEvent> changeWorldEventAction = this.addHackEventAction(new EventAction<>(ChangeWorldEvent.class, event -> {
        this.addedDelay = 0;
    }));

    public void setServerLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setServerLastPort(int lastPort) {
        this.lastPort = lastPort;
    }

    public void setUp() {
        this.startTime = System.currentTimeMillis();

        this.initialSecondsRemaining = this.getDelayTime();
        this.secondsRemaining = this.initialSecondsRemaining;

        this.incrementDelayTime();

        CombatLog combatLog = this.getHackManager().getHack(CombatLog.class);

        if (combatLog != null && combatLog.isEnabled() && combatLog.hasDisconnected()) {
            this.combatLogged = true;
            this.cleanUp();

        } else {
            this.combatLogged = false;
        }
    }

    public void updateScreen() {
        if (this.combatLogged) {
            return;
        }

        long msDiff = System.currentTimeMillis() - this.startTime;

        int secondsDiff = Math.toIntExact(msDiff / 1000);

        if (secondsDiff >= this.initialSecondsRemaining) {
            this.getMinecraft().displayGuiScreen(new GuiConnecting(this.getMinecraft(), this.lastName, this.lastPort));
            this.cleanUp();

        } else {
            this.secondsRemaining = this.initialSecondsRemaining - secondsDiff;
        }
    }

    public void drawScreen(int width, int height) {
        if (this.combatLogged) {
            this.drawCenteredString(TensorClassic.MOD_NAME + ": Disconnected due to CombatLog!", width / 2, (height / 2) - 70, this.textColor.getValueRainbow().getRGB());
            return;
        }

        this.drawCenteredString(TensorClassic.MOD_NAME + ": Time until relog is [" + this.secondsRemaining + "s]!", width / 2, (height / 2) - 70, this.textColor.getValueRainbow().getRGB());
    }

    private void cleanUp() {
        this.startTime = 0;
        this.initialSecondsRemaining = 0;
        this.secondsRemaining = this.initialSecondsRemaining;
    }

    private void incrementDelayTime() {
        this.addedDelay += 5;
    }

    private int getDelayTime() {
        return this.delaySeconds.getValue() + addedDelay;
    }
}
