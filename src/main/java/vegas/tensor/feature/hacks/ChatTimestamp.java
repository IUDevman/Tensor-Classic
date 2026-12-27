package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.variable.ChatReceivedEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.EventPriority;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.BooleanSetting;
import vegas.tensor.misc.imp.setting.settings.EnumSetting;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author Hoosiers
 * @since 04-11-2026
 */

@Hack.Info(name = "ChatTimestamp", category = Category.Misc, description = "Applies a client-sided timestamp of the time messages were send/received.")
public final class ChatTimestamp extends Hack {

    public final EnumSetting format = new EnumSetting("Format", Format.Hour24$Min$Sec, new String[]{
            "This sets the format for the time displayed.",
            "Hour24:Min® Example '15:45'.",
            "Hour24:Min:Sec® Example '15:45:11'.",
            "Hour12:Min® Example '8:12'.",
            "Hour12:Min:Sec® Example '8:12:36'.",
            "Hour12:Min:XX® Example '2:58 PM'.",
            "Hour12:Min:Sec:XX® Example '2:58:16 PM'."
    });
    public final EnumSetting separator = new EnumSetting("Separator", Separator.Brackets, new String[]{
            "This sets what characters encapsulate the timestamp.",
            "Left Arrow® <D/T>.",
            "Right Arrow® >D/T<.",
            "Line® |D/T|.",
            "Brackets® [D/T].",
            "Curly_Brackets® {D/T}.",
            "None® No encapsulation."
    });
    public final BooleanSetting space = new BooleanSetting("Spaced", true, "Enable to put a space between timestamp and the message.");
    public final EnumSetting dateColor = new EnumSetting("Date Color", ChatColor.RED, new String[]{
            "This sets the text color for the date/time part."
    });
    public final EnumSetting separatorColor = new EnumSetting("Sep Color", ChatColor.LIGHT_GRAY, new String[]{
            "This sets the text color for the separator part."
    });

    private String messageCutPrev = "";
    private String colorPrev = "";
    private int prevLength = 0;

    @Override
    public void onDisable(boolean isNull) {
        this.messageCutPrev = "";
        this.colorPrev = "";
        this.prevLength = 0;
    }

    @Override
    public void onClientTick() {
        if (this.messageCutPrev != "" && this.prevLength < 320) {
            String leftSeparator = this.getSeparator(true);

            String dateFormat = this.getDateFormat();
            SimpleDateFormat format = new SimpleDateFormat(dateFormat);
            String timeStamp = format.format(new Date());

            String rightSeparator = this.getSeparator(false);

            this.sendMessageWithLinesColor(((ChatColor) this.separatorColor.getValue()).text()
                    + leftSeparator + ((ChatColor) this.dateColor.getValue()).text()
                    + timeStamp + ((ChatColor) this.separatorColor.getValue()).text()
                    + rightSeparator + (this.space.getValue() ? " " : "") + ChatColor.DEFAULT.text()
                    + this.colorPrev + this.messageCutPrev);

            this.messageCutPrev = "";
            this.colorPrev = "";
            this.prevLength = 0;
        }
    }

