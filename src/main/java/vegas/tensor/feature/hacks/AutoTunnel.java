package vegas.tensor.feature.hacks;

import net.minecraft.src.*;
import org.lwjgl.input.Keyboard;
import vegas.tensor.backend.events.constant.ChangeWorldEvent;
import vegas.tensor.backend.events.constant.MovementClipEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.helpers.block.BlockCoords;
import vegas.tensor.misc.helpers.block.BlockList;
import vegas.tensor.misc.helpers.block.BoxPos;
import vegas.tensor.misc.helpers.rotation.RotationPriority;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.hack.render.Render3DHack;
import vegas.tensor.misc.imp.hack.render.RenderOrder;
import vegas.tensor.misc.imp.setting.settings.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author Hoosiers
 * @since 12-19-2026
 */

@Hack.Info(name = "AutoTunnel", category = Category.Player, description = "Automatically mines a tunnel in front of you.")
public final class AutoTunnel extends Render3DHack {

    @Override
    public RenderOrder getRenderOrder() {
        return RenderOrder.AutoTunnel;
    }

    @Override
    public boolean shouldDisableOnCloseGame() {
        return true;
    }

    @Override
    public boolean shouldDisableOnDeath() {
        return true;
    }

    @Override
    public boolean shouldDisableOnWorldChange() {
        return this.disableOnDisconnect.getValue();
    }

    public final BooleanSetting disableOnDisconnect = new BooleanSetting("Disable on Disconnect", false, "Enable to disable this hack if you disconnect from the server. Also effects world change.");
    public final BooleanSetting walk = new BooleanSetting("Walk", true, "Enable to automatically walk forward while building tunnel.") {

        @Override
        public void setValue(Boolean VALUE) {
            super.setValue(VALUE);

            if (this.failsNullCheck()) {
                return;
            }

            if (this.getValue()) {
                return;
            }

            AutoTunnel autoTunnel = this.getHackManager().getHack(AutoTunnel.class);

            if (autoTunnel != null && autoTunnel.isEnabled() && autoTunnel.shouldWalk()) {
                autoTunnel.stopWalk();
            }
        }
    };
    public final BooleanSetting safeWalk = new BooleanSetting("Safe Walk", true, "Prevents the player from falling off of ledges. Is useful if you run out of blocks.");
    public final BooleanSetting hoverPortals = new BooleanSetting("Hover Portals", true, "Enable to hover over portals that are below your feet while tunneling. Fixes a very edge-case.");
    public final BooleanSetting placeBlocks = new BooleanSetting("Place Blocks", true, "Enable to place blocks down at your feet.");
    public final BooleanSetting lockYaw = new BooleanSetting("Lock Yaw", true, "Enable to lock your yaw rotation to a defined position.");
    public final EnumSetting yawMode = new EnumSetting("Yaw Mode", YawMode.Cardinal_45, new String[]{
            "This sets the direction your rotation will be locked to.",
            "Input® The angle defined in Input Value.",
            "Cardinal 45® The closest 45 degree angle.",
            "Cardinal 90® The closest 90 degree angle."
    });
    public final IntegerSetting value = new IntegerSetting("Input Value", 180, 0, 360, "Degrees", "The defined degree value to lock your rotation at.");
    public final IntegerSetting height = new IntegerSetting("Height", 2, 2, 4, "Blocks", "How tall of an tunnel the hack should mine.");
    public final IntegerSetting depth = new IntegerSetting("Depth", 2, 1, 3, "Blocks", "How deep of an area the hack should find to mine.");
    public final EnumSetting width = new EnumSetting("Width", Width.Single, new String[]{
            "This is how wide the tunnel should be.",
            "Single® Only mines a tunnel a single block wide.",
            "Triple® Mines a tunnel 3 blocks wide."
    });
    public final BooleanSetting comparePrev = new BooleanSetting("Compare Previous", true, "Keep this enabled to prevent double hits. Basically this causes already mined blocks to be ignored for a bit.");
    public final EnumSetting comparePrevMode = new EnumSetting("Previous Clearing Mode", ClearingMode.Advanced, new String[]{
            "This handles how queued break requests are removed. I would not suggest changing this.",
            "Lazy® Removes attacked blocks after a tick.",
            "Advanced® Removes attacked blocks after a tick but confirms they are broken."
    });
    public final IntegerSetting delay = new IntegerSetting("Tick Delay", 4, 0, 20, "Ticks", "How much time between breaking batches of targeted blocks.");
    public final DoubleSetting vanillaMultiplier = new DoubleSetting("Vanilla Multiplier", 1.00, 0.60, 1.00, 2, "None", "Multiplier to increase speed of mining blocks. Lower values are faster.");
    public final EnumSetting bptMode = new EnumSetting("Blocks Per Tick", BPTMode.Single, new String[]{
            "Defines the number of blocks to break per tick.",
            "Single® Recommended in NoCheat servers with blocks that take time to break. Only breaks one at a time.",
            "All® Breaks all targeted blocks at once. Really only useful for instantly broken blocks like flowers and crops.",
            "Custom® Breaks the number of blocks at once as defined in the Custom BPT setting."
    });
    public final IntegerSetting customBPT = new IntegerSetting("Custom BPT", 5, 2, 50, "Blocks Per Tick", "Defined value for how many blocks to break/place at a time.");
    public final BooleanSetting rotate = new BooleanSetting("Rotate", true, "Enable to adjust the players rotation to where you are placing. Managed by the global Rotation hack.");
    public final BooleanSetting swing = new BooleanSetting("Swing", true, "Swings the player's arm every time a block is hit.");
    public final BooleanSetting swap = new BooleanSetting("Swap", true, "Enables the hack to swap your held item to the best to mine targeted blocks.");
    public final EnumSetting placeSwap = new EnumSetting("Place Swap To", SwapStrategy.First, new String[]{
            "This defines how the hack should swap to blocks. The hack will never swap to a block type defined in the Ignore Item List.",
            "First® Hack swaps to the first available block in the inventory (0 -> 8 slots).",
            "Defined® Hack swaps to the slot defined in the setting below.",
            "Filter® Hack swaps to slots containing blocks defined in the Filter Item List."
    });
    public final IntegerSetting swapDefined = new IntegerSetting("Defined Slot", 1, 0, 8, "Slot", "What defined slot should the hack find blocks to place.");
    public final BlockListSetting swapList = new BlockListSetting("Filter Item List", new BlockList(BlockList.CUSTOM()), "Set types of blocks to place.");
    public final BlockListSetting ignoreList = new BlockListSetting("Ignore Item List", new BlockList(BlockList.SCAFFOLD_BLOCKLIST()), "Set types of blocks to NOT place.");
    public final BooleanSetting swapBack = new BooleanSetting("Swap Back", false, "Allow the hack to swap your hand back to the previous slot if swapped.");
    public final BooleanSetting esp = new BooleanSetting("ESP", true, "Renders boxes around targeted blocks.");
    public final EnumSetting renderMode = new EnumSetting("ESP Mode", RenderMode.Fill, new String[]{
            "This is how the render will look.",
            "Outline® Draws a box around the edges.",
            "Fill® Draws a shaded box.",
            "Both® Draws a shaded box with outlined edges."
    });
    public final BooleanSetting mergeFaces = new BooleanSetting("Merge Faces", true, "Merges the faces of nearby targeted block ESP into one.");
    public final IntegerSetting lineWidth = new IntegerSetting("Line Width", 2, 1, 5, "None", "How thick the outline line should be.");
    public final IntegerSetting fillAlpha = new IntegerSetting("Fill Alpha", 50, 0, 255, "None", "How transparent the render should be. Lower values = more transparent.");
    public final ColorSetting breakColor = new ColorSetting("Break Color", new Color(255, 0, 0, 255), "Sets the color of the render for targeted blocks to break.");
    public final ColorSetting placeColor = new ColorSetting("Place Color", new Color(0, 0, 255, 255), "Sets the color of the render for targeted areas to place.");

