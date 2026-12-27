package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.variable.ChatSentEvent;
import vegas.tensor.backend.events.variable.PacketChatReceivedEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.EventPriority;
import vegas.tensor.misc.helpers.TensorLogger;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.helpers.text.encryption.ChatEncryptionProfile;
import vegas.tensor.misc.helpers.text.encryption.DefaultEncryptionTables;
import vegas.tensor.misc.helpers.text.encryption.PairedEncryptionMaps;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.EnumSetting;
import vegas.tensor.misc.imp.setting.settings.GeneralButtonSetting;
import vegas.tensor.misc.imp.setting.settings.StringSetting;

import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * @author Hoosiers
 * @since 12-17-2026
 */

@Hack.Info(name = "EncryptedChat", category = Category.Misc, description = "Encrypts sent chat messages and decrypts ones received from your friends.")
public final class EncryptedChat extends Hack {

    public final GeneralButtonSetting useDefault = new GeneralButtonSetting("Use Default Encryption Map", GeneralButtonSetting.ButtonType.CLICK_ACTION, "Sets the current client encryption map to the default one.") {

        @Override
        public void onChange() {
            EncryptedChat encryptedChat = this.getHackManager().getHack(EncryptedChat.class);

            if (encryptedChat != null) {
                encryptedChat.HIDDEN_MAP_STORAGE.setValue(PairedEncryptionMaps.fromMaps(DefaultEncryptionTables.GET_DEFAULT_R_TO_E_MAP(), DefaultEncryptionTables.GET_DEFAULT_E_TO_R_MAP()).toClipboardString());
            }
        }

        @Override
        public void reset() {
            EncryptedChat encryptedChat = this.getHackManager().getHack(EncryptedChat.class);

            if (encryptedChat != null) {
                encryptedChat.HIDDEN_MAP_STORAGE.setValue(PairedEncryptionMaps.fromMaps(DefaultEncryptionTables.GET_DEFAULT_R_TO_E_MAP(), DefaultEncryptionTables.GET_DEFAULT_E_TO_R_MAP()).toClipboardString());
            }
        }
    };
    public final GeneralButtonSetting createNew = new GeneralButtonSetting("Create New Encryption Map", GeneralButtonSetting.ButtonType.CLICK_ACTION, "Creates and sets a new encryption map.") {

        @Override
        public void onChange() {
            EncryptedChat encryptedChat = this.getHackManager().getHack(EncryptedChat.class);

            if (encryptedChat != null) {
                PairedEncryptionMaps newMaps = PairedEncryptionMaps.newPairedMap();

                encryptedChat.HIDDEN_MAP_STORAGE.setValue(newMaps.toClipboardString());
            }
        }
    };
    public final GeneralButtonSetting useClipboard = new GeneralButtonSetting("Use E.M. From Clipboard", GeneralButtonSetting.ButtonType.CLICK_ACTION, "Sets the current encryption map from the clipboard (copied).") {

        @Override
        public void onChange() {

            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();

            if (clipboard != null) {
                try {
                    EncryptedChat encryptedChat = this.getHackManager().getHack(EncryptedChat.class);

                    if (encryptedChat != null) {
                        encryptedChat.HIDDEN_MAP_STORAGE.setValue(clipboard.getData(DataFlavor.stringFlavor).toString());
                    }

                } catch (Exception ignored) {
                    this.getTensorLogger().log("Failed to get encryption map in clipboard!", TensorLogger.Level.WARN);
                }
            }
        }
    };
    public final GeneralButtonSetting saveToClipboard = new GeneralButtonSetting("Save E.M. To Clipboard", GeneralButtonSetting.ButtonType.CLICK_ACTION, "Copies the set encryption map to the clipboard.") {

        @Override
        public void onChange() {

            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            EncryptedChat encryptedChat = this.getHackManager().getHack(EncryptedChat.class);

            if (encryptedChat != null && encryptedChat.HIDDEN_MAP_STORAGE != null && clipboard != null) {
                if (encryptedChat.maps == null) {
                    encryptedChat.updateMap(encryptedChat.HIDDEN_MAP_STORAGE.getValue());
                }

                clipboard.setContents(new StringSelection(encryptedChat.maps.toClipboardString()), null);
            }
        }
    };
    public final EnumSetting strategy1 = new EnumSetting("Strategy 1", Strategies.Inverse_Message, new String[]{
            "This is the first additional encryption strategy to be applied.",
            "None® Applies no additional encryption strategy.",
            "Inverse Message® Inverts the encrypted message.",
            "Split Message® Rearranges the encrypted message.",
            "Inverse Numbers® Flips the order of numbers (0 -> 9).",
            "Flip Caps® Flips letter capitalization (a -> A).",
            "One Two Iter® Flips every two chars.",
            "One Three Iter® Flips every char with the char two chars away."
    }) {
        @Override
        public void setValue(Enum<?> value) {
            super.setValue(value);

            EncryptedChat encryptedChat = this.getHackManager().getHack(EncryptedChat.class);

            if (encryptedChat != null) {
                encryptedChat.updateEncryptionProfile();
            }
        }
    };
    public final EnumSetting strategy2 = new EnumSetting("Strategy 2", Strategies.Flip_Caps, new String[]{
            "This is the first additional encryption strategy to be applied.",
            "None® Applies no additional encryption strategy.",
            "Inverse Message® Inverts the encrypted message.",
            "Split Message® Rearranges the encrypted message.",
            "Inverse Numbers® Flips the order of numbers (0 -> 9).",
            "Flip Caps® Flips letter capitalization (a -> A).",
            "One Two Iter® Flips every two chars.",
            "One Three Iter® Flips every char with the char two chars away."
    }) {
        @Override
        public void setValue(Enum<?> value) {
            super.setValue(value);

            EncryptedChat encryptedChat = this.getHackManager().getHack(EncryptedChat.class);

            if (encryptedChat != null) {
                encryptedChat.updateEncryptionProfile();
            }
        }
    };
    public final EnumSetting strategy3 = new EnumSetting("Strategy 3", Strategies.Split_Message, new String[]{
            "This is the first additional encryption strategy to be applied.",
            "None® Applies no additional encryption strategy.",
            "Inverse Message® Inverts the encrypted message.",
            "Split Message® Rearranges the encrypted message.",
            "Inverse Numbers® Flips the order of numbers (0 -> 9).",
            "Flip Caps® Flips letter capitalization (a -> A).",
            "One Two Iter® Flips every two chars.",
            "One Three Iter® Flips every char with the char two chars away."
    }) {
        @Override
        public void setValue(Enum<?> value) {
            super.setValue(value);

            EncryptedChat encryptedChat = this.getHackManager().getHack(EncryptedChat.class);

            if (encryptedChat != null) {
                encryptedChat.updateEncryptionProfile();
            }
        }
    };
    public final EnumSetting strategy4 = new EnumSetting("Strategy 4", Strategies.One_Two_Iter, new String[]{
            "This is the first additional encryption strategy to be applied.",
            "None® Applies no additional encryption strategy.",
            "Inverse Message® Inverts the encrypted message.",
            "Split Message® Rearranges the encrypted message.",
            "Inverse Numbers® Flips the order of numbers (0 -> 9).",
            "Flip Caps® Flips letter capitalization (a -> A).",
            "One Two Iter® Flips every two chars.",
            "One Three Iter® Flips every char with the char two chars away."
    }) {
        @Override
        public void setValue(Enum<?> value) {
            super.setValue(value);

            EncryptedChat encryptedChat = this.getHackManager().getHack(EncryptedChat.class);

            if (encryptedChat != null) {
                encryptedChat.updateEncryptionProfile();
            }
        }
    };
    public final EnumSetting strategy5 = new EnumSetting("Strategy 5", Strategies.None, new String[]{
            "This is the first additional encryption strategy to be applied.",
            "None® Applies no additional encryption strategy.",
            "Inverse Message® Inverts the encrypted message.",
            "Split Message® Rearranges the encrypted message.",
            "Inverse Numbers® Flips the order of numbers (0 -> 9).",
            "Flip Caps® Flips letter capitalization (a -> A).",
            "One Two Iter® Flips every two chars.",
            "One Three Iter® Flips every char with the char two chars away."
    }) {
        @Override
        public void setValue(Enum<?> value) {
            super.setValue(value);

            EncryptedChat encryptedChat = this.getHackManager().getHack(EncryptedChat.class);

            if (encryptedChat != null) {
                encryptedChat.updateEncryptionProfile();
            }
        }
    };
    public final BooleanSetting sendEncrypted = new BooleanSetting("Encrypt Messages", true, "Disable to not send encrypted messages, but you can still read them.");
    public final EnumSetting incomingColorOther = new EnumSetting("Received Color", ChatColor.AQUA, new String[]{
            "This sets the text color for decrypted messages that were sent by other players."
    });
    public final EnumSetting incomingColorSelf = new EnumSetting("Self Color", ChatColor.GOLD, new String[]{
            "This sets the text color for decrypted messages that were sent by you."
    });
    public final StringSetting HIDDEN_MAP_STORAGE = new StringSetting("Hidden Map Storage", PairedEncryptionMaps.fromMaps(DefaultEncryptionTables.GET_DEFAULT_R_TO_E_MAP(), DefaultEncryptionTables.GET_DEFAULT_E_TO_R_MAP()).toClipboardString(), "") {

        @Override
        public void setValue(String value) {
            super.setValue(value);

            EncryptedChat encryptedChat = this.getHackManager().getHack(EncryptedChat.class);

            if (encryptedChat != null) {
                encryptedChat.updateMap(value);
            }
        }

        @Override
        public void reset() {
            this.setValue(PairedEncryptionMaps.fromMaps(DefaultEncryptionTables.GET_DEFAULT_R_TO_E_MAP(), DefaultEncryptionTables.GET_DEFAULT_E_TO_R_MAP()).toClipboardString());
        }

        @Override
        public boolean isHiddenInGUIAndCommands() {
            return true;
        }
    };

