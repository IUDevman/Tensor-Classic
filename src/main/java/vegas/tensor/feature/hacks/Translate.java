package vegas.tensor.feature.hacks;

import com.github.pemistahl.lingua.api.Language;
import com.github.pemistahl.lingua.api.LanguageDetector;
import com.github.pemistahl.lingua.api.LanguageDetectorBuilder;
import vegas.tensor.backend.events.variable.ChatSentEvent;
import vegas.tensor.backend.events.variable.PacketChatReceivedEvent;
import vegas.tensor.feature.managers.DeepLManager;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.EventPriority;
import vegas.tensor.misc.gui.TensorGUI;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.helpers.text.ColoredTranslateText;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.EncryptedStringSetting;
import vegas.tensor.misc.imp.setting.settings.EnumSetting;

import java.util.ArrayList;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * @author Hoosiers
 * @since 09-23-2026
 */

@Hack.Info(name = "Translate", category = Category.Misc, description = "Translate sent chat messages with DeepL.")
public final class Translate extends Hack {

    public final EncryptedStringSetting deepL_API_Code = new EncryptedStringSetting("DeepL API Code", "Input your DeepL API Code here!", "Set the API code for Translate to use.") {

        @Override
        public void setValue(String VALUE) {
            super.setValue(VALUE);

            if (this.failsNullCheck() && !(this.getMinecraft() != null && this.getMinecraft().currentScreen instanceof TensorGUI)) {
                return;
            }

            DeepLManager deepLManager = this.getDeepLManager();

            if (deepLManager != null) {
                deepLManager.setAPICode(this.getValue());
            }
        }
    };
    public final BooleanSetting send = new BooleanSetting("Translate Sent", false, "Enable to apply a specified translation to sent messages.");
    public final EnumSetting languageSent = new EnumSetting("Language To Send", DeepLManager.Language.Spanish, new String[]{
            "Select what language you want your messages translated to."
    });
    public final BooleanSetting received = new BooleanSetting("Translate Received", false, "Enable to apply a specified translation to received messages. Expect high billed characters.");
    public final BooleanSetting translateSelf = new BooleanSetting("Translate Self", false, "Enable to apply the received translation client-side to sent translated messages.");
    public final EnumSetting languageReceived = new EnumSetting("Language To Receive", DeepLManager.Language.English, new String[]{
            "Select what language you want received messages to be translated to."
    });
    public final EnumSetting receivedColor = new EnumSetting("Received Color", ChatColor.LIGHT_GRAY, new String[]{
            "This sets the text color for received translated messages."
    });

    private LanguageDetector detector = null;

    private final ConcurrentLinkedQueue<String> queuedReceivedMessages = new ConcurrentLinkedQueue<>();

    private String currentSender = null;
    private boolean currentIsOwn = false;

    @Override
    public void onEnable(boolean isNull) {
        if (this.detector == null) {
            this.detector = LanguageDetectorBuilder.fromLanguages(Language.BULGARIAN, Language.CZECH, Language.DANISH, Language.DUTCH, Language.ENGLISH, Language.ESTONIAN, Language.FINNISH, Language.FRENCH, Language.GERMAN, Language.GREEK, Language.INDONESIAN, Language.ITALIAN, Language.POLISH, Language.PORTUGUESE, Language.RUSSIAN, Language.SPANISH, Language.TURKISH, Language.UKRAINIAN, Language.VIETNAMESE).build();
        }

        this.queuedReceivedMessages.clear();

        this.currentSender = null;
        this.currentIsOwn = false;
    }

    @Override
    public void onClientTick() {
        if (!this.hasAPICode()) {
            return;
        }

        if (this.queuedReceivedMessages.isEmpty()) {
            return;
        }

        if (this.detector == null) {
            this.detector = LanguageDetectorBuilder.fromLanguages(Language.BULGARIAN, Language.CZECH, Language.DANISH, Language.DUTCH, Language.ENGLISH, Language.ESTONIAN, Language.FINNISH, Language.FRENCH, Language.GERMAN, Language.GREEK, Language.INDONESIAN, Language.ITALIAN, Language.POLISH, Language.PORTUGUESE, Language.RUSSIAN, Language.SPANISH, Language.TURKISH, Language.UKRAINIAN, Language.VIETNAMESE).build();
        }

        ArrayList<String> merged = new ArrayList<>();
        StringBuilder current = null;

        String raw;
        while ((raw = this.queuedReceivedMessages.poll()) != null) {
            String clean = raw.replaceAll("§.", "");

            if (clean.startsWith("<")) {
                if (current != null) {
                    merged.add(current.toString());
                }

                current = new StringBuilder(raw);

            } else if (current != null) {
                current.append(raw);

            } else {
                merged.add(raw);
            }
        }

        if (current != null) {
            merged.add(current.toString());
        }

        this.queuedReceivedMessages.clear();

        for (String string : merged) {
            Language ofMessage = this.detector.detectLanguageOf(string.replaceAll("§.", ""));
            DeepLManager.Language convertedLanguage = this.convertLanguage(ofMessage);

            if (convertedLanguage == null || this.languageReceived.getValue().equals(convertedLanguage)) {
                this.handleMessage(string);
                continue;
            }

            int firstSep = string.indexOf('>');

            if (firstSep == -1) {
                this.handleMessage(string);
                continue;
            }

            String name = string.substring(0, firstSep + 1);
            String toTranslate = string.substring(firstSep + 2);

            this.getDeepLManager().addMessageToReceiveQueue(new ColoredTranslateText(string, name, toTranslate, ((ChatColor) this.receivedColor.getValue()).text()), (DeepLManager.Language) this.languageReceived.getValue());
        }
    }

