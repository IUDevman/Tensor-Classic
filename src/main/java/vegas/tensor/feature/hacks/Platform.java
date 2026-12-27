package vegas.tensor.feature.hacks;

import net.minecraft.src.*;
import org.lwjgl.input.Keyboard;
import vegas.tensor.backend.events.constant.MovementClipEvent;
import vegas.tensor.misc.event.EventAction;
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
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author Hoosiers
 * @since 04-19-2026
 */

@Hack.Info(name = "Platform", category = Category.Player, description = "Like scaffold, but places a BIG platform underneath your feet.")
public final class Platform extends Render3DHack {

    @Override
    public RenderOrder getRenderOrder() {
        return RenderOrder.Scaffold_or_Platform;
    }

    public final EnumSetting mode = new EnumSetting("Mode", Mode.Instant, new String[]{
            "This is how the hack will place blocks.",
            "Instant® Places blocks as they are detected with no delay.",
            "Delay® Places a round of blocks after the defined Tick Delay."
    });
    public final IntegerSetting delay = new IntegerSetting("Tick Delay", 2, 1, 20, "Ticks", "How much time between placing batches of blocks.");
    public final EnumSetting bptMode = new EnumSetting("Blocks Per Tick", BPTMode.All, new String[]{
            "This defines how many blocks will be placed at once.",
            "Single® Places only one block per tick. Slow.",
            "All® Places all possible blocks at once.",
            "Custom® Places up to a defined amount (in Custom BPT setting) of blocks per tick."
    });
    public final IntegerSetting customBPT = new IntegerSetting("Custom BPT", 5, 2, 50, "Blocks Per Tick", "Defined value for how many blocks to place at once.");
    public final DoubleSetting range = new DoubleSetting("Range", 4.0, 1.0, 10.0, 1, "Blocks", "The distance for the hack to search for areas to place blocks.");
    public final IntegerSetting depth = new IntegerSetting("Depth", 1, 1, 3, "Blocks", "How thick the platform should be.");
    public final BooleanSetting levitate = new BooleanSetting("Levitate", false, "Allows the player to float upwards when jumping to make placing blocks easier.");
    public final BooleanSetting safeWalk = new BooleanSetting("Safe Walk", true, "Prevents the player from falling off ledges. Useful for if you run out of blocks.");
    public final EnumSetting freecamMode = new EnumSetting("Freecam", Freecam.Player, new String[]{
            "This is how the hack defines Freecam logic and player coords.",
            "Player® Sets player coordinates independent of camera position.",
            "Camera® Sets coordinates to the player position even if in Freecam.",
            "Stop® Hack pauses if in Freecam."
    });
    public final BooleanSetting airOnly = new BooleanSetting("Air Only", false, "Enable to only place blocks in free air and not replaceable/fluids.");
    public final BooleanSetting rotate = new BooleanSetting("Rotate", true, "Enable to adjust the players rotation to where you are placing. Managed by the global Rotation hack.");
    public final BooleanSetting swing = new BooleanSetting("Swing", true, "Swings the players arm when placing blocks.");
    public final EnumSetting swap = new EnumSetting("Swap To", Swap.First, new String[]{
            "This defines how the hack should swap to blocks. The hack will never swap to a block type defined in the Ignore Item List.",
            "None® Hack does not swap hand at all.",
            "First® Hack swaps to the first available block in the inventory (0 -> 8 slots).",
            "Defined® Hack swaps to the slot defined in the setting below.",
            "Filter® Hack swaps to slots containing blocks defined in the Filter Item List."
    });
    public final IntegerSetting swapDefined = new IntegerSetting("Defined Slot", 1, 0, 8, "Slot", "What defined slot should the hack find blocks to place.");
    public final BlockListSetting swapList = new BlockListSetting("Filter Item List", new BlockList(BlockList.CUSTOM()), "Set types of blocks to place.");
    public final BlockListSetting ignoreList = new BlockListSetting("Ignore Item List", new BlockList(BlockList.SCAFFOLD_BLOCKLIST()), "Set types of blocks to NOT place.");
    public final BooleanSetting swapBack = new BooleanSetting("Swap Back", true, "Swaps the player's hand back after swapping to a block.");
    public final BooleanSetting esp = new BooleanSetting("ESP", true, "Render a box around wherever the hack is placing blocks.");
    public final EnumSetting renderMode = new EnumSetting("ESP Mode", RenderMode.Fill, new String[]{
            "This is how the render will look.",
            "Outline® Draws a box around the edges.",
            "Fill® Draws a shaded box.",
            "Both® Draws a shaded box with outlined edges."
    });
    public final BooleanSetting mergeFaces = new BooleanSetting("Merge Faces", true, "Enable to merge nearby block ESPs into one big render.");
    public final IntegerSetting lineWidth = new IntegerSetting("Line Width", 2, 1, 5, "None", "How thick the outline line should be.");
    public final IntegerSetting fillAlpha = new IntegerSetting("Fill Alpha", 50, 0, 255, "None", "How transparent the render should be. Lower values = more transparent.");
    public final ColorSetting esp_color = new ColorSetting("ESP Color", new Color(255, 0, 0, 255), "Sets the color of the render for place positions.");

