package vegas.tensor.feature.hacks;

import net.minecraft.src.ChatAllowedCharacters;
import vegas.tensor.backend.events.variable.ChatSentEvent;
import vegas.tensor.backend.events.variable.PacketChatReceivedEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.EventPriority;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.helpers.text.ChatEASEncryptionProfile;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.EncryptedStringSetting;
import vegas.tensor.misc.imp.setting.settings.EnumSetting;

import java.util.ArrayList;

/**
 * @author Hoosiers
 * @since 12-17-2026
 */

@Hack.Info(name = "EncryptedChat", category = Category.Misc, description = "Encrypts sent chat messages and decrypts ones received from your friends with AES-256.")
public final class EncryptedChat extends Hack {

    public final EncryptedStringSetting secretKey = new EncryptedStringSetting("Secret Key", "Default (Input your new private key)", "Secret key used for AES0-256 encryption. Do not use the default, recommended to set a 32 character key (only loads first 32 chars). Share with friends for decryption.");
    public final BooleanSetting sendEncrypted = new BooleanSetting("Encrypt Messages", true, "Disable to not send encrypted messages, but you can still read them.");
    public final EnumSetting incomingColorOther = new EnumSetting("Received Color", ChatColor.AQUA, new String[]{
            "This sets the text color for decrypted messages that were sent by other players."
    });
    public final EnumSetting incomingColorSelf = new EnumSetting("Self Color", ChatColor.GOLD, new String[]{
            "This sets the text color for decrypted messages that were sent by you."
    });

    private final ArrayList<String> toTranslate = new ArrayList<>();
    private boolean isCollecting = false;

    private ChatEASEncryptionProfile chatEASEncryptionProfile = null;
    private String lastKey = "";

    @Override
    public void onDisable(boolean isNull) {
        this.toTranslate.clear();
        this.isCollecting = false;

        this.chatEASEncryptionProfile = null;
        this.lastKey = "";
    }

    @Override
    public void onClientTick() {
        if (!this.toTranslate.isEmpty() && !this.isCollecting) {
            StringBuilder builder = new StringBuilder();
            this.toTranslate.forEach(builder::append);

            this.updateEncryptionProfile();

            if (this.chatEASEncryptionProfile == null) {
                this.toTranslate.clear();
                return;
            }

            String full = builder.toString();

            int firstSpace = full.indexOf(' ');

            if (firstSpace != -1) {
                String sender = full.substring(0, firstSpace);
                String toTranslate = full.substring(firstSpace + 1);

                if (toTranslate.startsWith("¿tc")) {
                    if (toTranslate.endsWith("¿tc") && toTranslate.length() >= 6) {
                        toTranslate = toTranslate.substring(3, toTranslate.length() - 3);

                    } else {
                        if (this.toTranslate.size() > 5) {
                            this.toTranslate.clear();
                            this.isCollecting = false;
                        }

                        return;
                    }
                }
                String decrypted = sender + " " + this.getColorForSender(sender) + this.chatEASEncryptionProfile.decrypt(toTranslate);

                ChatTimestamp chatTimestamp = this.getHackManager().getHack(ChatTimestamp.class);

                if (chatTimestamp != null && chatTimestamp.isEnabled()) {
                    chatTimestamp.handleCustomMessages(decrypted);

                } else {
                    this.sendMessageWithLinesColor(decrypted);
                }
            }

            this.toTranslate.clear();
        }
    }

    @SuppressWarnings("unused")
    private final EventAction<ChatSentEvent> chatSentEventAction = this.addHackEventAction(new EventAction<>(ChatSentEvent.class, EventPriority.Highest, event -> {
        if (!this.sendEncrypted.getValue()) {
            return;
        }

        if (event.isCancelled()) {
            return;
        }

        if (event.ARGS == null || event.ARGS.isEmpty() || event.ARGS.equalsIgnoreCase(" ") || event.ARGS.startsWith("/")) {
            return;
        }

        Commands commands = this.getHackManager().getHack(Commands.class);

        if (commands != null && commands.isEnabled() && event.ARGS.startsWith(commands.prefix.getValue())) {
            return;
        }

        this.updateEncryptionProfile();

        if (event.ARGS.length() > 94) {
            event.ARGS = event.ARGS.substring(0, 94);
        }

        String encrypted = this.chatEASEncryptionProfile.encrypt(event.ARGS);

        event.ARGS = "¿tc" + encrypted + "¿tc";
        event.isEncrypted = true;
    }));