    private final ArrayList<BlockCoords> blocksToMine = new ArrayList<>();
    private final HashMap<BlockCoords, Thread> blocksBreakingVanilla = new HashMap<>();
    private final ArrayList<BlockCoords> queueToRemove = new ArrayList<>();
    private final ArrayList<BlockCoords> renderBlocksToMine = new ArrayList<>();
    private final ArrayList<BlockCoords> prevBlocksMinedVanilla = new ArrayList<>();
    private final ArrayList<BoxPos> blocksToPlace = new ArrayList<>();

    private final ArrayList<Thread> activeThreads = new ArrayList<>();

    private final ArrayList<int[]> problemPortals = new ArrayList<>();

    private final BlockList INSTANT_BLOCKS = new BlockList(BlockList.BREAK_INSTANT());
    private final BlockList BLOCKED_BLOCKS = new BlockList(BlockList.NUKER_BLOCKLIST());
    private final BlockList WALKABLE_BLOCKS = new BlockList(BlockList.TUNNEL_WALKABLE());
    private final BlockList TO_PLACE_BLOCKS = new BlockList(BlockList.SCAFFOLD_PLACEABLE());

    private int delayTicks = 0;
    private boolean shouldWalk = false;

    @Override
    public void onEnable(boolean isNull) {
        this.delayTicks = this.delay.getValue();
    }

    @Override
    public void onDisable(boolean isNull) {
        this.blocksToMine.clear();
        this.blocksBreakingVanilla.clear();
        this.queueToRemove.clear();
        this.renderBlocksToMine.clear();
        this.prevBlocksMinedVanilla.clear();
        this.blocksToPlace.clear();
        this.problemPortals.clear();

        this.activeThreads.forEach(Thread::interrupt);
        this.activeThreads.clear();

        if (isNull) {
            this.shouldWalk = false;

        } else {
            this.stopWalk();
        }
    }