    private int delayTicks = 0;

    private final ArrayList<BoxPos> blocksToPlace = new ArrayList<>();

    @Override
    public void onEnable(boolean isNull) {
        this.delayTicks = this.delay.getValue();
    }

    @Override
    public void onDisable(boolean isNull) {
        this.blocksToPlace.clear();
    }

    @Override
    public void onClientTick() {
        this.blocksToPlace.clear();

        double playerX = this.getPlayer().posX;
        double playerY = this.getPlayer().posY;
        double playerZ = this.getPlayer().posZ;

        HephFreecam freecam = this.getHackManager().getHack(HephFreecam.class);

        if (freecam != null && freecam.isEnabled()) {

            if (this.freecamMode.getValue().equals(Freecam.Stop)) {
                return;
            }

            if (this.freecamMode.getValue().equals(Freecam.Player)) {
                playerX = freecam.oldX;
                playerY = freecam.oldY;
                playerZ = freecam.oldZ;
            }
        } else if (this.levitate.getValue() && Keyboard.isKeyDown(this.getMinecraft().gameSettings.keyBindJump.keyCode)) {
            BoxPos downTwo = new BoxPos(MathHelper.floor_double(playerX), MathHelper.floor_double(playerY) - 3, MathHelper.floor_double(playerZ));

            if (this.getWorld().getBlockId(downTwo.x, downTwo.y, downTwo.z) != 0) {
                this.getPlayer().motionY = 0.30D;
            }
        }

        ArrayList<BoxPos> blocksToPlaceQueue = this.getBlocksToPlace(playerX, playerY, playerZ);

        this.blocksToPlace.addAll(blocksToPlaceQueue);

        if (this.mode.getValue().equals(Mode.Delay) && this.delayTicks < this.delay.getValue()) {
            this.delayTicks++;
            return;
        } else {
            this.delayTicks = 0;
        }

        final double finalPlayerX = playerX;
        final double finalPlayerY = playerY;
        final double finalPlayerZ = playerZ;
        this.blocksToPlace.sort(Comparator.comparing(blockCoords -> this.getDistance(blockCoords.x - finalPlayerX, blockCoords.y - finalPlayerY, blockCoords.z - finalPlayerZ)));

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
            this.blocksToPlace.forEach(blockPos -> blockPos.updateNeighborMapFromArrayList(this.blocksToPlace));
        }
    }

    @Override
    public void onRender3D(float renderPartialTicks) {
        if (!this.esp.getValue()) {
            return;
        }

        this.blocksToPlace.forEach(this::renderForBlock);
    }

    @SuppressWarnings("unused")
    private final EventAction<MovementClipEvent> movementClipEventAction = this.addHackEventAction(new EventAction<>(MovementClipEvent.class, event -> {
        if (this.safeWalk.getValue()) {
            event.cancel();
        }
    }));

    private ArrayList<BoxPos> getBlocksToPlace(double playerX, double playerY, double playerZ) {
        ArrayList<BoxPos> boxPos = new ArrayList<>();

        BoxPos playerCoords = new BoxPos(MathHelper.floor_double(playerX), MathHelper.floor_double(playerY) - 2, MathHelper.floor_double(playerZ));

        for (int x = (int) (playerCoords.x - this.range.getValue()); x <= playerCoords.x + this.range.getValue(); x++) {

            for (int y = playerCoords.y - this.depth.getValue() + 1; y <= playerCoords.y; y++) {

                for (int z = (int) (playerCoords.z - this.range.getValue()); z <= playerCoords.z + this.range.getValue(); z++) {

                    double distance = this.getDistance(x - playerX, y - playerY, z - playerZ);

                    if (distance > this.range.getValue()) {
                        continue;
                    }

                    int blockID = this.getWorld().getBlockId(x, y, z);

                    if (blockID == 0) {
                        boxPos.add(new BoxPos(x, y, z, true));
                        continue;
                    }

                    if (this.airOnly.getValue()) {
                        continue;
                    }

                    if (blockID == Block.waterMoving.blockID || blockID == Block.waterStill.blockID || blockID == Block.lavaMoving.blockID || blockID == Block.lavaStill.blockID || blockID == Block.fire.blockID || blockID == Block.snow.blockID) {
                        boxPos.add(new BoxPos(x, y, z, true));
                    }
                }
            }
        }

        return boxPos;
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
        switch ((Swap) this.swap.getValue()) {
            case None:
                return -1;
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

        Color color = this.esp_color.getValueRainbow();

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

    private enum Mode {
        Delay,
        Instant
    }

    private enum BPTMode {
        Single,
        All,
        Custom
    }

    private enum Freecam {
        Stop,
        Player,
        Camera
    }

    private enum Swap {
        None,
        First,
        Defined,
        Filter
    }

    private enum RenderMode {
        Outline,
        Fill,
        Both
    }
}