    private PairedEncryptionMaps maps = null;
    private ChatEncryptionProfile profile = null;

    private final ArrayList<String> toTranslate = new ArrayList<>();
    private boolean isCollecting = false;

    @Override
    public void onDisable(boolean isNull) {
        this.toTranslate.clear();
        this.isCollecting = false;
    }

    @Override
    public void onClientTick() {
        if (!this.toTranslate.isEmpty() && !this.isCollecting) {
            StringBuilder builder = new StringBuilder();
            this.toTranslate.forEach(builder::append);

            if (this.profile == null) {
                this.updateEncryptionProfile();
            }

            String full = builder.toString();

            int firstSpace = full.indexOf(' ');

            if (firstSpace != -1) {
                String sender = full.substring(0, firstSpace);
                String toTranslate = full.substring(firstSpace + 1);

                String result = sender + " " + this.getColor(sender) + this.profile.decryptMessage(toTranslate);

                ChatTimestamp chatTimestamp = this.getHackManager().getHack(ChatTimestamp.class);

                if (chatTimestamp != null && chatTimestamp.isEnabled()) {
                    chatTimestamp.handleCustomMessages(result);

                } else {
                    this.sendMessageWithLinesColor(result);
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

        if (this.profile == null) {
            this.updateEncryptionProfile();
        }

        event.ARGS = this.profile.encryptMessage(event.ARGS);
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

            int rawSpace = event.message.indexOf(' ');

            String rawSender = event.message.substring(0, rawSpace);
            String cleanBody = event.message.substring(rawSpace + 1).replaceAll("§.", "");

            if (cleanBody.endsWith("¿tc") && cleanBody.length() >= 6) {
                if (this.profile == null) {
                    this.updateEncryptionProfile();
                }

                ChatTimestamp chatTimestamp = this.getHackManager().getHack(ChatTimestamp.class);

                if (chatTimestamp != null && chatTimestamp.isEnabled()) {
                    chatTimestamp.handleCustomMessages(rawSender + " " + this.getColor(rawSender) + this.profile.decryptMessage(cleanBody));
                    event.cancel();

                } else {
                    event.message = rawSender + " " + this.getColor(rawSender) + this.profile.decryptMessage(cleanBody);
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

    public void updateMap(String mapString) {
        this.maps = PairedEncryptionMaps.fromClipboard(mapString);

        if (this.profile == null) {
            this.updateEncryptionProfile();
            return;
        }

        this.profile.updateEncryptionMaps(this.maps);
    }

    public void updateEncryptionProfile() {
        if (this.profile == null) {
            if (this.maps == null) {
                this.maps = PairedEncryptionMaps.fromMaps(DefaultEncryptionTables.GET_DEFAULT_R_TO_E_MAP(), DefaultEncryptionTables.GET_DEFAULT_E_TO_R_MAP());
            }

            this.profile = new ChatEncryptionProfile(this.maps.getRawToEncryptedMap(), this.maps.getEncryptedToRawMap());
        }

        if (this.maps == null) {
            this.maps = PairedEncryptionMaps.fromMaps(DefaultEncryptionTables.GET_DEFAULT_R_TO_E_MAP(), DefaultEncryptionTables.GET_DEFAULT_E_TO_R_MAP());
        }

        this.profile.updateEncryptionMaps(this.maps);

        HashMap<Integer, ChatEncryptionProfile.AdditionalEncryptionStrategy> newStrategiesMap = new HashMap<>();

        ChatEncryptionProfile.AdditionalEncryptionStrategy strategy1 = ((Strategies) this.strategy1.getValue()).getStrategy();
        ChatEncryptionProfile.AdditionalEncryptionStrategy strategy2 = ((Strategies) this.strategy2.getValue()).getStrategy();
        ChatEncryptionProfile.AdditionalEncryptionStrategy strategy3 = ((Strategies) this.strategy3.getValue()).getStrategy();
        ChatEncryptionProfile.AdditionalEncryptionStrategy strategy4 = ((Strategies) this.strategy4.getValue()).getStrategy();
        ChatEncryptionProfile.AdditionalEncryptionStrategy strategy5 = ((Strategies) this.strategy5.getValue()).getStrategy();

        if (strategy1 != null) {
            newStrategiesMap.put(1, strategy1);
        }

        if (strategy2 != null) {
            newStrategiesMap.put(2, strategy2);
        }

        if (strategy3 != null) {
            newStrategiesMap.put(3, strategy3);
        }

        if (strategy4 != null) {
            newStrategiesMap.put(4, strategy4);
        }

        if (strategy5 != null) {
            newStrategiesMap.put(5, strategy5);
        }

        this.profile.updateStrategyMap(newStrategiesMap);
    }

    private String getColor(String sender) {
        if (sender.startsWith("<" + this.getPlayer().username + ">")) {
            return ((ChatColor) this.incomingColorSelf.getValue()).text();
        }

        return ((ChatColor) this.incomingColorOther.getValue()).text();
    }

    private enum Strategies {
        None,
        Inverse_Message,
        Split_Message,
        Inverse_Numbers,
        Flip_Caps,
        One_Two_Iter,
        One_Three_Iter;

        public ChatEncryptionProfile.AdditionalEncryptionStrategy getStrategy() {
            switch (this) {
                case None:
                    return null;
                case Flip_Caps:
                    return ChatEncryptionProfile.AdditionalEncryptionStrategy.Flip_Caps;
                case Split_Message:
                    return ChatEncryptionProfile.AdditionalEncryptionStrategy.Flip_Halves;
                case Inverse_Message:
                    return ChatEncryptionProfile.AdditionalEncryptionStrategy.Inverse;
                case Inverse_Numbers:
                    return ChatEncryptionProfile.AdditionalEncryptionStrategy.Inverse_Numbers;
                case One_Two_Iter:
                    return ChatEncryptionProfile.AdditionalEncryptionStrategy.One_Two_Inversion;
                case One_Three_Iter:
                    return ChatEncryptionProfile.AdditionalEncryptionStrategy.One_Three_Inversion;
            }

            return null;
        }
    }
}
