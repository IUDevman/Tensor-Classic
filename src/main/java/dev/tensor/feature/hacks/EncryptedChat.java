package dev.tensor.feature.hacks;

import dev.tensor.backend.events.variable.ChatSentEvent;
import dev.tensor.misc.event.EventAction;
import dev.tensor.misc.event.imp.EventPriority;
import dev.tensor.misc.helpers.TensorLogger;
import dev.tensor.misc.helpers.text.encryption.ChatEncryptionProfile;
import dev.tensor.misc.helpers.text.encryption.DefaultEncryptionTables;
import dev.tensor.misc.helpers.text.encryption.PairedEncryptionMaps;
import dev.tensor.misc.imp.hack.Category;
import dev.tensor.misc.imp.hack.Hack;
import dev.tensor.misc.imp.setting.settings.EnumSetting;
import dev.tensor.misc.imp.setting.settings.GeneralButtonSetting;
import dev.tensor.misc.imp.setting.settings.StringSetting;

import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.util.HashMap;

/**
 * @author Hoosiers
 * @since 12-17-2026
 */

@Hack.Info(name = "EncryptedChat", category = Category.Misc, description = "Encrypts sent chat messages and decrypts ones received from your friends.")
public final class EncryptedChat extends Hack {

    public final GeneralButtonSetting useDefault = new GeneralButtonSetting("Use Default Encryption Map", GeneralButtonSetting.ButtonType.CLICK_ACTION, "Click to use the default client encryption map.") {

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
    public final GeneralButtonSetting createNew = new GeneralButtonSetting("Create New Encryption Map", GeneralButtonSetting.ButtonType.CLICK_ACTION, "Click to create a new encryption map.") {

        @Override
        public void onChange() {
            EncryptedChat encryptedChat = this.getHackManager().getHack(EncryptedChat.class);

            if (encryptedChat != null) {
                PairedEncryptionMaps newMaps = PairedEncryptionMaps.newPairedMap();

                encryptedChat.HIDDEN_MAP_STORAGE.setValue(newMaps.toClipboardString());
            }
        }
    };
    public final GeneralButtonSetting useClipboard = new GeneralButtonSetting("Use E.M. From Clipboard", GeneralButtonSetting.ButtonType.CLICK_ACTION, "Click to use the encryption map copied in your clipboard.") {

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
    public final GeneralButtonSetting saveToClipboard = new GeneralButtonSetting("Save E.M. To Clipboard", GeneralButtonSetting.ButtonType.CLICK_ACTION, "Click to save the encryption map to your clipboard.") {

        @Override
        public void onChange() {

            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            EncryptedChat encryptedChat = this.getHackManager().getHack(EncryptedChat.class);

            if (encryptedChat != null && clipboard != null) {
                clipboard.setContents(new StringSelection(encryptedChat.maps.toClipboardString()), null);
            }
        }
    };
    public final EnumSetting strategy1 = new EnumSetting("Strategy 1", Strategies.Inverse_Message, new String[]{
            "This is the first additional encryption strategy to be applied.",
            "None® Applies no additional encryption strategy.",
            "Inverse_Message® Inverts the encrypted message.",
            "Split_Message® Rearranges the encrypted message.",
            "Inverse_Numbers® Flips the order of numbers (0 -> 9).",
            "Flip_Caps® Flips letter capitalization (a -> A)."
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
            "This is the second additional encryption strategy to be applied.",
            "None® Applies no additional encryption strategy.",
            "Inverse_Message® Inverts the encrypted message.",
            "Split_Message® Rearranges the encrypted message.",
            "Inverse_Numbers® Flips the order of numbers (0 -> 9).",
            "Flip_Caps® Flips letter capitalization (a -> A)."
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
            "This is the third additional encryption strategy to be applied.",
            "None® Applies no additional encryption strategy.",
            "Inverse_Message® Inverts the encrypted message.",
            "Split_Message® Rearranges the encrypted message.",
            "Inverse_Numbers® Flips the order of numbers (0 -> 9).",
            "Flip_Caps® Flips letter capitalization (a -> A)."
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
    public final EnumSetting strategy4 = new EnumSetting("Strategy 4", Strategies.None, new String[]{
            "This is the fourth additional encryption strategy to be applied.",
            "None® Applies no additional encryption strategy.",
            "Inverse_Message® Inverts the encrypted message.",
            "Split_Message® Rearranges the encrypted message.",
            "Inverse_Numbers® Flips the order of numbers (0 -> 9).",
            "Flip_Caps® Flips letter capitalization (a -> A)."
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
            "This is the fifth additional encryption strategy to be applied.",
            "None® Applies no additional encryption strategy.",
            "Inverse_Message® Inverts the encrypted message.",
            "Split_Message® Rearranges the encrypted message.",
            "Inverse_Numbers® Flips the order of numbers (0 -> 9).",
            "Flip_Caps® Flips letter capitalization (a -> A)."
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

    @SuppressWarnings("unused")
    private final EventAction<ChatSentEvent> chatSentEventAction = this.addHackEventAction(new EventAction<>(ChatSentEvent.class, EventPriority.Highest, event -> {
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

    private enum Strategies {
        None,
        Inverse_Message,
        Split_Message,
        Inverse_Numbers,
        Flip_Caps;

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
            }

            return null;
        }
    }
}