    @SuppressWarnings("unused")
    private final EventAction<ChatSentEvent> chatSentEventAction = this.addHackEventAction(new EventAction<>(ChatSentEvent.class, EventPriority.High, event -> {
        if (!this.hasAPICode()) {
            return;
        }

        if (!this.send.getValue()) {
            return;
        }

        if (event.isEncrypted) {
            return;
        }

        if (event.ARGS == null || event.ARGS.isEmpty() || event.ARGS.equalsIgnoreCase(" ") || event.ARGS.startsWith("/")) {
            return;
        }

        if (event.ARGS.startsWith("®")) {
            event.ARGS = event.ARGS.substring(1);
            return;
        }

        Commands commands = this.getHackManager().getHack(Commands.class);

        if (commands != null && commands.isEnabled() && event.ARGS.startsWith(commands.prefix.getValue())) {
            return;
        }

        this.getDeepLManager().addMessageToSendQueue(event.ARGS, (DeepLManager.Language) this.languageSent.getValue());

        event.cancel();
    }));

    @SuppressWarnings("unused")
    private final EventAction<PacketChatReceivedEvent> packetChatReceivedEventAction = this.addHackEventAction(new EventAction<>(PacketChatReceivedEvent.class, EventPriority.Highest, event -> {
        if (!this.hasAPICode()) {
            return;
        }

        if (!this.received.getValue()) {
            return;
        }

        if (event.message == null || event.message.isEmpty() || event.message.equalsIgnoreCase(" ") || event.message.startsWith("/")) {
            return;
        }

        if (event.message.contains("§")) {
            this.currentSender = null;
            this.currentIsOwn = false;
            return;
        }

        if (event.message.contains("¿tc")) {
            this.currentSender = null;
            this.currentIsOwn = false;
            return;
        }

        if (event.message.startsWith("<")) {
            int end = event.message.indexOf('>');

            if (end > 1) {
                String sender = event.message.substring(1, end);

                this.currentSender = sender;
                this.currentIsOwn = !(this.translateSelf.getValue() && this.send.getValue()) && sender.equalsIgnoreCase(this.getPlayer().username);

                if (this.currentIsOwn) {
                    return;
                }

                this.queuedReceivedMessages.offer(event.message);
                event.cancel();

                return;
            }
        }

        if (this.currentSender != null && !this.currentIsOwn) {
            this.queuedReceivedMessages.offer(event.message);
            event.cancel();
        }
    }));

    private DeepLManager.Language convertLanguage(Language toConvert) {
        switch (toConvert) {
            case BULGARIAN:
                return DeepLManager.Language.Bulgarian;
            case CZECH:
                return DeepLManager.Language.Czech;
            case DANISH:
                return DeepLManager.Language.Danish;
            case DUTCH:
                return DeepLManager.Language.Dutch;
            case ENGLISH:
                return DeepLManager.Language.English;
            case ESTONIAN:
                return DeepLManager.Language.Estonian;
            case FINNISH:
                return DeepLManager.Language.Finnish;
            case FRENCH:
                return DeepLManager.Language.French;
            case GERMAN:
                return DeepLManager.Language.German;
            case GREEK:
                return DeepLManager.Language.Greek;
            case INDONESIAN:
                return DeepLManager.Language.Indonesian;
            case ITALIAN:
                return DeepLManager.Language.Italian;
            case POLISH:
                return DeepLManager.Language.Polish;
            case PORTUGUESE:
                return DeepLManager.Language.Portuguese;
            case RUSSIAN:
                return DeepLManager.Language.Russian;
            case SPANISH:
                return DeepLManager.Language.Spanish;
            case TURKISH:
                return DeepLManager.Language.Turkish;
            case UKRAINIAN:
                return DeepLManager.Language.Ukrainian;
            case VIETNAMESE:
                return DeepLManager.Language.Vietnamese;
            default:
                return null;
        }
    }

    private boolean hasAPICode() {
        return !this.deepL_API_Code.getValue().equalsIgnoreCase(this.deepL_API_Code.getDefaultValue());
    }

    public void handleSendingMessages(ColoredTranslateText original, String translated) {
        this.handleMessage(original.name + " " + original.color + translated);
    }

    private void handleMessage(String message) {
        ChatTimestamp chatTimestamp = this.getHackManager().getHack(ChatTimestamp.class);

        if (chatTimestamp != null && chatTimestamp.isEnabled()) {
            chatTimestamp.handleCustomMessages(message);

        } else {
            this.sendMessageWithLinesColor(message);
        }
    }
}