    @SuppressWarnings("unused")
    private final EventAction<PacketChatReceivedEvent> packetChatReceivedEventAction = this.addHackEventAction(new EventAction<>(PacketChatReceivedEvent.class, EventPriority.Highest, event -> {
        if (event.message == null || event.message.isEmpty() || event.message.equalsIgnoreCase(" ") || event.message.startsWith("/")) {
            return;
        }

        String clean = event.message.replaceAll("§.", "");

        if (!this.isCollecting) {
            int firstSpace = clean.indexOf(' ');

            if (firstSpace == -1 || firstSpace + 1 >= clean.length()) {
                return;
            }

            String body = clean.substring(firstSpace + 1);

            if (!body.startsWith("¿tc")) {
                return;
            }

            if (this.isCollecting) {
                this.toTranslate.clear();
                this.isCollecting = false;
            }

            int rawSpace = event.message.indexOf(' ');

            String rawSender = event.message.substring(0, rawSpace);
            String cleanBody = event.message.substring(rawSpace + 1).replaceAll("§.", "");

            if (cleanBody.endsWith("¿tc") && cleanBody.length() >= 6) {
                this.updateEncryptionProfile();

                String encrypted = cleanBody.substring(3, cleanBody.length() - 3);
                String decrypted = this.chatEASEncryptionProfile.decrypt(encrypted);

                ChatTimestamp chatTimestamp = this.getHackManager().getHack(ChatTimestamp.class);

                if (chatTimestamp != null && chatTimestamp.isEnabled()) {
                    chatTimestamp.handleCustomMessages(rawSender + " " + this.getColorForSender(rawSender) + decrypted);
                    event.cancel();

                } else {
                    event.message = rawSender + " " + this.getColorForSender(rawSender) + decrypted;
                }

                return;
            }

            this.toTranslate.clear();
            this.isCollecting = true;

            this.toTranslate.add(rawSender + " " + cleanBody);

            event.cancel();

        } else {
            int firstSpace = clean.indexOf(' ');

            if (firstSpace > 0 && firstSpace + 1 < clean.length()) {
                String sender = clean.substring(0, firstSpace);
                String body = clean.substring(firstSpace + 1);

                if (sender.startsWith("<") && sender.endsWith(">") && body.startsWith("¿tc")) {
                    this.toTranslate.clear();
                    this.isCollecting = false;
                    return;
                }
            }

            this.toTranslate.add(clean);

            event.cancel();

            StringBuilder combined = new StringBuilder();

            this.toTranslate.forEach(combined::append);

            String full = combined.toString();

            if (full.endsWith("¿tc")) {
                this.isCollecting = false;
            }
        }
    }));

    private void updateEncryptionProfile() {
        if (this.secretKey.getValue().equals(this.lastKey) && this.chatEASEncryptionProfile != null) {
            return;
        }

        this.chatEASEncryptionProfile = new ChatEASEncryptionProfile(this.getMCAlphabet(), this.secretKey.getValue());

        this.lastKey = this.secretKey.getValue();
    }

    private char[] getMCAlphabet() {
        char[] toReturn = new char[ChatAllowedCharacters.allowedCharacters.length()];

        for (int i = 0; i < ChatAllowedCharacters.allowedCharacters.length(); i++) {
            char c = ChatAllowedCharacters.allowedCharacters.charAt(i);

            toReturn[i] = c;
        }

        System.out.println(toReturn);

        return toReturn;
    }

    private String getColorForSender(String sender) {
        if (sender.startsWith("<" + this.getPlayer().username + ">")) {
            return ((ChatColor) this.incomingColorSelf.getValue()).text();
        }

        return ((ChatColor) this.incomingColorOther.getValue()).text();
    }
}