    @Override
    public void onClientTick() {

        HephFreecam freecam = this.getHackManager().getHack(HephFreecam.class);

        boolean shouldFreecam = freecam != null && freecam.isEnabled();

        if (!this.problemPortals.isEmpty()) {
            ArrayList<int[]> toRemove = new ArrayList<>();

            this.problemPortals.forEach(ints -> {

                double diffX = shouldFreecam ? freecam.oldX - ints[0] : this.getPlayer().posX - ints[0];
                double diffY = shouldFreecam ? freecam.oldY - ints[1] : this.getPlayer().posY - ints[1];
                double diffZ = shouldFreecam ? freecam.oldZ - ints[2] : this.getPlayer().posZ - ints[2];

                if (this.getDistanceSq(diffX, diffY, diffZ) >= 64) {
                    toRemove.add(ints);
                }
            });

            if (!toRemove.isEmpty()) {
                this.problemPortals.removeAll(toRemove);
            }
        }

        if (shouldFreecam && this.shouldWalk) {
            this.stopWalk();
        }

        if (shouldFreecam) {
            if (!this.renderBlocksToMine.isEmpty()) {
                ArrayList<BlockCoords> toRemove = new ArrayList<>();

                this.renderBlocksToMine.forEach(blockCoords -> {

                    if (blockCoords.block.blockID != this.getWorld().getBlockId(blockCoords.x, blockCoords.y, blockCoords.z)) {
                        toRemove.add(blockCoords);
                    }
                });

                if (!toRemove.isEmpty()) {
                    this.renderBlocksToMine.removeAll(toRemove);

                    if (this.mergeFaces.getValue()) {
                        this.renderBlocksToMine.forEach(blockCoords -> blockCoords.updateNeighborMap(this.renderBlocksToMine));
                    }
                }
            }

            if (!this.blocksToPlace.isEmpty()) {
                ArrayList<BoxPos> toRemove = new ArrayList<>();

                this.blocksToPlace.forEach(boxPos -> {

                    int id = this.getWorld().getBlockId(boxPos.x, boxPos.y, boxPos.z);

                    if (id != 0 && !this.BLOCKED_BLOCKS.containsBlock(id)) {
                        toRemove.add(boxPos);
                    }
                });

                if (!toRemove.isEmpty()) {
                    this.blocksToPlace.removeAll(toRemove);

                    if (this.mergeFaces.getValue()) {
                        this.blocksToPlace.forEach(boxPos -> boxPos.updateNeighborMapFromArrayList(this.blocksToPlace));
                    }
                }
            }

            return;
        }

        if (this.lockYaw.getValue()) {
            float yaw = 0;

            switch ((YawMode) this.yawMode.getValue()) {
                case Input:
                    yaw = this.value.getValue();
                    break;
                case Cardinal_45:
                    yaw = this.cardinalPlayerYaw(45, false);
                    break;
                case Cardinal_90:
                    yaw = this.cardinalPlayerYaw(90, false);
                    break;
            }

            if (this.getPlayer().rotationYaw != yaw) {
                this.getPlayer().rotationYaw = yaw;
            }
        }

        if (this.walk.getValue() && this.shouldWalk) {
            if (this.getMinecraft().currentScreen == null) {
                this.updateAutoWalk(!Keyboard.isKeyDown(this.getMinecraft().gameSettings.keyBindBack.keyCode));

            } else {
                InventoryMove inventoryMove = this.getHackManager().getHack(InventoryMove.class);

                if (inventoryMove != null && inventoryMove.isEnabled() && !inventoryMove.shouldNotMove()) {
                    this.updateAutoWalk(!Keyboard.isKeyDown(this.getMinecraft().gameSettings.keyBindBack.keyCode));

                } else {
                    this.updateAutoWalk(true);
                }
            }
        }

        this.blocksToMine.clear();

        this.queueToRemove.forEach(blockCoords -> {

            Thread toInterrupt = this.blocksBreakingVanilla.get(blockCoords);

            if (toInterrupt != null) {
                toInterrupt.interrupt();
                this.activeThreads.remove(toInterrupt);
            }

            this.blocksBreakingVanilla.remove(blockCoords);
        });

        this.queueToRemove.clear();

        if (this.delayTicks >= this.delay.getValue()) {
            this.delayTicks = 0;

        } else {
            this.delayTicks++;

            if (this.mergeFaces.getValue()) {
                this.renderBlocksToMine.forEach(blockCoords -> blockCoords.updateNeighborMap(this.renderBlocksToMine));
            }

            return;
        }

        this.blocksToPlace.clear();

        int startX = MathHelper.floor_double(shouldFreecam ? freecam.oldX : this.getPlayer().posX);
        int startY = MathHelper.floor_double(shouldFreecam ? freecam.oldY : this.getPlayer().posY) - 1;
        int startZ = MathHelper.floor_double(shouldFreecam ? freecam.oldZ : this.getPlayer().posZ);
        float yaw = shouldFreecam ? freecam.oldYaw : this.getPlayer().rotationYaw;

        ArrayList<BlockCoords> blocksToMine = this.getBlocksToMine(startX, startY, startZ, yaw);

        blocksToMine.forEach(blockCoords -> {
            if (this.comparePrev.getValue() && !this.prevBlocksMinedVanilla.isEmpty()) {

                AtomicBoolean hasPrev = new AtomicBoolean(false);

                this.prevBlocksMinedVanilla.forEach(blockCoords1 -> {
                    if (!hasPrev.get() && blockCoords1.block == blockCoords.block) {
                        if (blockCoords1.x == blockCoords.x) {
                            if (blockCoords1.y == blockCoords.y) {
                                if (blockCoords1.z == blockCoords.z) {
                                    hasPrev.set(true);
                                }
                            }
                        }
                    }
                });

                if (hasPrev.get()) {
                    return;
                }
            }

            this.blocksToMine.add(blockCoords);
        });

        this.blocksToMine.sort(Comparator.comparing(blockCoords -> this.getDistance(blockCoords.x - startX, blockCoords.y - startY, blockCoords.z - startZ)));

        if (!this.prevBlocksMinedVanilla.isEmpty()) {

            if (!this.comparePrev.getValue()) {
                this.prevBlocksMinedVanilla.clear();
            } else {
                switch ((ClearingMode) this.comparePrevMode.getValue()) {
                    case Lazy:
                        this.prevBlocksMinedVanilla.clear();
                        break;
                    case Advanced:
                        ArrayList<BlockCoords> queueToRemovePrev = new ArrayList<>();

                        this.prevBlocksMinedVanilla.forEach(blockCoords -> {

                            if (!this.queueToRemove.contains(blockCoords)) {
                                queueToRemovePrev.add(blockCoords);
                            }
                        });

                        this.prevBlocksMinedVanilla.removeAll(queueToRemovePrev);
                        break;
                }
            }
        }

        if (this.blocksToMine.isEmpty()) {
            this.renderBlocksToMine.clear();

            this.blocksToPlace.addAll(this.getBlocksToPlace(startX, startY, startZ, yaw));

            if (!this.blocksToPlace.isEmpty() && this.placeBlocks.getValue()) {
                this.stopWalk();

                this.blocksToPlace.sort(Comparator.comparing(blockCoords -> this.getDistance(blockCoords.x - startX, blockCoords.y - startY, blockCoords.z - startZ)));

                int blocksToPlace = 1;

                if (this.bptMode.getValue().equals(BPTMode.All)) {
                    blocksToPlace = this.blocksToPlace.size();
                } else if (this.bptMode.getValue().equals(BPTMode.Custom)) {
                    blocksToPlace = this.customBPT.getValue() + 1;
                }

                if (blocksToPlace > this.blocksToPlace.size()) {
                    blocksToPlace = this.blocksToPlace.size();
                }

                for (int i = 0; i < blocksToPlace; i++) {
                    this.placeBlock(this.blocksToPlace.get(i));
                }

                if (this.mergeFaces.getValue()) {
                    this.blocksToPlace.forEach(boxPos -> boxPos.updateNeighborMapFromArrayList(this.blocksToPlace));
                }

            } else if (this.blocksToPlace.isEmpty() && this.walk.getValue()) {
                this.shouldWalk = true;
            }

            return;

        } else {
            this.stopWalk();
        }

        if (!this.blocksBreakingVanilla.isEmpty()) {
            this.renderBlocksToMine.clear();
            this.renderBlocksToMine.addAll(this.blocksToMine);

            if (this.mergeFaces.getValue()) {
                this.renderBlocksToMine.forEach(blockCoords -> blockCoords.updateNeighborMap(this.renderBlocksToMine));
            }

            return;
        }

        int blocksToBreak = 1;

        if (this.bptMode.getValue().equals(BPTMode.All)) {
            blocksToBreak = this.blocksToMine.size();
        } else if (this.bptMode.getValue().equals(BPTMode.Custom)) {
            blocksToBreak = this.customBPT.getValue() + 1;
        }

        if (blocksToBreak > this.blocksToMine.size()) {
            blocksToBreak = this.blocksToMine.size();
        }

        for (int i = 0; i < blocksToBreak; i++) {
            this.breakBlock(this.blocksToMine.get(i));
        }

        this.renderBlocksToMine.clear();
        this.renderBlocksToMine.addAll(this.blocksToMine);

        if (this.mergeFaces.getValue()) {
            this.renderBlocksToMine.forEach(blockCoords -> blockCoords.updateNeighborMap(this.renderBlocksToMine));
        }
    }

