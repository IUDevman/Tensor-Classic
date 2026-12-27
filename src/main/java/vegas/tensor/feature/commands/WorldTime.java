package vegas.tensor.feature.commands;

import vegas.tensor.misc.helpers.text.ChatColor;
import vegas.tensor.misc.imp.command.SimpleCallableCommand;

/**
 * @author Hoosiers
 * @since 12-20-2026
 */

public final class WorldTime extends SimpleCallableCommand {

    @Override
    public String getName() {
        return "WorldTime";
    }

    @Override
    public String[] getAcceptedNames() {
        return new String[]{
                this.getName(),
                "Time",
                "WT",
                "Clock"
        };
    }

    @Override
    public String getDescription() {
        return "Gives the current world time.";
    }

    @Override
    public void onCommandTriggered() {
        long worldTime = this.getWorld().getWorldTime();

        long ticks = worldTime % 24000L;
        long shiftedTicks = (ticks + 6000L) % 24000L;

        int hours24 = (int) (shiftedTicks / 1000L);
        int minutes = (int) ((shiftedTicks % 1000L) * 60L / 1000L);

        String period = (hours24 >= 12) ? "pm" : "am";
        int hours12 = hours24 % 12;

        if (hours12 == 0) {
            hours12 = 12;
        }

        String formatted = String.format("%d:%02d%s", hours12, minutes, period);

        this.sendClientMessageWithHeader(this.getName() + ": The time is currently " + ChatColor.AQUA.text() + formatted + ChatColor.DEFAULT.text() + " (" + ChatColor.LIGHT_GRAY.text() + ticks + " ticks" + ChatColor.DEFAULT.text() + ").");
    }
}
