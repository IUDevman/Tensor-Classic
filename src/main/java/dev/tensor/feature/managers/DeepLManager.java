package dev.tensor.feature.managers;

import com.deepl.api.DeepLClient;
import com.deepl.api.DeepLException;
import com.deepl.api.TextResult;
import dev.tensor.feature.hacks.Translate;
import dev.tensor.misc.helpers.TensorLogger;
import dev.tensor.misc.helpers.text.ColoredTranslateText;
import dev.tensor.misc.helpers.text.Translit;
import dev.tensor.misc.imp.manager.Manager;
import dev.tensor.misc.imp.manager.PostLoadOrder;
import net.minecraft.src.ChatAllowedCharacters;
import net.minecraft.src.Packet3Chat;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author Hoosiers
 * @since 09-22-2026
 */

public final class DeepLManager implements Manager {

    /**
     * This is to try to cheapen the translation costs since a free account only allows for a small amount of translations.
     * HashMap 1: Key - Language code of translated object; Object - HashMap2
     * HashMap 2: Key - String before translation; Object - String after translation.
     */
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, String>> BIG_LANGUAGE_MAP = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, String> MESSAGE_QUEUE = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<ColoredTranslateText, String> RECEIVED_QUEUE = new ConcurrentHashMap<>();
    private final AtomicInteger billedCharacters = new AtomicInteger(0);

    private Translate translate;
    private DeepLClient client;
    private String API_CODE;

    private String receiveColor;

    @Override
    public String getName() {
        return "DeepLManager";
    }

    @Override
    public void onSave(TensorLogger LOGGER) {
        this.saveCachedLanguageMap(LOGGER);
    }

    @Override
    public void onLoadPost(TensorLogger LOGGER) {
        this.translate = this.getHackManager().getHack(Translate.class);

        this.setAPICode(this.translate.deepL_API_Code.getValue());
        this.loadCachedLanguageMap(LOGGER);

        Thread sendQueueThread = new Thread(() -> {
            while (true) {
                if (!this.MESSAGE_QUEUE.isEmpty()) {

                    if (!this.failsNullCheck() && this.isMultiplayer()) {
                        Map.Entry<String, String> firstEntry = this.MESSAGE_QUEUE.entrySet().iterator().next();

                        if (firstEntry != null) {
                            String translated = this.getDeepLManager().translate(firstEntry.getKey(), firstEntry.getValue());

                            if (translated != null && !translated.isEmpty() && !translated.contains("®")) {
                                String scrubbed = translated;

                                if (firstEntry.getValue().equalsIgnoreCase(Language.Russian.getCode())) {
                                    scrubbed = Language.Russian.passTranslit(scrubbed);

                                } else if (firstEntry.getValue().equalsIgnoreCase(Language.Greek.getCode())) {
                                    scrubbed = Language.Greek.passTranslit(scrubbed);

                                } else if (firstEntry.getValue().equalsIgnoreCase(Language.Bulgarian.getCode())) {
                                    scrubbed = Language.Bulgarian.passTranslit(scrubbed);

                                } else if (firstEntry.getValue().equalsIgnoreCase(Language.Ukrainian.getCode())) {
                                    scrubbed = Language.Ukrainian.passTranslit(scrubbed);
                                }

                                scrubbed = Translit.postTranslit(scrubbed);

                                for (int i = 0; i < scrubbed.length(); i++) {
                                    String c = String.valueOf(scrubbed.charAt(i));

                                    if (!ChatAllowedCharacters.allowedCharacters.contains(c)) {
                                        scrubbed = scrubbed.replace(c, "X");
                                    }
                                }

                                if (scrubbed.length() > 100) {
                                    scrubbed = scrubbed.substring(0, 99);
                                }

                                this.sendPacket(new Packet3Chat("®" + scrubbed));
                            }

                            this.MESSAGE_QUEUE.remove(firstEntry.getKey());
                        }

                    } else {
                        this.MESSAGE_QUEUE.clear();
                    }
                }

                if (!this.RECEIVED_QUEUE.isEmpty()) {
                    if (!this.failsNullCheck() && this.isMultiplayer()) {
                        Map.Entry<ColoredTranslateText, String> firstEntry = this.RECEIVED_QUEUE.entrySet().iterator().next();

                        if (firstEntry != null) {
                            String translated = this.getDeepLManager().translate(firstEntry.getKey().toTranslate, firstEntry.getValue());

                            if (translated != null && !translated.isEmpty() && !translated.contains("®")) {
                                String scrubbed = translated;

                                if (firstEntry.getValue().equalsIgnoreCase(Language.Russian.getCode())) {
                                    scrubbed = Language.Russian.passTranslit(scrubbed);

                                } else if (firstEntry.getValue().equalsIgnoreCase(Language.Greek.getCode())) {
                                    scrubbed = Language.Greek.passTranslit(scrubbed);

                                } else if (firstEntry.getValue().equalsIgnoreCase(Language.Bulgarian.getCode())) {
                                    scrubbed = Language.Bulgarian.passTranslit(scrubbed);

                                } else if (firstEntry.getValue().equalsIgnoreCase(Language.Ukrainian.getCode())) {
                                    scrubbed = Language.Ukrainian.passTranslit(scrubbed);
                                }

                                scrubbed = Translit.postTranslit(scrubbed);

                                for (int i = 0; i < scrubbed.length(); i++) {
                                    String c = String.valueOf(scrubbed.charAt(i));

                                    if (!ChatAllowedCharacters.allowedCharacters.contains(c)) {
                                        scrubbed = scrubbed.replace(c, "X");
                                    }
                                }

                                if (scrubbed.length() > 100) {
                                    scrubbed = scrubbed.substring(0, 99);
                                }

                                Translate translate1 = this.getHackManager().getHack(Translate.class);

                                if (translate1 != null && translate1.isEnabled()) {
                                    translate1.handleSendingMessages(firstEntry.getKey(), scrubbed);
                                }
                            }

                            this.RECEIVED_QUEUE.remove(firstEntry.getKey());
                        }

                    } else {
                        this.RECEIVED_QUEUE.clear();
                    }
                }
            }
        });

        sendQueueThread.start();
    }