    @Override
    public void onRender3D(float renderPartialTicks) {
        if (!this.esp.getValue()) {
            return;
        }

        if (!this.renderBlocksToMine.isEmpty()) {
            this.renderBlocksToMine.forEach(blockCoords -> this.renderForBlock(blockCoords, this.mergeFaces.getValue()));

            this.blocksBreakingVanilla.keySet().forEach(blockCoords -> {

                if (!this.renderBlocksToMine.contains(blockCoords)) {
                    this.renderForBlock(blockCoords, false);
                }
            });
        }

        if (!this.placeBlocks.getValue()) {
            return;
        }

        if (!this.blocksToPlace.isEmpty()) {
            this.blocksToPlace.forEach(this::renderForBlock);
        }
    }

    @SuppressWarnings("unused")
    private final EventAction<ChangeWorldEvent> changeWorldEventAction = this.addHackEventAction(new EventAction<>(ChangeWorldEvent.class, event -> {
        this.blocksToMine.clear();
        this.blocksBreakingVanilla.clear();
        this.queueToRemove.clear();
        this.renderBlocksToMine.clear();
        this.prevBlocksMinedVanilla.clear();
        this.blocksToPlace.clear();
        this.problemPortals.clear();
        this.blocksToPlace.clear();

        this.activeThreads.forEach(Thread::interrupt);
        this.activeThreads.clear();

        this.delayTicks = this.delay.getValue();

        this.stopWalk();
    }));

    @SuppressWarnings("unused")
    private final EventAction<MovementClipEvent> movementClipEventAction = this.addHackEventAction(new EventAction<>(MovementClipEvent.class, event -> {
        if (this.safeWalk.getValue()) {
            event.cancel();
        }
    }));

    private ArrayList<BlockCoords> getBlocksToMine(int startX, int startY, int startZ, float yaw) {
        ArrayList<BlockCoords> toReturn = new ArrayList<>();

        ArrayList<int[]> toCheck = new ArrayList<>();

        for (int i = 0; i < this.height.getValue(); i++) {
            toCheck.add(new int[]{startX, startY + i, startZ});

            this.addAllNoDuplicates(this.getOffsetForDirection(startX, startY + i, startZ, yaw, true, this.depth.getValue()), toCheck);
        }

        toCheck.forEach(integers -> {

            int blockID = this.getWorld().getBlockId(integers[0], integers[1], integers[2]);

            if (blockID != 0 && !this.BLOCKED_BLOCKS.containsBlock(blockID) && !this.WALKABLE_BLOCKS.containsBlock(blockID)) {
                toReturn.add(new BlockCoords(true, Block.blocksList[blockID], integers[0], integers[1], integers[2]));
            }
        });

        toCheck.clear();

        this.addAllNoDuplicates(this.getOffsetForDirection(startX, startY - 1, startZ, yaw, true, this.depth.getValue()), toCheck);

        toCheck.forEach(integers -> {

            int blockID = this.getWorld().getBlockId(integers[0], integers[1], integers[2]);

            if (blockID != 0 && this.WALKABLE_BLOCKS.containsBlock(blockID) && blockID != Block.portal.blockID) {
                toReturn.add(new BlockCoords(true, Block.blocksList[blockID], integers[0], integers[1], integers[2]));
            }

            if (this.hoverPortals.getValue() && blockID == Block.portal.blockID) {
                this.problemPortals.add(integers);
            }
        });

        return toReturn;
    }

    private ArrayList<BoxPos> getBlocksToPlace(int startX, int startY, int startZ, float yaw) {
        ArrayList<BoxPos> toReturn = new ArrayList<>();

        ArrayList<int[]> toCheck = new ArrayList<>();

        toCheck.add(new int[]{startX, startY - 1, startZ});

        this.addAllNoDuplicates(this.getOffsetForDirection(startX, startY - 1, startZ, yaw, true, this.depth.getValue()), toCheck);

        toCheck.forEach(integers -> {
            int blockID = this.getWorld().getBlockId(integers[0], integers[1], integers[2]);

            if (blockID == 0 || this.TO_PLACE_BLOCKS.containsBlock(blockID)) {
                toReturn.add(new BoxPos(integers[0], integers[1], integers[2], true));
            }
        });

        return toReturn;
    }

