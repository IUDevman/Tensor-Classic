package vegas.tensor.feature.hacks;

import net.minecraft.src.Packet3Chat;
import vegas.tensor.backend.events.variable.ChatSentEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.EventPriority;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

import java.net.URL;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * @author Hoosiers
 * @since 4-18-2026
 */

@Hack.Info(name = "PhysicsSpammer", category = Category.Misc, description = "Lets you be a true LUKFLUG and spam random physics stuff into the chat.")
public final class PhysicsSpammer extends Hack {

    public final BooleanSetting greenText = new BooleanSetting("GreenText", true, "Enable to add a '>' to the start of spam messages, which makes the text green on most servers.");
    public final IntegerSetting tickDelay = new IntegerSetting("Tick Delay", 60, 1, 200, "Ticks", "How much time between sending spammer messages. Too low of values may get you kicked for spamming.");

    private final ArrayList<String> cachedPhysicsSpam = new ArrayList<>();

    private int delay = 0;
    private int index = 0;

    @Override
    public void onEnable(boolean isNull) {
        if (this.cachedPhysicsSpam.isEmpty()) {
            this.runChache.start();
        }

        this.delay = this.tickDelay.getValue();
    }

    @Override
    public void onDisable(boolean isNull) {
        if (!this.runChache.isInterrupted()) {
            this.runChache.interrupt();
        }
    }

    @Override
    public void onClientTick() {
        if (this.cachedPhysicsSpam.size() > 1000 && !this.runChache.isInterrupted()) {
            this.runChache.interrupt();
        }

        if (this.delay < this.tickDelay.getValue()) {
            this.delay++;
            return;

        } else {
            this.delay = 0;
        }

        if (this.index > this.cachedPhysicsSpam.size() - 1) {
            this.index = 0;
        }

        String message = this.cachedPhysicsSpam.get(index);
        this.index += 1;

        if (this.greenText.getValue()) {
            message = ">" + message;
        }

        this.sendPacket(new Packet3Chat(message));
    }

    @SuppressWarnings("unused")
    private final EventAction<ChatSentEvent> chatSentEventAction = new EventAction<>(ChatSentEvent.class, EventPriority.Lowest, event -> {
        if (event.isCancelled()) {
            return;
        }

        this.delay = this.tickDelay.getValue();
    });

    private final Thread runChache = new Thread(() -> {
        while (this.cachedPhysicsSpam.size() < 1000) {
            try {
                Scanner scanner = new Scanner(new URL("https://snarxiv.org/").openStream());

                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();

                    if (line.startsWith("<p>") && !line.startsWith("<p><a href=") && !line.startsWith("<p>Links to:") && line.length() >= 4) {
                        this.cutAndAddMessage(line.replace("<p>", ""));
                    }
                }

            } catch (Exception ignored) {
            }
        }
    });

    private void cutAndAddMessage(String message) {
        if (message.length() > 99) {
            String cut = message.substring(0, 99);
            this.cachedPhysicsSpam.add(cut);

            String otherEnd = message.substring(99);

            if (otherEnd.length() > 1) {
                this.cutAndAddMessage(otherEnd);
            }

            return;
        }

        this.cachedPhysicsSpam.add(message);
    }
}
