package vegas.tensor.misc.imp;

import net.fabricmc.loader.impl.FabricLoaderImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.src.*;
import vegas.tensor.TensorClassic;
import vegas.tensor.backend.mixins.accessors.GuiIngameAccessor;
import vegas.tensor.backend.mixins.accessors.ItemToolAccessor;
import vegas.tensor.backend.mixins.accessors.NetClientHandlerAccessor;
import vegas.tensor.backend.mixins.accessors.NetworkManagerAccessor;
import vegas.tensor.feature.hacks.*;
import vegas.tensor.feature.managers.*;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.Event;
import vegas.tensor.misc.helpers.TensorLogger;
import vegas.tensor.misc.helpers.block.BlockList;
import vegas.tensor.misc.helpers.extensions.EventHumanEntity;
import vegas.tensor.misc.helpers.rotation.Rotation;
import vegas.tensor.misc.helpers.rotation.RotationPriority;
import vegas.tensor.misc.helpers.text.ChatColor;

import java.util.Arrays;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author Hoosiers
 * @since 03-18-2026
 */

public interface Globals {

    default Minecraft getMinecraft() {
        return (Minecraft) FabricLoaderImpl.INSTANCE.getGameInstance();
    }

    default EntityPlayerSP getPlayer() {
        return this.getMinecraft().thePlayer;
    }

    default World getWorld() {
        return this.getMinecraft().theWorld;
    }

    default FontRenderer getFontRenderer() {
        return this.getMinecraft().fontRenderer;
    }

    default RenderEngine getRenderEngine() {
        return this.getMinecraft().renderEngine;
    }

    default GuiIngame getInGameGUI() {
        return this.getMinecraft().ingameGUI;
    }

    default InventoryPlayer getInventory() {
        return this.getPlayer().inventory;
    }

    default TensorClassic getTensor() {
        return TensorClassic.getInstance();
    }

    default TensorLogger getTensorLogger() {
        return TensorClassic.getLogger();
    }

    default EventManager getEventManager() {
        return (EventManager) this.getTensor().MANAGERS.get(EventManager.class);
    }

    default ConfigManager getConfigManager() {
        return (ConfigManager) this.getTensor().MANAGERS.get(ConfigManager.class);
    }

    default FriendManager getFriendManager() {
        return (FriendManager) this.getTensor().MANAGERS.get(FriendManager.class);
    }

    default CapeManager getCapeManager() {
        return (CapeManager) this.getTensor().MANAGERS.get(CapeManager.class);
    }

    default DiscordManager getDiscordManager() {
        return (DiscordManager) this.getTensor().MANAGERS.get(DiscordManager.class);
    }

    default RotationManager getRotationManager() {
        return (RotationManager) this.getTensor().MANAGERS.get(RotationManager.class);
    }

    default EntityListManager getEntityListManager() {
        return (EntityListManager) this.getTensor().MANAGERS.get(EntityListManager.class);
    }

    default AccountManager getAccountManager() {
        return (AccountManager) this.getTensor().MANAGERS.get(AccountManager.class);
    }

    default FlatTracerManager getFlatTracerManager() {
        return (FlatTracerManager) this.getTensor().MANAGERS.get(FlatTracerManager.class);
    }

    default HackManager getHackManager() {
        return (HackManager) this.getTensor().MANAGERS.get(HackManager.class);
    }

    default CommandManager getCommandManager() {
        return (CommandManager) this.getTensor().MANAGERS.get(CommandManager.class);
    }

    default DeepLManager getDeepLManager() {
        return (DeepLManager) this.getTensor().MANAGERS.get(DeepLManager.class);
    }

    default AutoReconnect getAutoReconnect() {
        return this.getHackManager().getHack(AutoReconnect.class);
    }

    default Xray getXray() {
        return this.getHackManager().getHack(Xray.class);
    }

    default boolean isXrayEnabled() {
        Xray xray = this.getXray();

        if (xray == null) {
            return false;
        }

        return xray.isEnabled();
    }