    @SuppressWarnings("unused")
    private final EventAction<ChatReceivedEvent> chatReceivedEventAction = this.addHackEventAction(new EventAction<>(ChatReceivedEvent.class, EventPriority.Lowest, event -> {
        this.prevLength = this.getFontRenderer().getStringWidth(event.message);

        if (this.messageCutPrev != "") {

            if (event.message.startsWith(">")) {
                String first = event.message.substring(0, 1);
                String rest = event.message.substring(1);
                event.message = first + this.messageCutPrev + rest;

            } else if (event.message.startsWith("§") && event.message.length() > 1) {
                String first = event.message.substring(0, 2);
                String rest = event.message.substring(2);
                event.message = first + this.messageCutPrev + rest;

            } else {
                event.message = this.messageCutPrev + event.message;
            }

            this.messageCutPrev = "";
        }

        String leftSeparator = this.getSeparator(true);

        String dateFormat = this.getDateFormat();
        SimpleDateFormat format = new SimpleDateFormat(dateFormat);
        String timeStamp = format.format(new Date());

        String rightSeparator = this.getSeparator(false);

        if (event.message.startsWith(">")) {
            this.colorPrev = ">";

        } else {
            int firstMessageColor = event.message.lastIndexOf('§') + 1;

            String previousMessageColor = "";

            if (firstMessageColor != 0 && firstMessageColor != event.message.length()) {
                this.colorPrev = "§" + event.message.charAt(firstMessageColor);

            } else {
                this.colorPrev = "";
            }
        }

        event.message = ((ChatColor) this.separatorColor.getValue()).text()
                + leftSeparator + ((ChatColor) this.dateColor.getValue()).text()
                + timeStamp + ((ChatColor) this.separatorColor.getValue()).text()
                + rightSeparator + (this.space.getValue() ? " " : "") + ChatColor.DEFAULT.text()
                + event.message;

        if (this.getFontRenderer().getStringWidth(event.message) > 320) {

            int firstEnd = 1;

            while (firstEnd < event.message.length() && this.getFontRenderer().getStringWidth(event.message.substring(0, firstEnd + 1)) <= 320) {
                firstEnd++;
            }

            String cutMessage = event.message.substring(0, firstEnd);
            this.messageCutPrev = event.message.substring(firstEnd);
            event.message = cutMessage;
        } else {
            this.messageCutPrev = "";
        }

        event.cancel();
    }));

    public void handleCustomMessages(String message) {
        String leftSeparator = this.getSeparator(true);

        String dateFormat = this.getDateFormat();
        SimpleDateFormat format = new SimpleDateFormat(dateFormat);

        String rightSeparator = this.getSeparator(false);

        String remaining = message;
        String activeColor = "";

        while (!remaining.isEmpty()) {
            String timeStamp = format.format(new Date());

            String prefix = ((ChatColor) this.separatorColor.getValue()).text()
                    + leftSeparator + ((ChatColor) this.dateColor.getValue()).text()
                    + timeStamp + ((ChatColor) this.separatorColor.getValue()).text()
                    + rightSeparator + (this.space.getValue() ? " " : "") + ChatColor.DEFAULT.text();

            String lineWithPrefix = prefix + activeColor + remaining;

            if (this.getFontRenderer().getStringWidth(lineWithPrefix) <= 320) {
                this.sendMessageWithLinesColor(lineWithPrefix);
                break;
            }

            int cutIndex = prefix.length() + activeColor.length() + 1;

            while (cutIndex < lineWithPrefix.length() && this.getFontRenderer().getStringWidth(lineWithPrefix.substring(0, cutIndex + 1)) <= 320) {
                cutIndex++;
            }

            String cutLine = lineWithPrefix.substring(0, cutIndex);
            this.sendMessageWithLinesColor(cutLine);

            if (remaining.startsWith(">") && activeColor.isEmpty()) {
                activeColor = ">";

            } else {
                int lastColorIdx = cutLine.lastIndexOf('§');

                if (lastColorIdx != -1 && lastColorIdx + 1 < cutLine.length()) {
                    activeColor = "§" + cutLine.charAt(lastColorIdx + 1);
                }
            }

            remaining = lineWithPrefix.substring(cutIndex);
        }
    }

    private String getDateFormat() {
        switch ((Format) this.format.getValue()) {
            case Hour24$Min:
                return "K:mm";
            case Hour24$Min$Sec:
                return "K:mm:ss";
            case Hour12$Min:
                return "h:mm";
            case Hour12$Min$Sec:
                return "h:mm:ss";
            case Hour12$Min$XX:
                return "h:mm a";
            default:
                return "h:mm:ss a";
        }
    }

    private String getSeparator(boolean left) {
        switch ((Separator) this.separator.getValue()) {
            case Line:
                return "|";
            case Left_Arrow:
                if (left) return ">";
                else return "<";
            case Right_Arrow:
                if (left) return "<";
                else return ">";
            case Brackets:
                if (left) return "[";
                else return "]";
            case Curly_Brackets:
                if (left) return "{";
                else return "}";
            default:
                return "";
        }
    }

    private enum Format {
        Hour24$Min,
        Hour24$Min$Sec,
        Hour12$Min,
        Hour12$Min$Sec,
        Hour12$Min$XX,
        Hour12$Min$Sec$XX
    }

    private enum Separator {
        Left_Arrow,
        Right_Arrow,
        Line,
        Brackets,
        Curly_Brackets,
        None
    }
}
