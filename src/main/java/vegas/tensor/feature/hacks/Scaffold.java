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
 * @since 04-17-2026
 */

@Hack.Info(name = "Scaffold", category = Category.Player, description = "Places blocks under the players feet.")
public final class Scaffold extends Render3DHack {

    @Override
    public RenderOrder getRenderOrder() {
        return RenderOrder.Scaffold_or_Platform;
    }

    public final BooleanSetting levitate = new BooleanSetting("Levitate", false, "Allows the player to float up when pressing jump. Makes placing blocks easier.");
    public final BooleanSetting safeWalk = new BooleanSetting("Safe Walk", true, "Prevents the player from falling off of ledges. Is useful if you run out of blocks.");
    public final EnumSetting freecamMode = new EnumSetting("Freecam", Freecam.Player, new String[]{
            "This is how the hack defines Freecam logic and player coords.",
            "Player® Sets player coordinates independent of camera position.",
            "Camera® Sets coordinates to the player position even if in Freecam.",
            "Stop® Hack pauses if in Freecam."
    });
    public final IntegerSetting blocksPerTick = new IntegerSetting("Blocks Per Tick", 1, 1, 2, "Blocks", "How many blocks to place each tick.");
    public final BooleanSetting airOnly = new BooleanSetting("Air Only", false, "Enable to only place blocks where air is (ignore replaceable and fluids).");
    public final BooleanSetting rotate = new BooleanSetting("Rotate", true, "Enable to adjust the players rotation to where you are placing. Managed by the global Rotation hack.");
    public final BooleanSetting swing = new BooleanSetting("Swing", true, "Swings the player's arm whenever a block is placed.");
    public final EnumSetting swap = new EnumSetting("Swap To", Swap.First, new String[]{
            "This defines how the hack should swap to blocks. The hack will never swap to a block type defined in the Ignore Item List.",
            "None® Hack does not swap hand at all.",
            "First® Hack swaps to the first available block in the inventory (0 -> 8 slots).",
            "Defined® Hack swaps to the slot defined in the setting below.",
            "Filter® Hack swaps to slots containing blocks defined in the Filter Item List."
    });
    public final IntegerSetting swapDefined = new IntegerSetting("Defined Slot", 1, 0, 8, "Slot", "Slot that is defined to where the hack can find blocks to place.");
    public final BlockListSetting swapList = new BlockListSetting("Filter Item List", new BlockList(BlockList.CUSTOM()), "Set types of blocks to place.");
    public final BlockListSetting ignoreList = new BlockListSetting("Ignore Item List", new BlockList(BlockList.SCAFFOLD_BLOCKLIST()), "Set types of blocks to NOT place.");
    public final BooleanSetting swapBack = new BooleanSetting("Swap Back", true, "Enable to swap the current slot back to the previous if swapped to another slot.");
    public final BooleanSetting esp = new BooleanSetting("ESP", true, "Enable to draw a box around where the hack is placing.");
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

    private final BlockList TO_PLACE_BLOCKS = new BlockList(BlockList.SCAFFOLD_PLACEABLE());

    private final ArrayList<BoxPos> blocksToPlace = new ArrayList<>();

    @Override
    public void onDisable(boolean isNull) {
        this.blocksToPlace.clear();
    }

    @Override
    public void onClientTick() {
        double playerX = this.getPlayer().posX;
        double playerY = this.getPlayer().posY;
        double playerZ = this.getPlayer().posZ;
        float playerYaw = this.getPlayer().rotationYaw;

        boolean shouldLevitate = false;

        HephFreecam freecam = this.getHackManager().getHack(HephFreecam.class);

        boolean inFreecam = false;

        if (freecam != null && freecam.isEnabled()) {

            if (this.freecamMode.getValue().equals(Freecam.Stop)) {
                this.blocksToPlace.clear();
                return;
            }

            if (this.freecamMode.getValue().equals(Freecam.Player)) {
                playerX = freecam.oldX;
                playerY = freecam.oldY;
                playerZ = freecam.oldZ;
                playerYaw = freecam.oldYaw;

                inFreecam = true;
            }

        } else if (this.levitate.getValue() && this.getMinecraft().currentScreen == null && Keyboard.isKeyDown(this.getMinecraft().gameSettings.keyBindJump.keyCode)) {
            BoxPos downTwo = new BoxPos(MathHelper.floor_double(playerX), MathHelper.floor_double(playerY) - 3, MathHelper.floor_double(playerZ));

            shouldLevitate = this.getWorld().getBlockId(downTwo.x, downTwo.y, downTwo.z) != 0;
        }

        int startX = MathHelper.floor_double(playerX);
        int startY = MathHelper.floor_double(playerY) - 2;
        int startZ = MathHelper.floor_double(playerZ);

        boolean moving = !inFreecam && (this.getPlayer().movementInput.moveForward != 0 || this.getPlayer().movementInput.moveStrafe != 0);

        this.blocksToPlace.clear();

        if (moving) {
            this.blocksToPlace.addAll(this.getBlocksToPlace(startX, startY, startZ, playerYaw));

        } else {
            int blockID = this.getWorld().getBlockId(startX, startY, startZ);

            if (this.airOnly.getValue()) {
                if (blockID == 0) {
                    this.blocksToPlace.add(new BoxPos(startX, startY, startZ, true));
                }

            } else {
                if (blockID == 0 || this.TO_PLACE_BLOCKS.containsBlock(blockID)) {
                    this.blocksToPlace.add(new BoxPos(startX, startY, startZ, true));
                }
            }
        }

        if (this.blocksToPlace.isEmpty()) {
            return;
        }

        this.blocksToPlace.sort(Comparator.comparingInt((BoxPos boxPos) -> {
            int mH = Math.abs(boxPos.x - startX) + Math.abs(boxPos.z - startZ);

            return mH == 1 ? 0 : 1;

        }).thenComparingDouble(boxPos -> this.getDistance(boxPos.x - startX, boxPos.y - startY, boxPos.z - startZ)));

        int toPlace = Math.min(this.blocksPerTick.getValue(), this.blocksToPlace.size());

        for (int i = 0; i < toPlace; i++) {
            this.placeBlock(this.blocksToPlace.get(i), shouldLevitate);
        }

        if (this.mergeFaces.getValue() && this.blocksToPlace.size() > 1) {
            this.blocksToPlace.forEach(blockPos -> blockPos.updateNeighborMapFromArrayList(this.blocksToPlace));
        }
    }