    default boolean isAutoReconnectEnabled() {
        AutoReconnect autoReconnect = this.getAutoReconnect();

        if (autoReconnect == null) {
            return false;
        }

        return autoReconnect.isEnabled();
    }

    default boolean isAntiJitterEnabled() {
        AntiJitter antiJitter = this.getHackManager().getHack(AntiJitter.class);

        if (antiJitter == null) {
            return false;
        }

        return antiJitter.isEnabled();
    }

    default boolean shouldCallEvent(Class<? extends Event<?>> eventClass) {
        return this.getEventManager().shouldCall(eventClass);
    }

    default <T extends Event<T>> EventAction<T> addEventAction(Object declaring, EventAction<T> action) {
        if (declaring != null) {
            action.setDeclaringClass(declaring.getClass());
        }

        this.getEventManager().addAction(action);
        return action;
    }

    default CopyOnWriteArrayList<Entity> getFilteredLoadedEntities() {
        return this.getEntityListManager().getFilteredEntities();
    }

    default boolean failsNullCheck() {
        return this.getMinecraft() == null || this.getPlayer() == null /* || this.getWorld() == null */;
    }

    default boolean isMultiplayer() {
        return this.getWorld().multiplayerWorld;
    }

    default boolean isNetherNullSafe() {
        if (this.getWorld() == null) {
            return false;
        }

        if (this.getWorld().worldProvider == null) {
            return false;
        }

        return this.getWorld().worldProvider.isNether;
    }

    default void sendPacket(Packet packet) {
        if (this.getMinecraft().getSendQueue() == null) {
            return;
        }

        this.getMinecraft().getSendQueue().addToSendQueue(packet);
    }

    default void sendPacketBypass(Packet packet) {
        if (this.getMinecraft().getSendQueue() == null) {
            return;
        }

        NetworkManager networkManager = ((NetClientHandlerAccessor) this.getMinecraft().getSendQueue()).tensor_getNetManager();

        if (networkManager == null) {
            return;
        }

        networkManager.addToSendQueue(packet);
    }

    default void resetWorld() {
        if (this.failsNullCheck()) {
            return;
        }

        this.getMinecraft().renderGlobal.loadRenderers();
    }

    default String getHeader() {
        return ChatColor.LIGHT_GRAY.text() + "[" + ChatColor.YELLOW.text() + TensorClassic.MOD_NAME + ChatColor.LIGHT_GRAY.text() + "] " + ChatColor.DEFAULT.text();
    }

    default void sendClientMessageWithHeader(String message) {
        if (this.failsNullCheck()) {
            return;
        }

        String prefixMessage = this.getHeader() + message;

        this.sendMessageWithLinesColor(prefixMessage);
    }

    @SuppressWarnings("unchecked")
    default void sendMessageWithLinesColor(String message) {

        while (this.getFontRenderer().getStringWidth(message) > 320) {

            int firstEnd = 1;

            while (firstEnd < message.length() && this.getFontRenderer().getStringWidth(message.substring(0, firstEnd + 1)) <= 320) {
                firstEnd++;
            }

            String firstMessage = message.substring(0, firstEnd);

            this.sendMessageWithLinesColor(firstMessage);

            int firstMessageColor = firstMessage.lastIndexOf('§') + 1;

            String previousMessageColor = "";

            if (firstMessageColor != 0 && firstMessageColor != firstMessage.length()) {
                previousMessageColor = "§" + firstMessage.charAt(firstMessageColor);
            }

            message = previousMessageColor + message.substring(firstEnd);
        }

        ((GuiIngameAccessor) this.getInGameGUI()).tensor_getChatMessageList().add(0, new ChatLine(message));

        while (((GuiIngameAccessor) this.getInGameGUI()).tensor_getChatMessageList().size() > 50) {
            ((GuiIngameAccessor) this.getInGameGUI()).tensor_getChatMessageList().remove(((GuiIngameAccessor) this.getInGameGUI()).tensor_getChatMessageList().size() - 1);
        }
    }

    default Rotation getRotationTo(Entity entity) {
        return this.getRotationTo(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ);
    }