    @Override
    public int getPostOrder() {
        return PostLoadOrder.DEEPL_MANAGER.getValue();
    }

    @SuppressWarnings("unchecked")
    private void loadCachedLanguageMap(TensorLogger LOGGER) {
        Path path = Paths.get(this.getConfigManager().getConfigPath() + "DeepLCache.txt");

        if (!Files.exists(path)) return;

        try {
            ObjectInputStream stream = new ObjectInputStream(Files.newInputStream(path));

            ConcurrentHashMap<String, ConcurrentHashMap<String, String>> cached = (ConcurrentHashMap<String, ConcurrentHashMap<String, String>>) stream.readObject();

            if (cached != null && !cached.isEmpty()) {
                this.BIG_LANGUAGE_MAP.putAll(cached);
                LOGGER.log(this.getName() + ": Loaded cached language map!", TensorLogger.Level.INFO);
            }

        } catch (Exception ignored) {
            LOGGER.log("Failed to load cached language map for " + this.getName() + "!", TensorLogger.Level.WARN);
        }
    }

    private void saveCachedLanguageMap(TensorLogger LOGGER) {
        Path path = Paths.get(this.getConfigManager().getConfigPath() + "DeepLCache.txt");

        try {
            this.getConfigManager().registerFile(path);

            ObjectOutputStream stream = new ObjectOutputStream(Files.newOutputStream(path));

            stream.writeObject(this.BIG_LANGUAGE_MAP);
            LOGGER.log(this.getName() + ": Saved cached language map!", TensorLogger.Level.INFO);

        } catch (Exception ignored) {
            LOGGER.log("Failed to save cached language map for " + this.getName() + "!", TensorLogger.Level.WARN);
        }
    }

    public void setAPICode(String NEW_API_CODE) {
        String OLD_API_CODE = this.API_CODE;

        this.API_CODE = NEW_API_CODE;

        if (this.API_CODE == null) {
            return;
        }

        if (this.API_CODE.equals(OLD_API_CODE)) {
            return;
        }

        if (this.translate == null) {
            return;
        }

        if (!this.API_CODE.isEmpty() && !this.API_CODE.equalsIgnoreCase(this.translate.deepL_API_Code.getDefaultValue())) {
            try {
                this.client = new DeepLClient(this.API_CODE);

            } catch (IllegalArgumentException ignored) {
                this.getTensorLogger().log("Invalid DeepL API Code Inputted!", TensorLogger.Level.WARN);
                this.client = null;
            }
        }
    }

