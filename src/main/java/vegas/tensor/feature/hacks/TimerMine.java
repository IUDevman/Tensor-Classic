package vegas.tensor.feature.hacks;

import vegas.tensor.backend.events.variable.BlockBreakPacketEvent;
import vegas.tensor.backend.mixins.accessors.MinecraftAccessor;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.helpers.block.BlockList;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.setting.settings.IntegerSetting;

/**
 * @author Hoosiers
 * @since 03-28-2026
 */

@Hack.Info(name = "TimerMine", category = Category.Player, description = "Speeds up the client tick rate, but only when you are mining.")
public final class TimerMine extends Hack {

    public final IntegerSetting ticksPerSecond = new IntegerSetting("Ticks Per Sec.", 35, 20, 40, "Ticks Per Second", "How fast should the tick rate be. Vanilla is 20 ticks per second.");
    public final IntegerSetting shutOffAfter = new IntegerSetting("Shutoff Ticks", 20, 1, 80, "Ticks", "Hardcoded time until going back to normal TPS after triggering.");

    private final BlockList INSTANT_BLOCKS = new BlockList(BlockList.BREAK_INSTANT());
    private final BlockList BLOCKED_BLOCKS = new BlockList(BlockList.NUKER_BLOCKLIST());

    @Override
    public void onDisable(boolean isNull) {
        if (!isNull) {
            ((MinecraftAccessor) this.getMinecraft()).tensor_getTimer().ticksPerSecond = this.getDefaultTPS();
        }
    }

    private int ticksSinceBreakStart = 0;

    @Override
    public void onClientTick() {
        this.ticksSinceBreakStart++;

        if (this.ticksSinceBreakStart >= this.shutOffAfter.getValue()) {
            ((MinecraftAccessor) this.getMinecraft()).tensor_getTimer().ticksPerSecond = this.getDefaultTPS();
        }
    }

    @SuppressWarnings("unused")
    private final EventAction<BlockBreakPacketEvent> blockBreakPacketEventAction = this.addHackEventAction(new EventAction<>(BlockBreakPacketEvent.class, event -> {
        int status = event.packet.status;

        if (status == 0) {
            int blockID = this.getWorld().getBlockId(event.packet.xPosition, event.packet.yPosition, event.packet.zPosition);

            if (this.INSTANT_BLOCKS.containsBlock(blockID) || this.BLOCKED_BLOCKS.containsBlock(blockID)) {
                return;
            }

            ((MinecraftAccessor) this.getMinecraft()).tensor_getTimer().ticksPerSecond = this.ticksPerSecond.getValue();
        } else {
            ((MinecraftAccessor) this.getMinecraft()).tensor_getTimer().ticksPerSecond = this.getDefaultTPS();
        }

        this.ticksSinceBreakStart = 0;
    }));

    private float getDefaultTPS() {
        Timer timer = this.getHackManager().getHack(Timer.class);

        if (timer.isEnabled()) {
            return timer.ticksPerSecond.getValue();
        }

        return 20.0F;
    }
}
