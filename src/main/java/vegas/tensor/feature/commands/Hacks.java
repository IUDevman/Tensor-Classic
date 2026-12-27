package vegas.tensor.feature.commands;

import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.command.Command;

import java.util.ArrayList;

/**
 * @author Hoosiers
 * @since 03-19-2026
 */

public final class Hacks implements Command {

    @Override
    public String getName() {
        return "Hacks";
    }

    @Override
    public String[] getAcceptedNames() {
        return new String[]{
                this.getName(),
                "HackList",
                "Hack",
                "Module",
                "Modules",
                "ModuleList"
        };
    }

    @Override
    public String getRegex() {
        return "{name} {page}";
    }

    @Override
    public String getDescription() {
        return "Returns the list of available hacks (" + ChatColor.GREEN.text() + "Enabled" + ChatColor.DEFAULT.text() + "/" + ChatColor.RED.text() + "Disabled" + ChatColor.DEFAULT.text() + ").";
    }

    @Override
    public void onCommand(String[] ARGS) {
        int pageToSend = 1;

        if (ARGS != null && ARGS.length >= 1) {
            String pageText = ARGS[0];

            if (pageText != null && !pageText.equalsIgnoreCase(" ")) {
                try {
                    pageToSend = Integer.parseInt(pageText);

                } catch (Exception ignored) {
                    this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to list hacks (invalid page value inputted)!");
                    return;
                }

                if (pageToSend < 1) {
                    this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to list hacks (page value less than 1)!");
                    return;
                }
            }
        }

        ArrayList<String> HACKS = new ArrayList<>();

        this.getHackManager().getHacks().forEach(hack -> HACKS.add((hack.isEnabled() ? ChatColor.GREEN.text() : ChatColor.RED.text()) + hack.NAME + ChatColor.DEFAULT.text()));

        int size = HACKS.size();

        double pages = size / 50d;
        int maxPages = (int) Math.ceil(pages);

        if (pageToSend > maxPages) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to list hacks (page value greater than max page '" + ChatColor.AQUA.text() + maxPages + ChatColor.RED.text() + "'!");
            return;
        }

        String MESSAGE_PRE = this.getName() + " (" + ChatColor.AQUA.text() + this.getHackManager().getHacks().size() + ChatColor.DEFAULT.text() + ") (" + ChatColor.YELLOW.text() + "Page " + pageToSend + "/" + maxPages + ChatColor.DEFAULT.text() + "): ";

        StringBuilder hacksCombined = new StringBuilder(MESSAGE_PRE);

        int start = pageToSend == 1 ? 0 : 50 * (pageToSend - 1);
        int end = start + 50;

        if (end > size) {
            end = size;
        }

        for (int i = start; i < end; i++) {
            hacksCombined.append(HACKS.get(i)).append(", ");
        }

        String combined = hacksCombined.toString();

        combined = combined.substring(0, combined.length() - 2) + ".";

        this.sendClientMessageWithHeader(combined);
    }
}
