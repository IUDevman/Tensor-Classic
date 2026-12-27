package vegas.tensor.feature.commands;

import vegas.tensor.feature.hacks.Commands;
import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.command.Command;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.*;

import java.util.ArrayList;

/**
 * @author Hoosiers
 * @since 03-20-2026
 */

public final class Setting implements Command {

    @Override
    public String getName() {
        return "Setting";
    }

    @Override
    public String[] getAcceptedNames() {
        return new String[]{
                this.getName(),
                "HackSetting",
                "HackSettings",
                "HacksSetting",
                "HacksSettings",
                "HackSet",
                "HacksSet",
                "Set"
        };
    }

    @Override
    public String getRegex() {
        return "{name} {hack} {list/setting_name} {value;$use$_$for$spaces$and$r_g_b_a/rainbow$for$colors}";
    }

    @Override
    public String getDescription() {
        return "Sets setting values (or gives list) for specified hack. Use " + this.getHackManager().getHack(Commands.class).prefix.getValue() + "Options to change hack options.";
    }

    @Override
    public void onCommand(String[] ARGS) {

        if (ARGS == null || ARGS.length == 0) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to modify setting for hack (no hack name inputted)!");
            return;
        }

        String firstEntry = ARGS[0];

        if (firstEntry == null || firstEntry.equalsIgnoreCase(" ")) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to modify setting for hack (no hack name inputted)!");
            return;
        }

        Hack hack = this.getHackManager().getHack(firstEntry);

        if (hack == null) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to find hack '" + ChatColor.AQUA.text() + firstEntry + ChatColor.RED.text() + "' for settings!");
            return;
        }

        if (ARGS.length == 1) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to find settings for hack'" + ChatColor.AQUA.text() + hack.NAME + ChatColor.RED.text() + "' (no setting name or 'list' inputted)");
            return;
        }

        String secondEntry = ARGS[1];

        if (secondEntry == null || secondEntry.equalsIgnoreCase(" ")) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to find settings for hack'" + ChatColor.AQUA.text() + hack.NAME + ChatColor.RED.text() + "' (invalid setting name inputted)");
            return;
        }

        if (hack.getSettings().isEmpty()) {
            this.sendClientMessageWithHeader(ChatColor.DEFAULT.text() + this.getName() + ": Hack '" + ChatColor.AQUA.text() + hack.NAME + ChatColor.DEFAULT.text() + "' does not have any settings!");
            return;
        }

        if (secondEntry.equalsIgnoreCase("list")) {
            ArrayList<String> settings = new ArrayList<>();

            hack.getSettings().forEach(setting -> {

                if (!setting.isHiddenInGUIAndCommands()) {
                    settings.add(setting.getName() + " (" + ChatColor.AQUA.text() + setting.getValue().getClass().getSimpleName() + ChatColor.DEFAULT.text() + " value = " + setting.getValueString(true) + ChatColor.DEFAULT.text() + ")");
                }
            });

            this.sendClientMessageWithHeader(ChatColor.DEFAULT.text() + this.getName() + ": Hack '" + ChatColor.AQUA.text() + hack.NAME + ChatColor.DEFAULT.text() + "' settings list: " + settings);
            return;
        }

        vegas.tensor.misc.imp.setting.Setting<?> setting = hack.getSettings().stream().filter(setting1 -> setting1.getName().equalsIgnoreCase(secondEntry.replace("_", " "))).findFirst().orElse(null);

        if (setting == null || setting.isHiddenInGUIAndCommands()) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to find setting '" + ChatColor.AQUA.text() + secondEntry + ChatColor.RED.text() + "' for hack'" + ChatColor.AQUA.text() + hack.NAME + ChatColor.RED.text() + "' (setting not found for name)!");
            return;
        }

        if (setting instanceof BlockListSetting) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to modify setting '" + ChatColor.AQUA.text() + setting.getName() + ChatColor.RED.text() + "' for hack'" + ChatColor.AQUA.text() + hack.NAME + ChatColor.RED.text() + "' (can not modify BlockListSetting with command - use ClickGUI)!");
            return;
        }

        if (setting instanceof EntityTypeListSetting) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to modify setting '" + ChatColor.AQUA.text() + setting.getName() + ChatColor.RED.text() + "' for hack'" + ChatColor.AQUA.text() + hack.NAME + ChatColor.RED.text() + "' (can not modify EntityTypeListSetting with command - use ClickGUI)!");
            return;
        }

        if (setting instanceof WaypointListSetting) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to modify setting '" + ChatColor.AQUA.text() + setting.getName() + ChatColor.RED.text() + "' for hack'" + ChatColor.AQUA.text() + hack.NAME + ChatColor.RED.text() + "' (can not modify WaypointListSetting with command - use ClickGUI)!");
            return;
        }

        if (setting instanceof GeneralButtonSetting) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to modify setting '" + ChatColor.AQUA.text() + setting.getName() + ChatColor.RED.text() + "' for hack'" + ChatColor.AQUA.text() + hack.NAME + ChatColor.RED.text() + "' (can not modify ButtonSetting with command - use ClickGUI)!");
            return;
        }

        if (setting instanceof PacketTypeListSetting) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to modify setting '" + ChatColor.AQUA.text() + setting.getName() + ChatColor.RED.text() + "' for hack'" + ChatColor.AQUA.text() + hack.NAME + ChatColor.RED.text() + "' (can not reset PacketTypeListSetting with command - use ClickGUI)!");
            return;
        }

        if (setting instanceof SpammerListSetting) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to modify setting '" + ChatColor.AQUA.text() + setting.getName() + ChatColor.RED.text() + "' for hack'" + ChatColor.AQUA.text() + hack.NAME + ChatColor.RED.text() + "' (can not reset SpammerListSetting with command - use ClickGUI)!");
            return;
        }

        if (setting instanceof ItemListSetting) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to modify setting '" + ChatColor.AQUA.text() + setting.getName() + ChatColor.RED.text() + "' for hack'" + ChatColor.AQUA.text() + hack.NAME + ChatColor.RED.text() + "' (can not modify ItemListSetting with command - use ClickGUI)!");
            return;
        }

        if (ARGS.length == 2) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to modify setting '" + ChatColor.AQUA.text() + setting.getName() + ChatColor.RED.text() + "' for hack'" + ChatColor.AQUA.text() + hack.NAME + ChatColor.RED.text() + "' (no setting value inputted)!");
            return;
        }

        String thirdEntry = ARGS[2];

        if (thirdEntry == null || thirdEntry.equalsIgnoreCase(" ")) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to modify setting '" + ChatColor.AQUA.text() + setting.getName() + ChatColor.RED.text() + "' for hack'" + ChatColor.AQUA.text() + hack.NAME + ChatColor.RED.text() + "' (no setting value inputted)!");
            return;
        }

        try {
            setting.setValueFromString(thirdEntry);

            this.sendClientMessageWithHeader(ChatColor.DEFAULT.text() + this.getName()
                    + ": Hack '" + ChatColor.AQUA.text() + hack.NAME + ChatColor.DEFAULT.text()
                    + "' setting '" + ChatColor.AQUA.text() + setting.getName() + ChatColor.DEFAULT.text()
                    + "' " + setting.getValueTypeName() + " value set to '" + ChatColor.AQUA.text()
                    + setting.getValueString(true) + ChatColor.DEFAULT.text() + "'!");

        } catch (Exception ignored) {
            this.sendClientMessageWithHeader(ChatColor.RED.text() + this.getName() + ": Failed to set hack '" + ChatColor.AQUA.text() + hack.NAME + "' setting '" + ChatColor.AQUA.text() + setting.getName() + ChatColor.RED.text() + "' (invalid setting value '" + ChatColor.AQUA.text() + thirdEntry + ChatColor.RED.text() + "' inputted)!");
        }
    }
}