    default Rotation getRotationTo(double x, double y, double z) {
        double[] deltas = this.returnDeltas(x, y, z);

        double angle = 180 / Math.PI;

        float pitch = (float) -(Math.atan2(deltas[1], deltas[3]) * angle);
        float yaw = (float) ((Math.atan2(deltas[2], deltas[0]) * angle) - 90);

        return new Rotation(pitch, yaw);
    }

    default double[] returnDeltas(double x, double y, double z) {
        HephFreecam freecam = this.getHackManager().getHack(HephFreecam.class);

        double deltaX = x - this.getPlayer().posX;
        double deltaY = y - this.getPlayer().posY - this.getPlayer().getEyeHeight();
        double deltaZ = z - this.getPlayer().posZ;

        if (freecam != null && freecam.isEnabled()) {
            deltaX = x - freecam.oldX;
            deltaY = y - freecam.oldY - this.getPlayer().getEyeHeight();
            deltaZ = z - freecam.oldZ;
        }

        return new double[]{deltaX, deltaY, deltaZ, this.getDistance(deltaX, deltaY, deltaZ)};
    }

    default double getDistance(double deltaX, double deltaY, double deltaZ) {
        return Math.sqrt(this.getDistanceSq(deltaX, deltaY, deltaZ));
    }

    default double getDistanceSq(double deltaX, double deltaY, double deltaZ) {
        return this.squaredD(deltaX) + this.squaredD(deltaY) + this.squaredD(deltaZ);
    }

    default double squaredD(double input) {
        return input * input;
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    default boolean isPositionWithinXZRange(double posX, double posZ, int distance) {
        double distanceSq = this.squaredD(distance);

        double playerX = this.getPlayer().posX;
        double playerZ = this.getPlayer().posZ;

        HephFreecam freecam = this.getHackManager().getHack(HephFreecam.class);

        if (freecam != null && freecam.isEnabled()) {
            playerX = freecam.oldX;
            playerZ = freecam.oldZ;
        }

        if (this.squaredD(playerX - posX) > distanceSq) {
            return false;
        }

        return !(this.squaredD(playerZ - posZ) > distanceSq);
    }

    default int getMaxXZForRenderDistance() {
        switch (this.getMinecraft().gameSettings.renderDistance) {
            case 1:
                return 128;
            case 2:
                return 64;
            case 3:
                return 32;
            default:
                return 256;
        }
    }

    default int[][] getPlaceDirections(int startX, int startY, int startZ) {
        return new int[][]{
                {startX, startY + 1, startZ, 0},
                {startX, startY - 1, startZ, 1},
                {startX, startY, startZ + 1, 2},
                {startX, startY, startZ - 1, 3},
                {startX + 1, startY, startZ, 4},
                {startX - 1, startY, startZ, 5}
        };
    }

    default int[][] getFlatDirections(int startX, int startY, int startZ) {
        return new int[][]{
                {startX, startY, startZ + 1, 2},
                {startX, startY, startZ - 1, 3},
                {startX + 1, startY, startZ, 4},
                {startX - 1, startY, startZ, 5}
        };
    }

    default boolean hasSolidNeighbor(int[][] neighbors, BlockList blacklisted) {
        for (int[] neighbor : neighbors) {
            int nX = neighbor[0];
            int nY = neighbor[1];
            int nZ = neighbor[2];

            int blockID = this.getWorld().getBlockId(nX, nY, nZ);

            if (blockID != 0 && !blacklisted.containsBlock(blockID)) {
                return true;
            }
        }

        return false;
    }

    default boolean isPlayerMoving2D() {
        return this.getPlayer().motionX != 0 || this.getPlayer().motionZ != 0;
    }

    default void setPlayerFlyingHorizontalSpeed(double hSpeed) {
        if (hSpeed == 0.0) {
            this.getPlayer().motionX = 0;
            this.getPlayer().motionZ = 0;
            return;
        }

        float yaw = this.getPlayer().rotationYaw;
        float forward = this.getPlayer().movementInput.moveForward;
        float strafe = this.getPlayer().movementInput.moveStrafe;

        if (forward != 0 && strafe != 0) {
            forward *= 0.7071F;
            strafe *= 0.7071F;
        }

        double rad = Math.toRadians(yaw + 90.0F);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);

        this.getPlayer().motionX = (forward * cos + strafe * sin) * hSpeed;
        this.getPlayer().motionZ = (forward * sin - strafe * cos) * hSpeed;
    }