    @Override
    public void onRender3D(float renderPartialTicks) {
        if (!this.esp.getValue()) {
            return;
        }

        if (this.blocksToPlace.isEmpty()) {
            return;
        }

        Color color = this.esp_color.getValueRainbow();

        this.blocksToPlace.forEach(boxPos -> {
            double rx = boxPos.x - RenderManager.renderPosX;
            double ry = boxPos.y - RenderManager.renderPosY;
            double rz = boxPos.z - RenderManager.renderPosZ;

            double mx = 1 + rx;
            double my = 1 + ry;
            double mz = 1 + rz;

            if (this.mergeFaces.getValue() && this.blocksToPlace.size() > 1) {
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
        });
    }

    @SuppressWarnings("unused")
    private final EventAction<MovementClipEvent> movementClipEventAction = this.addHackEventAction(new EventAction<>(MovementClipEvent.class, event -> {
        if (this.safeWalk.getValue()) {
            event.cancel();
        }
    }));

    private ArrayList<BoxPos> getBlocksToPlace(int startX, int startY, int startZ, float yaw) {
        ArrayList<BoxPos> toReturn = new ArrayList<>();

        int direction = MathHelper.floor_double((double) ((yaw * 8.0F) / 360.0F) + 0.5D) & 7;

        int targetX = startX;
        int targetZ = startZ;

        switch (direction) {
            case 0:
                targetZ = startZ + 1;
                break;
            case 1:
                targetX = startX - 1;
                break;
            case 2:
                targetX = startX - 1;
                break;
            case 3:
                targetZ = startZ - 1;
                break;
            case 4:
                targetZ = startZ - 1;
                break;
            case 5:
                targetX = startX + 1;
                break;
            case 6:
                targetX = startX + 1;
                break;
            case 7:
                targetZ = startZ + 1;
                break;
        }

        int centralBlockID = this.getWorld().getBlockId(startX, startY + 1, startZ);

        if (centralBlockID == 0) {
            targetX = startX;
            targetZ = startZ;
        }

        int blockID = this.getWorld().getBlockId(targetX, startY, targetZ);

        if (this.airOnly.getValue()) {
            if (blockID == 0) {
                toReturn.add(new BoxPos(targetX, startY, targetZ, true));
            }

        } else {
            if (blockID == 0 || this.TO_PLACE_BLOCKS.containsBlock(blockID)) {
                toReturn.add(new BoxPos(targetX, startY, targetZ, true));
            }
        }

        if (!toReturn.isEmpty()) {
            ArrayList<BoxPos> toAdd = new ArrayList<>();

            toReturn.forEach(boxPos -> {
                boolean hasSolidAdjacent = false;
                BoxPos support = null;

                for (int[] neighbor : this.getFlatDirections(boxPos.x, boxPos.y, boxPos.z)) {
                    int nX = neighbor[0];
                    int nZ = neighbor[2];

                    if ((Math.abs(nX - startX) + Math.abs(nZ - startZ)) != 1) {
                        continue;
                    }

                    int nBlockID = this.getWorld().getBlockId(nX, startY, nZ);

                    if (nBlockID != 0 && !this.TO_PLACE_BLOCKS.containsBlock(nBlockID)) {
                        hasSolidAdjacent = true;
                        break;
                    }

                    if (support == null && this.hasSolidNeighbor(this.getFlatDirections(nX, startY, nZ), this.TO_PLACE_BLOCKS)) {
                        boolean placeable = this.airOnly.getValue() ? nBlockID == 0 : (nBlockID == 0 || this.TO_PLACE_BLOCKS.containsBlock(nBlockID));

                        if (placeable) {
                            support = new BoxPos(nX, startY, nZ, true);
                        }
                    }
                }

                if (!hasSolidAdjacent && support != null) {
                    toAdd.add(support);
                }
            });

            if (!toAdd.isEmpty()) {
                toReturn.addAll(toAdd);
            }
        }

        return toReturn;
    }

    private void placeBlock(BoxPos coords, boolean shouldLevitate) {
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

        if (shouldLevitate) {
            this.getPlayer().motionY = 0.30D;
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
                    this.getRotationManager().addToRotationQueue(this.getRotationTo(dirX, dirY, dirZ), RotationPriority.Scaffold);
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