    private String translate(String toTranslate, String languageToTranslateTo) {
        ConcurrentHashMap<String, String> MAP_OF_TRANSLATIONS_FOR_LANGUAGE = this.BIG_LANGUAGE_MAP.get(languageToTranslateTo);

        if (MAP_OF_TRANSLATIONS_FOR_LANGUAGE != null && !MAP_OF_TRANSLATIONS_FOR_LANGUAGE.isEmpty()) {
            String translatedString = MAP_OF_TRANSLATIONS_FOR_LANGUAGE.get(toTranslate);

            if (translatedString != null) {
                return translatedString;
            }
        }

        if (this.API_CODE.equalsIgnoreCase("none") || this.client == null) {
            //We really don't wamt to spam the console with info or warning logs over this.
            return "®Failed to translate text! Bad API key or null DeepL client!";
        }

        try {
            TextResult result = this.client.translateText(toTranslate, null, languageToTranslateTo);
            this.billedCharacters.addAndGet(result.getBilledCharacters());

            if (this.BIG_LANGUAGE_MAP.get(languageToTranslateTo) == null) {
                ConcurrentHashMap<String, String> RESULTS_FOR_LANGUAGE = new ConcurrentHashMap<>();
                RESULTS_FOR_LANGUAGE.put(toTranslate, result.getText());

                this.BIG_LANGUAGE_MAP.put(languageToTranslateTo, RESULTS_FOR_LANGUAGE);

            } else {
                ConcurrentHashMap<String, String> RESULTS_FOR_LANGUAGE = this.BIG_LANGUAGE_MAP.get(languageToTranslateTo);

                if (!RESULTS_FOR_LANGUAGE.containsKey(toTranslate)) {
                    RESULTS_FOR_LANGUAGE.put(toTranslate, result.getText());
                }
            }

            this.getTensorLogger().log("Total DeepL API billable characters (for this session): " + this.billedCharacters.get() + "!", TensorLogger.Level.INFO);
            return result.getText();

        } catch (DeepLException ignored) {
            this.MESSAGE_QUEUE.clear();
            this.RECEIVED_QUEUE.clear();
            this.getTensorLogger().log("Failed to translate text due to exception with DeepL API!", TensorLogger.Level.WARN);
            return "®Failed to translate text! Error with DeepL API.";

        } catch (InterruptedException ignored) {
            this.MESSAGE_QUEUE.clear();
            this.RECEIVED_QUEUE.clear();
            this.getTensorLogger().log("Failed to translate text due to unknown exception!", TensorLogger.Level.WARN);
            return "®Failed to translate text! Unknown exception.";
        }
    }

    public void addMessageToSendQueue(String message, Language languageToTranslateTo) {
        this.MESSAGE_QUEUE.put(message, languageToTranslateTo.getCode());
    }

    public void addMessageToReceiveQueue(ColoredTranslateText message, Language languageToTranslateTo) {
        this.RECEIVED_QUEUE.put(message, languageToTranslateTo.getCode());
    }

    public enum Language {
        Bulgarian("bg", true),
        Czech("cs", false),
        Danish("da", false),
        Dutch("nl", false),
        English("en-US", false),
        Estonian("et", false),
        Finnish("fi", false),
        French("fr", false),
        German("de", false),
        Greek("el", true), /* Sorry Cyber */
        Indonesian("id", false),
        Italian("it", false),
        Polish("pl", false),
        Portuguese("pt", false),
        Russian("ru", true),
        Spanish("es", false),
        Turkish("tr", false),
        Ukrainian("uk", true),
        Vietnamese("vi", false);

        private final String code;

        private final boolean needsTranslit;

        Language(String code, boolean needsTranslit) {
            this.code = code;
            this.needsTranslit = needsTranslit;
        }

        public String getCode() {
            return this.code;
        }

        public boolean needsTranslit() {
            return this.needsTranslit;
        }

        public String passTranslit(String input) {
            if (!this.needsTranslit()) {
                return input;
            }

            if (this == Language.Bulgarian) {
                return Translit.bulgarianToTranslit(input);

            } else if (this == Language.Greek) {
                return Translit.greekToTranslit(input);

            } else if (this == Language.Russian) {
                return Translit.russianToTranslit(input);

            } else if (this == Language.Ukrainian) {
                return Translit.ukrainianToTranslit(input);

            } else {
                return input;
            }
        }
    }
}