    private ArrayList<int[]> getOffsetForDirection(int startX, int startY, int startZ, float yaw, boolean checkWidth, int depth) {
        ArrayList<int[]> toReturn = new ArrayList<>();

        int direction = MathHelper.floor_double((double) ((yaw * 8.0F) / 360.0F) + 0.5D) & 7;

        boolean shouldBeWide = checkWidth && this.width.getValue().equals(Width.Triple);

        switch (direction) {
            case 0:
                toReturn.add(new int[]{startX, startY, startZ + 1});

                if (shouldBeWide) {
                    toReturn.add(new int[]{startX - 1, startY, startZ + 1});
                    toReturn.add(new int[]{startX + 1, startY, startZ + 1});
                    toReturn.add(new int[]{startX - 1, startY, startZ});
                    toReturn.add(new int[]{startX + 1, startY, startZ});
                }

                if (depth > 1) {
                    for (int i = 1; i < depth; i++) {
                        this.addAllNoDuplicates(this.getOffsetForDirection(startX, startY, startZ + i, yaw, checkWidth, 1), toReturn);
                    }
                }

                break;

            case 1:
                toReturn.add(new int[]{startX - 1, startY, startZ});
                toReturn.add(new int[]{startX, startY, startZ + 1});
                toReturn.add(new int[]{startX - 1, startY, startZ + 1});

                if (shouldBeWide) {
                    toReturn.add(new int[]{startX + 1, startY, startZ});
                    toReturn.add(new int[]{startX, startY, startZ - 1});
                    toReturn.add(new int[]{startX - 1, startY, startZ - 1});
                    toReturn.add(new int[]{startX + 1, startY, startZ + 1});
                    toReturn.add(new int[]{startX - 2, startY, startZ - 1});
                    toReturn.add(new int[]{startX + 1, startY, startZ + 2});
                }

                if (depth > 1) {
                    for (int i = 1; i < depth; i++) {
                        this.addAllNoDuplicates(this.getOffsetForDirection(startX - i, startY, startZ + i, yaw, checkWidth, 1), toReturn);
                    }
                }

                break;

            case 2:
                toReturn.add(new int[]{startX - 1, startY, startZ});

                if (shouldBeWide) {
                    toReturn.add(new int[]{startX - 1, startY, startZ + 1});
                    toReturn.add(new int[]{startX - 1, startY, startZ - 1});
                    toReturn.add(new int[]{startX, startY, startZ + 1});
                    toReturn.add(new int[]{startX, startY, startZ - 1});
                }

                if (depth > 1) {
                    for (int i = 1; i < depth; i++) {
                        this.addAllNoDuplicates(this.getOffsetForDirection(startX - i, startY, startZ, yaw, checkWidth, 1), toReturn);
                    }
                }

                break;

            case 3:
                toReturn.add(new int[]{startX - 1, startY, startZ});
                toReturn.add(new int[]{startX, startY, startZ - 1});
                toReturn.add(new int[]{startX - 1, startY, startZ - 1});

                if (shouldBeWide) {
                    toReturn.add(new int[]{startX + 1, startY, startZ});
                    toReturn.add(new int[]{startX, startY, startZ + 1});
                    toReturn.add(new int[]{startX - 1, startY, startZ + 1});
                    toReturn.add(new int[]{startX + 1, startY, startZ - 1});
                    toReturn.add(new int[]{startX - 2, startY, startZ + 1});
                    toReturn.add(new int[]{startX + 1, startY, startZ - 2});
                }

                if (depth > 1) {
                    for (int i = 1; i < depth; i++) {
                        this.addAllNoDuplicates(this.getOffsetForDirection(startX - i, startY, startZ - i, yaw, checkWidth, 1), toReturn);
                    }
                }

                break;

            case 4:
                toReturn.add(new int[]{startX, startY, startZ - 1});

                if (shouldBeWide) {
                    toReturn.add(new int[]{startX + 1, startY, startZ - 1});
                    toReturn.add(new int[]{startX - 1, startY, startZ - 1});
                    toReturn.add(new int[]{startX + 1, startY, startZ});
                    toReturn.add(new int[]{startX - 1, startY, startZ});
                }

                if (depth > 1) {
                    for (int i = 1; i < depth; i++) {
                        this.addAllNoDuplicates(this.getOffsetForDirection(startX, startY, startZ - i, yaw, checkWidth, 1), toReturn);
                    }
                }

                break;

            case 5:
                toReturn.add(new int[]{startX + 1, startY, startZ});
                toReturn.add(new int[]{startX, startY, startZ - 1});
                toReturn.add(new int[]{startX + 1, startY, startZ - 1});

                if (shouldBeWide) {
                    toReturn.add(new int[]{startX - 1, startY, startZ});
                    toReturn.add(new int[]{startX, startY, startZ + 1});
                    toReturn.add(new int[]{startX + 1, startY, startZ + 1});
                    toReturn.add(new int[]{startX - 1, startY, startZ - 1});
                    toReturn.add(new int[]{startX + 2, startY, startZ + 1});
                    toReturn.add(new int[]{startX - 1, startY, startZ - 2});
                }

                if (depth > 1) {
                    for (int i = 1; i < depth; i++) {
                        this.addAllNoDuplicates(this.getOffsetForDirection(startX + i, startY, startZ - i, yaw, checkWidth, 1), toReturn);
                    }
                }

                break;

            case 6:
                toReturn.add(new int[]{startX + 1, startY, startZ});

                if (shouldBeWide) {
                    toReturn.add(new int[]{startX + 1, startY, startZ + 1});
                    toReturn.add(new int[]{startX + 1, startY, startZ - 1});
                    toReturn.add(new int[]{startX, startY, startZ + 1});
                    toReturn.add(new int[]{startX, startY, startZ - 1});
                }

                if (depth > 1) {
                    for (int i = 1; i < depth; i++) {
                        this.addAllNoDuplicates(this.getOffsetForDirection(startX + i, startY, startZ, yaw, checkWidth, 1), toReturn);
                    }
                }

                break;

            case 7:
                toReturn.add(new int[]{startX + 1, startY, startZ});
                toReturn.add(new int[]{startX, startY, startZ + 1});
                toReturn.add(new int[]{startX + 1, startY, startZ + 1});

                if (shouldBeWide) {
                    toReturn.add(new int[]{startX - 1, startY, startZ});
                    toReturn.add(new int[]{startX, startY, startZ - 1});
                    toReturn.add(new int[]{startX + 1, startY, startZ - 1});
                    toReturn.add(new int[]{startX - 1, startY, startZ + 1});
                    toReturn.add(new int[]{startX + 2, startY, startZ - 1});
                    toReturn.add(new int[]{startX - 1, startY, startZ + 2});
                }

                if (depth > 1) {
                    for (int i = 1; i < depth; i++) {
                        this.addAllNoDuplicates(this.getOffsetForDirection(startX + i, startY, startZ + i, yaw, checkWidth, 1), toReturn);
                    }
                }

                break;
        }

        return toReturn;
    }