    default String getWaypointServerName() {
        if (this.getWorld() == null) {
            return "Singleplayer";
        }

        if (!this.isMultiplayer()) {
            return "Singleplayer";
        }

        return this.getServerIP();
    }

    default String getServerIP() {
        String hostName = ((NetworkManagerAccessor) ((NetClientHandlerAccessor) this.getMinecraft().getSendQueue()).tensor_getNetManager()).tensor_getNetworkSocket().getInetAddress().getHostName();

        if (hostName == null) {
            hostName = ((NetworkManagerAccessor) ((NetClientHandlerAccessor) this.getMinecraft().getSendQueue()).tensor_getNetManager()).tensor_getNetworkSocket().getInetAddress().getHostAddress();
        }

        if (hostName == null) {
            return "Penis";
        }

        return hostName;
    }

    default boolean isBlockOnBullshitListForSwap(int blockID) {
        if (blockID == Block.obsidian.blockID) {
            return true;
        } else if (blockID == Block.brick.blockID) {
            return true;
        } else if (blockID == Block.mobSpawner.blockID) {
            return true;
        } else if (blockID == Block.glowStone.blockID) {
            return true;
        } else if (blockID == Block.stairCompactCobblestone.blockID) {
            return true;
        } else if (blockID == Block.stoneOvenIdle.blockID) {
            return true;
        } else if (blockID == Block.stoneOvenActive.blockID) {
            return true;
        } else if (blockID == Block.oreRedstone.blockID) {
            return true;
        } else return blockID == Block.oreRedstoneGlowing.blockID;
    }

    default void fillLightMap(boolean uganda, float minBrightness) {
        if (minBrightness == 1F) {
            float brightness = uganda ? 0.0F : 1.0F;

            Arrays.fill(this.getWorld().worldProvider.lightBrightnessTable, brightness);
            return;
        }

        for (int i = 0; i < this.getWorld().worldProvider.lightBrightnessTable.length; i++) {

            float current = this.getWorld().worldProvider.lightBrightnessTable[i];

            if (current < minBrightness) {
                this.getWorld().worldProvider.lightBrightnessTable[i] = minBrightness;
            }
        }
    }

    default void resetLightMap() {
        int size = this.getWorld().worldProvider.lightBrightnessTable.length;

        for (int i = 0; i < size; i++) {

            float brightness = 1.0F - i / 15.0F;

            this.getWorld().worldProvider.lightBrightnessTable[i] = (1.0F - brightness) / (brightness * 3.0F + 1.0F) * 0.95F + 0.05F;
        }
    }

    default void attackEntity(Entity entity, boolean rotate, RotationPriority priority, boolean swing) {
        if (rotate) {
            this.getRotationManager().addToRotationQueue(this.getRotationTo(entity), priority);
        }

        if (swing) {
            this.getPlayer().swingItem();
        }

        this.getMinecraft().playerController.attackEntity(this.getPlayer(), entity);
    }

    default float getPlayerYaw(boolean useFreecam) {
        float yaw = this.getPlayer().rotationYaw;

        if (useFreecam) {
            HephFreecam freecam1 = this.getHackManager().getHack(HephFreecam.class);

            if (freecam1 != null && freecam1.isEnabled()) {
                yaw = freecam1.oldYaw;
            }
        }

        while (yaw <= 0) {
            yaw += 360;
        }

        while (yaw > 360) {
            yaw -= 360;
        }

        return yaw;
    }

    default float cardinalPlayerYaw(int degrees, boolean useFreecam) {
        float currentYaw = this.getPlayerYaw(useFreecam);
        int count = Math.round(currentYaw / degrees);

        return count * degrees;
    }

