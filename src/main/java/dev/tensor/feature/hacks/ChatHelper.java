package dev.tensor.feature.hacks;

import dev.tensor.misc.gui.imp.Hoverable;
import dev.tensor.misc.helpers.TensorLogger;
import dev.tensor.misc.imp.hack.Category;
import dev.tensor.misc.imp.hack.Hack;
import dev.tensor.misc.imp.render.Render2D;
import dev.tensor.misc.imp.setting.settings.BooleanSetting;
import dev.tensor.misc.imp.setting.settings.ColorSetting;
import net.minecraft.src.GuiChat;
import org.lwjgl.input.Keyboard;

import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;

/**
 * @author Hoosiers
 * @since 03-24-2026
 */

@Hack.Info(name = "ChatHelper", category = Category.Client, description = "Adds useful tools to the chat")
public final class ChatHelper extends Hack implements Render2D, Hoverable {

    public final BooleanSetting saveHistory = new BooleanSetting("Save History", true, "Enable to cycle through previously sent messages.");
    public final BooleanSetting buttons = new BooleanSetting("Buttons", true, "Add buttons to the chat box to copy/paste/(dot) paste.");
    public final ColorSetting fillColor = new ColorSetting("Fill Color", new Color(0, 0, 0, 150), "Sets the color of the buttons.");
    public final ColorSetting hoveredFillColor = new ColorSetting("Hovered Fill Color", new Color(30, 30, 30, 150), "Sets the color of the button shading when hovered.");
    public final ColorSetting outlineColor = new ColorSetting("Outline Color", new Color(62, 11, 10, 200), "Sets the color of the buttons.");
    public final ColorSetting textColor = new ColorSetting("Text Color", new Color(255, 255, 0, 255), "Sets the color of the buttons.");

    private final ArrayList<String> history = new ArrayList<>();
    private String currentHistoryString = null;

    boolean hoveredCopy = false;
    boolean hoveredPaste = false;
    boolean hoveredPasteDot = false;

    @Override
    public void onDisable(boolean isNull) {
        this.history.clear();
        this.currentHistoryString = null;

        this.hoveredCopy = false;
        this.hoveredPaste = false;
        this.hoveredPasteDot = false;
    }

    @Override
    public void onClientTick() {
        if (!(this.getMinecraft().currentScreen instanceof GuiChat)) {
            this.hoveredCopy = false;
            this.hoveredPaste = false;
            this.hoveredPasteDot = false;

            if (this.currentHistoryString != null) {
                this.currentHistoryString = null;
            }
        }

        if (!this.saveHistory.getValue() && !this.history.isEmpty()) {
            this.history.clear();
            this.currentHistoryString = null;
        }
    }

    public void onDrawScreen(int mouseX, int mouseY, int height) {
        if (!this.buttons.getValue()) {
            return;
        }

        if (this.buttonHovered(0, 1, height - 36, mouseX, mouseY)) {
            this.hoveredCopy = true;
            this.hoveredPaste = false;
            this.hoveredPasteDot = false;

        } else if (this.buttonHovered(1, 1, height - 36, mouseX, mouseY)) {
            this.hoveredCopy = false;
            this.hoveredPaste = true;
            this.hoveredPasteDot = false;

        } else if (this.buttonHovered(2, 1, height - 36, mouseX, mouseY)) {
            this.hoveredCopy = false;
            this.hoveredPaste = false;
            this.hoveredPasteDot = true;

        } else {
            this.hoveredCopy = false;
            this.hoveredPaste = false;
            this.hoveredPasteDot = false;
        }

        this.drawButton(0, "> Copy <", 1, height - 36, this.hoveredCopy);
        this.drawButton(1, "> Paste <", 1, height - 36, this.hoveredPaste);
        this.drawButton(2, "> Paste (Dot) <", 1, height - 36, this.hoveredPasteDot);
    }

    public String onMouseClicked(int mouseButton, String message) {
        if (!this.buttons.getValue()) {
            return null;
        }

        if (mouseButton != 0) {
            return null;
        }

        if (this.hoveredCopy) {
            this.saveToClipboard(message);

        } else if (this.hoveredPaste) {
            return this.getFromClipboard(false);

        } else if (this.hoveredPasteDot) {
            return this.getFromClipboard(true);
        }

        return null;
    }

    public String handleKeyTyped(int keyCode, String message) {
        if (!this.saveHistory.getValue()) {
            return null;
        }

        if (keyCode == Keyboard.KEY_RETURN) {
            String sent = message.trim();

            if (!sent.isEmpty()) {
                this.addMessageToHistory(message);
            }

            return null;

        } else if (keyCode == Keyboard.KEY_UP) {
            return this.getMessageFromHistory(true);

        } else if (keyCode == Keyboard.KEY_DOWN) {
            return this.getMessageFromHistory(false);
        }

        return null;
    }

    private void drawButton(int position, String text, int startX, int startY, boolean hovered) {
        int offset = (84 * position);

        this.drawOutlinedRectangle(startX + offset, startY, 80 + (position == 2 ? 40 : 0), 20, 1, hovered ? this.hoveredFillColor.getValueRainbow().getRGB() : this.fillColor.getValueRainbow().getRGB(), this.outlineColor.getValueRainbow().getRGB(), true);
        this.drawCenteredString(text, startX + (position == 2 ? 60 : 40) + offset, startY + 6, this.textColor.getValueRainbow().getRGB());
    }

    private boolean buttonHovered(int position, int startX, int startY, int mouseX, int mouseY) {
        int offset = (84 * position);

        return this.isHovered(startX + offset, startY, startX + offset + 80 + (position == 2 ? 40 : 0), startY + 20, mouseX, mouseY);
    }

    private void saveToClipboard(String message) {
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();

        if (clipboard != null) {
            clipboard.setContents(new StringSelection(message), null);
        }
    }

    private String getFromClipboard(boolean dot) {
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();

        if (clipboard != null) {
            try {
                String result = clipboard.getData(DataFlavor.stringFlavor).toString();

                if (result != null && dot) {
                    result = result.replace(".", " (dot) ");
                }

                return result;

            } catch (Exception ignored) {
                this.getTensorLogger().log("Failed to get message in clipboard!", TensorLogger.Level.WARN);
                return null;
            }
        }

        return null;
    }

    private void addMessageToHistory(String message) {
        this.history.add(message);
        this.currentHistoryString = null;
    }

    private String getMessageFromHistory(boolean up) {
        if (!this.saveHistory.getValue() || this.history.isEmpty()) {
            return null;
        }

        if (this.currentHistoryString == null) {
            String last = this.history.get(this.history.size() - 1);
            this.currentHistoryString = last;
            return last;
        }

        int pos = this.history.indexOf(this.currentHistoryString);

        if (pos == -1) {
            String last = this.history.get(this.history.size() - 1);
            this.currentHistoryString = last;
            return last;
        }

        int newPos = pos + (up ? -1 : 1);

        if (newPos < 0) {
            newPos = 0;

        } else if (newPos >= this.history.size()) {
            newPos = this.history.size() - 1;
        }

        String posed = this.history.get(newPos);
        this.currentHistoryString = posed;
        return posed;
    }
}