    private void addAllNoDuplicates(ArrayList<int[]> toAdd, ArrayList<int[]> addTo) {
        toAdd.forEach(ints -> {

            AtomicBoolean dontAdd = new AtomicBoolean(false);

            addTo.forEach(ints1 -> {

                if (ints[0] == ints1[0] && ints[1] == ints1[1] && ints[2] == ints1[2]) {
                    dontAdd.set(true);
                }
            });

            if (!dontAdd.get()) {
                addTo.add(ints);
            }
        });
    }

    private void breakBlock(BlockCoords blockCoords) {
        if (this.INSTANT_BLOCKS.containsBlock(blockCoords.block)) {
            if (this.rotate.getValue()) {
                this.getRotationManager().addToRotationQueue(this.getRotationTo(blockCoords.x, blockCoords.y, blockCoords.z), RotationPriority.Nuker);
            }

            this.sendPacketBypass(new Packet14BlockDig(0, blockCoords.x, blockCoords.y, blockCoords.z, 0));

            if (this.swing.getValue()) {
                this.getPlayer().swingItem();
            }

            return;
        }

        Thread vanilla = new Thread(() -> {
            int prevItem = this.getInventory().currentItem;
            int newItem = this.swapFor(blockCoords.block, prevItem, this.swap.getValue(), this.INSTANT_BLOCKS);

            float blockStrength = blockCoords.block.blockStrength(this.getPlayer());

            if (newItem == 9 && blockCoords.block.getHardness() != 0.0F) {
                ItemStack itemStack9 = this.getInventory().getStackInSlot(9);

                if (itemStack9 != null) {
                    blockStrength = itemStack9.getStrVsBlock(blockCoords.block);
                }
            }

            if (blockStrength == 0) {
                return;
            }

            double time = Math.ceil(1 / blockStrength);

            double timeSeconds = time / 24;
            double timeMS = (timeSeconds * 1000) * this.vanillaMultiplier.getValue();

            if (this.rotate.getValue()) {
                this.getRotationManager().addToRotationQueue(this.getRotationTo(blockCoords.x, blockCoords.y, blockCoords.z), RotationPriority.Nuker);
            }

            boolean shears = false;

            if (this.checkForShearSwap(prevItem, newItem, blockCoords.block.blockID)) {
                this.sendPacketBypass(new Packet14BlockDig(0, blockCoords.x, blockCoords.y, blockCoords.z, 0));
                shears = true;

            } else {
                this.sendPacketBypass(new Packet14BlockDig(0, blockCoords.x, blockCoords.y, blockCoords.z, 0));
            }

            if (this.swing.getValue()) {
                this.getPlayer().swingItem();
            }

            this.swapBack(prevItem, newItem, this.swapBack.getValue());

            try {
                Thread.sleep((long) timeMS);
            } catch (Exception ignored) {

            }

            if (!shears) {
                if (this.rotate.getValue()) {
                    this.getRotationManager().addToRotationQueue(this.getRotationTo(blockCoords.x, blockCoords.y, blockCoords.z), RotationPriority.Nuker);
                }

                int prevItem1 = this.getInventory().currentItem;
                int newItem1 = this.swapFor(blockCoords.block, prevItem, this.swap.getValue(), this.INSTANT_BLOCKS);

                this.sendPacketBypass(new Packet14BlockDig(2, blockCoords.x, blockCoords.y, blockCoords.z, 0));

                if (this.swing.getValue()) {
                    this.getPlayer().swingItem();
                }

                this.swapBack(prevItem1, newItem1, this.swapBack.getValue());
            }

            this.prevBlocksMinedVanilla.add(blockCoords);
            this.queueToRemove.add(blockCoords);
        });

        vanilla.start();
        this.blocksBreakingVanilla.put(blockCoords, vanilla);
        this.activeThreads.add(vanilla);
    }

    private void placeBlock(BoxPos coords) {
        int prevItem = this.getInventory().currentItem;
        int swapSlot = this.getSwapSlot();
        boolean swapped = false;

        if (swapSlot != -1 && swapSlot != prevItem) {
            this.getInventory().currentItem = swapSlot;
            swapped = true;
        }

        ItemStack itemStack = this.getInventory().getCurrentItem();

        if (itemStack == null) {
            return;
        }

        if (!(itemStack.getItem() instanceof ItemBlock)) {
            return;
        }

        Block block = Block.blocksList[itemStack.itemID];

        if (block == null) {
            return;
        }

        if (this.ignoreList.containsBlock(block)) {
            return;
        }

        int[][] directions = this.getPlaceDirections(coords.x, coords.y, coords.z);

        for (int[] direction : directions) {
            int dirX = direction[0];
            int dirY = direction[1];
            int dirZ = direction[2];
            int dirSide = direction[3];

            if (!this.getWorld().canBlockBePlacedAt(block.blockID, dirX, dirY, dirZ, true, dirSide)) {
                this.getMinecraft().playerController.sendPlaceBlock(this.getPlayer(), this.getWorld(), itemStack, dirX, dirY, dirZ, dirSide);

                if (this.rotate.getValue()) {
                    this.getRotationManager().addToRotationQueue(this.getRotationTo(dirX, dirY, dirZ), RotationPriority.Platform);
                }

                if (this.swing.getValue()) {
                    this.getPlayer().swingItem();
                }

                if (swapped && this.swapBack.getValue()) {
                    this.getInventory().currentItem = prevItem;
                }

                return;
            }
        }
    }