    default boolean checkForShearSwap(int prevItem, int newItem, int blockID) {
        if (blockID != Block.web.blockID && blockID != Block.leaves.blockID) {
            return false;
        }

        if (newItem != -1) {
            ItemStack itemStack = this.getInventory().getStackInSlot(newItem);

            return itemStack != null && itemStack.getItem() instanceof ItemShears;
        }

        ItemStack prevItemStack = this.getInventory().getStackInSlot(prevItem);

        return prevItemStack != null && prevItemStack.getItem() instanceof ItemShears;
    }

    default int swapFor(Block block, int currentItemSlot, boolean swap, BlockList INSTANT_BLOCKS) {
        AutoNine autoNine = this.getHackManager().getHack(AutoNine.class);

        if (autoNine != null && autoNine.isEnabled()) {
            this.getInventory().currentItem = 9;
            autoNine.swapAndFindBestBlock(block, block.blockID);
            return 9;
        }

        if (!swap) {
            return -1;
        }

        if (block == Block.bedrock) {
            return -1;
        }

        if (INSTANT_BLOCKS.containsBlock(block)) {
            return -1;
        }

        int swapSlot = currentItemSlot;
        float currentStrength = 0;

        ItemStack currentItem = this.getInventory().getStackInSlot(swapSlot);

        if (currentItem != null) {
            if (currentItem.getItem() instanceof ItemTool) {
                currentStrength = currentItem.getItem().getStrVsBlock(currentItem, block);
            } else {
                currentStrength = currentItem.getStrVsBlock(block);
            }
        }

        for (int i = 0; i < 9; i++) {

            ItemStack itemStack = this.getInventory().getStackInSlot(i);

            if (itemStack == null) {
                continue;
            }

            float strength;

            if (itemStack.getItem() instanceof ItemTool) {
                strength = itemStack.getItem().getStrVsBlock(itemStack, block);
            } else {
                strength = itemStack.getStrVsBlock(block);
            }

            if (itemStack.getItem() instanceof ItemPickaxe && this.isBlockOnBullshitListForSwap(block.blockID)) {
                ItemTool tool = (ItemTool) itemStack.getItem();

                strength = 10 + ((ItemToolAccessor) tool).tensor_getToolMaterial().getHarvestLevel();
            }

            if (strength > currentStrength) {
                currentStrength = strength;
                swapSlot = i;
            }
        }

        if (swapSlot != currentItemSlot) {
            this.getInventory().currentItem = swapSlot;
            return swapSlot;
        } else {
            return -1;
        }
    }

    default void swapBack(int oldSlot, int newSlot, boolean swapBack) {
        if (!swapBack || newSlot == 9) {
            return;
        }

        if (newSlot == -1) {
            return;
        }

        if (oldSlot != newSlot) {
            this.getInventory().currentItem = oldSlot;
        }
    }

    default void updateAutoWalk(boolean enabled) {
        this.getPlayer().handleKeyPress(this.getMinecraft().gameSettings.keyBindForward.keyCode, enabled);
    }

    default boolean shouldIgnoreEntityForSwap(Entity entity) {
        if (entity instanceof EntityFireball) {
            return true;
        }

        if (entity instanceof EntityPainting) {
            return true;
        }

        if (entity instanceof EntityFallingSand) {
            return true;
        }

        return entity instanceof EntityTNTPrimed;
    }

    default boolean isEventHumanMob(EntityLiving entity) {
        if (!(entity instanceof EntityMob)) {
            return false;
        }

        if (entity instanceof EntityCreeper) {
            return false;
        }

        if (entity instanceof EntityGiantZombie) {
            return false;
        }

        if (entity instanceof EntityPigZombie) {
            return false;
        }

        if (entity instanceof EntityZombie) {
            return false;
        }

        if (entity instanceof EntitySkeleton) {
            return false;
        }

        if (entity instanceof EntitySpider) {
            return false;
        }

        return !(entity instanceof EventHumanEntity);
    }

    default boolean isInInventoryScreen() {
        return this.getMinecraft().currentScreen != null && this.getMinecraft().currentScreen instanceof GuiContainer;
    }
}