    private int getSwapSlot() {
        if (!this.swap.getValue()) {
            return -1;
        }

        switch ((SwapStrategy) this.placeSwap.getValue()) {
            case First:
                AtomicInteger swapSlot = new AtomicInteger(-1);

                for (int i = 0; i < 9; i++) {
                    ItemStack itemStack = this.getInventory().getStackInSlot(i);

                    if (itemStack == null) {
                        continue;
                    }

                    if (!(itemStack.getItem() instanceof ItemBlock)) {
                        continue;
                    }

                    Block block = Block.blocksList[itemStack.itemID];

                    if (block == null) {
                        continue;
                    }

                    if (this.ignoreList.containsBlock(block)) {
                        continue;
                    }

                    if (swapSlot.get() == -1) {
                        swapSlot.set(i);
                        break;
                    }
                }

                return swapSlot.get();
            case Defined:
                ItemStack itemStack = this.getInventory().getStackInSlot(this.swapDefined.getValue());

                if (itemStack == null) {
                    return -1;
                }

                if (!(itemStack.getItem() instanceof ItemBlock)) {
                    return -1;
                }

                Block block = Block.blocksList[itemStack.itemID];

                if (block == null) {
                    return -1;
                }

                if (this.ignoreList.containsBlock(block)) {
                    return -1;
                }

                return this.swapDefined.getValue();
            case Filter:
                AtomicInteger swapSlot1 = new AtomicInteger(-1);

                for (int i = 0; i < 9; i++) {
                    ItemStack itemStack1 = this.getInventory().getStackInSlot(i);

                    if (itemStack1 == null) {
                        continue;
                    }

                    if (!(itemStack1.getItem() instanceof ItemBlock)) {
                        continue;
                    }

                    Block block1 = Block.blocksList[itemStack1.itemID];

                    if (block1 == null) {
                        continue;
                    }

                    if (this.ignoreList.containsBlock(block1)) {
                        continue;
                    }

                    if (!this.swapList.containsBlock(block1)) {
                        continue;
                    }

                    if (swapSlot1.get() == -1) {
                        swapSlot1.set(i);
                        break;
                    }
                }

                return swapSlot1.get();
        }

        return -1;
    }

    public boolean shouldWalk() {
        return this.shouldWalk;
    }

    public void stopWalk() {
        if (this.shouldWalk) {
            this.updateAutoWalk(false);
        }

        this.shouldWalk = false;
    }

    private void renderForBlock(BlockCoords blockCoords, boolean mergeFaces) {
        if (mergeFaces && blockCoords.hasNoFaces()) {
            return;
        }

        blockCoords.block.setBlockBoundsBasedOnState(this.getWorld(), blockCoords.x, blockCoords.y, blockCoords.z);

        double rx = blockCoords.x - RenderManager.renderPosX + blockCoords.block.minX;
        double ry = blockCoords.y - RenderManager.renderPosY + blockCoords.block.minY;
        double rz = blockCoords.z - RenderManager.renderPosZ + blockCoords.block.minZ;

        double dx = (blockCoords.block.maxX - blockCoords.block.minX);
        double dy = (blockCoords.block.maxY - blockCoords.block.minY);
        double dz = (blockCoords.block.maxZ - blockCoords.block.minZ);

        double mx = dx + rx;
        double my = dy + ry;
        double mz = dz + rz;

        if (blockCoords.block instanceof BlockLadder) {
            int metadata = this.getWorld().getBlockMetadata(blockCoords.x, blockCoords.y, blockCoords.z);

            if (metadata == 2) {
                rx = blockCoords.x - RenderManager.renderPosX;
                ry = blockCoords.y - RenderManager.renderPosY;
                rz = blockCoords.z - RenderManager.renderPosZ + 0.9D;

                dx = 1D;
                dy = 1D;
                dz = 0.1D;

                mx = dx + rx;
                my = dy + ry;
                mz = dz + rz;

            } else if (metadata == 3) {
                rx = blockCoords.x - RenderManager.renderPosX;
                ry = blockCoords.y - RenderManager.renderPosY;
                rz = blockCoords.z - RenderManager.renderPosZ;

                dx = 1D;
                dy = 1D;
                dz = 0.1D;

                mx = dx + rx;
                my = dy + ry;
                mz = dz + rz;

            } else if (metadata == 4) {
                rx = blockCoords.x - RenderManager.renderPosX + 0.9D;
                ry = blockCoords.y - RenderManager.renderPosY;
                rz = blockCoords.z - RenderManager.renderPosZ;

                dx = 0.1D;
                dy = 1D;
                dz = 1D;

                mx = dx + rx;
                my = dy + ry;
                mz = dz + rz;

            } else if (metadata == 5) {
                rx = blockCoords.x - RenderManager.renderPosX;
                ry = blockCoords.y - RenderManager.renderPosY;
                rz = blockCoords.z - RenderManager.renderPosZ;

                dx = 0.1D;
                dy = 1D;
                dz = 1D;

                mx = dx + rx;
                my = dy + ry;
                mz = dz + rz;

            } else {
                rx = blockCoords.x - RenderManager.renderPosX;
                ry = blockCoords.y - RenderManager.renderPosY;
                rz = blockCoords.z - RenderManager.renderPosZ;

                dx = 1D;
                dy = 1D;
                dz = 1D;

                mx = dx + rx;
                my = dy + ry;
                mz = dz + rz;
            }
        }

        if (blockCoords.block instanceof BlockTorch || blockCoords.block instanceof BlockRedstoneTorch) {
            int metadata = this.getWorld().getBlockMetadata(blockCoords.x, blockCoords.y, blockCoords.z);

            if (metadata == 1) {
                rx = blockCoords.x - RenderManager.renderPosX;
                ry = blockCoords.y - RenderManager.renderPosY + 0.2D;
                rz = blockCoords.z - RenderManager.renderPosZ + 0.35D;

                dx = 0.3D;
                dy = 0.6D;
                dz = 0.3D;

                mx = dx + rx;
                my = dy + ry;
                mz = dz + rz;

            } else if (metadata == 2) {
                rx = blockCoords.x - RenderManager.renderPosX + 0.7D;
                ry = blockCoords.y - RenderManager.renderPosY + 0.2D;
                rz = blockCoords.z - RenderManager.renderPosZ + 0.35D;

                dx = 0.3D;
                dy = 0.6D;
                dz = 0.3D;

                mx = dx + rx;
                my = dy + ry;
                mz = dz + rz;

            } else if (metadata == 3) {
                rx = blockCoords.x - RenderManager.renderPosX + 0.35D;
                ry = blockCoords.y - RenderManager.renderPosY + 0.2D;
                rz = blockCoords.z - RenderManager.renderPosZ;

                dx = 0.3D;
                dy = 0.6D;
                dz = 0.3D;

                mx = dx + rx;
                my = dy + ry;
                mz = dz + rz;

            } else if (metadata == 4) {
                rx = blockCoords.x - RenderManager.renderPosX + 0.35D;
                ry = blockCoords.y - RenderManager.renderPosY + 0.2D;
                rz = blockCoords.z - RenderManager.renderPosZ + 0.7D;

                dx = 0.3D;
                dy = 0.6D;
                dz = 0.3D;

                mx = dx + rx;
                my = dy + ry;
                mz = dz + rz;

            } else if (metadata == 5) {
                rx = blockCoords.x - RenderManager.renderPosX + 0.4D;
                ry = blockCoords.y - RenderManager.renderPosY;
                rz = blockCoords.z - RenderManager.renderPosZ + 0.4D;

                dx = 0.2D;
                dy = 0.6D;
                dz = 0.2D;

                mx = dx + rx;
                my = dy + ry;
                mz = dz + rz;
            }
        }

        Color color = this.breakColor.getValueRainbow();

        if (mergeFaces) {
            switch ((RenderMode) this.renderMode.getValue()) {
                case Outline:
                    this.drawOutlineBoxWithFaces(rx, ry, rz, mx, my, mz, this.lineWidth.getValue(), color, blockCoords.getNeighborMap());
                    break;
                case Fill:
                    this.drawFillBoxWithFaces(rx, ry, rz, mx, my, mz, new Color(color.getRed(), color.getGreen(), color.getBlue(), this.fillAlpha.getValue()), blockCoords.getNeighborMap());
                    break;
                case Both:
                    this.drawFillBoxWithFaces(rx, ry, rz, mx, my, mz, new Color(color.getRed(), color.getGreen(), color.getBlue(), this.fillAlpha.getValue()), blockCoords.getNeighborMap());
                    this.drawOutlineBoxWithFaces(rx, ry, rz, mx, my, mz, this.lineWidth.getValue(), color, blockCoords.getNeighborMap());
                    break;
            }
        } else {
            switch ((RenderMode) this.renderMode.getValue()) {
                case Outline:
                    this.drawOutlineBox(rx, ry, rz, mx, my, mz, this.lineWidth.getValue(), color);
                    break;
                case Fill:
                    this.drawFillBox(rx, ry, rz, mx, my, mz, new Color(color.getRed(), color.getGreen(), color.getBlue(), this.fillAlpha.getValue()));
                    break;
                case Both:
                    this.drawFillBox(rx, ry, rz, mx, my, mz, new Color(color.getRed(), color.getGreen(), color.getBlue(), this.fillAlpha.getValue()));
                    this.drawOutlineBox(rx, ry, rz, mx, my, mz, this.lineWidth.getValue(), color);
                    break;
            }
        }
    }

    private void renderForBlock(BoxPos boxPos) {
        if (boxPos.hasNoFaces()) {
            return;
        }

        double rx = boxPos.x - RenderManager.renderPosX;
        double ry = boxPos.y - RenderManager.renderPosY;
        double rz = boxPos.z - RenderManager.renderPosZ;

        double mx = 1 + rx;
        double my = 1 + ry;
        double mz = 1 + rz;

        Color color = this.placeColor.getValueRainbow();

        if (this.mergeFaces.getValue()) {
            switch ((RenderMode) this.renderMode.getValue()) {
                case Outline:
                    this.drawOutlineBoxWithFaces(rx, ry, rz, mx, my, mz, this.lineWidth.getValue(), color, boxPos.getNeighborMap());
                    break;
                case Fill:
                    this.drawFillBoxWithFaces(rx, ry, rz, mx, my, mz, new Color(color.getRed(), color.getGreen(), color.getBlue(), this.fillAlpha.getValue()), boxPos.getNeighborMap());
                    break;
                case Both:
                    this.drawFillBoxWithFaces(rx, ry, rz, mx, my, mz, new Color(color.getRed(), color.getGreen(), color.getBlue(), this.fillAlpha.getValue()), boxPos.getNeighborMap());
                    this.drawOutlineBoxWithFaces(rx, ry, rz, mx, my, mz, this.lineWidth.getValue(), color, boxPos.getNeighborMap());
                    break;
            }

        } else {
            switch ((RenderMode) this.renderMode.getValue()) {
                case Outline:
                    this.drawOutlineBox(rx, ry, rz, mx, my, mz, this.lineWidth.getValue(), color);
                    break;
                case Fill:
                    this.drawFillBox(rx, ry, rz, mx, my, mz, new Color(color.getRed(), color.getGreen(), color.getBlue(), this.fillAlpha.getValue()));
                    break;
                case Both:
                    this.drawFillBox(rx, ry, rz, mx, my, mz, new Color(color.getRed(), color.getGreen(), color.getBlue(), this.fillAlpha.getValue()));
                    this.drawOutlineBox(rx, ry, rz, mx, my, mz, this.lineWidth.getValue(), color);
                    break;
            }
        }
    }

    public boolean isBadPortal(int x, int y, int z) {
        if (this.problemPortals.isEmpty()) {
            return false;
        }

        AtomicBoolean isBad = new AtomicBoolean(false);

        this.problemPortals.forEach(ints -> {

            if (isBad.get()) {
                return;
            }

            if (ints[0] == x && ints[1] == y && ints[2] == z) {
                isBad.set(true);
            }
        });

        return isBad.get();
    }

    private enum Width {
        Single,
        Triple
    }

    private enum BPTMode {
        Single,
        All,
        Custom
    }

    private enum ClearingMode {
        Lazy,
        Advanced
    }

    private enum RenderMode {
        Outline,
        Fill,
        Both
    }

    private enum YawMode {
        Input,
        Cardinal_45,
        Cardinal_90
    }

    private enum SwapStrategy {
        First,
        Defined,
        Filter
    }
}
