package vegas.tensor.feature.hacks;

import net.minecraft.src.*;
import vegas.tensor.misc.helpers.entity.EntityRayCastHelper;
import vegas.tensor.misc.helpers.entity.EntityTypeList;
import vegas.tensor.misc.helpers.entity.FakePlayer;
import vegas.tensor.misc.helpers.rotation.Rotation;
import vegas.tensor.misc.helpers.rotation.RotationPriority;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.hack.render.Render3DHack;
import vegas.tensor.misc.imp.hack.render.RenderOrder;
import vegas.tensor.misc.imp.render.RenderStatic;
import vegas.tensor.misc.imp.setting.settings.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Hoosiers
 * @since 12-16-2026
 */

@Hack.Info(name = "Aimbot", category = Category.Combat, description = "Automatically points and shoots arrows at targets.")
public final class Aimbot extends Render3DHack {

    @Override
    public RenderOrder getRenderOrder() {
        return RenderOrder.Aimbot;
    }

    public final BooleanSetting autoFire = new BooleanSetting("Auto Fire", true, "Enable to automatically shoot arrows at the target.");
    public final BooleanSetting targetFrustrum = new BooleanSetting("Target Frustrum", false, "Enable to only target entities in your frustrum view.");
    public final BooleanSetting players = new BooleanSetting("Players", true, "Enable to target players.");
    public final BooleanSetting ignoreFriends = new BooleanSetting("Ignore Friends", true, "Enable to not target friends.");
    public final EnumSetting animals = new EnumSetting("Animals", Attack.None, new String[]{
            "This defines what animals should be targeted.",
            "All® All animals are targeted regardless of type.",
            "None® No animals are to be targeted.",
            "Custom® Only types of animals defined in the list setting are targeted."
    });
    public final EntityTypeListSetting animalsCustom = new EntityTypeListSetting("Animals List", new EntityTypeList(EntityTypeList.ANIMALS()), new EntityTypeList(EntityTypeList.ANIMALS()), "List of animals to target.");
    public final BooleanSetting ignoreOwnPet = new BooleanSetting("Ignore Pets", true, "Enable to not attack tamed mobs of friends/self.");
    public final EnumSetting hostiles = new EnumSetting("Hostiles", Attack.None, new String[]{
            "This defines what hostile mobs should be targeted.",
            "All® All hostile mobs are targeted regardless of type.",
            "None® No hostile mobs are to be targeted.",
            "Custom® Only types of hostile mobs defined in the list setting are targeted."
    });
    public final EntityTypeListSetting hostilesCustom = new EntityTypeListSetting("Hostiles List", new EntityTypeList(EntityTypeList.HOSTILES()), new EntityTypeList(EntityTypeList.HOSTILES()), "List of hostile mobs to target.");
    public final EnumSetting misc = new EnumSetting("Misc", Attack.None, new String[]{
            "This defines what miscellaneous entities should be targeted.",
            "All® All miscellaneous entities are targeted regardless of type.",
            "None® No miscellaneous entities are to be targeted.",
            "Custom® Only types of miscellaneous entities defined in the list setting are targeted."
    });
    public final EntityTypeListSetting miscCustom = new EntityTypeListSetting("Misc List", new EntityTypeList(EntityTypeList.EMPTY()), new EntityTypeList(EntityTypeList.MISC_KA()), "List of miscellaneous entities to target.");
    public final BooleanSetting checkFriendlyFire = new BooleanSetting("Check Friendly Fire", true, "FriendlyFire hack integration to make sure you are not targeting whitelisted entities, despite Aimbot settings.");
    public final DoubleSetting range = new DoubleSetting("Range", 16.0, 4.0, 64.0, 1, "Blocks", "How far should the hack search for targets.");
    public final IntegerSetting delay = new IntegerSetting("Tick Delay", 6, 0, 20, "Ticks", "The time between attacking batches of targets.");
    public final BooleanSetting swap = new BooleanSetting("Swap To Bow", true, "Enable to swap to your bow before shooting with AutoFire.");
    public final BooleanSetting swapBack = new BooleanSetting("Swap Back", false, "Allow the hack to swap your hand back to the previous slot if swapped.");
    public final EnumSetting sort = new EnumSetting("Sort By", Sort.Distance, new String[]{
            "This defines behavior of how targets are prioritized.",
            "Distance® Attacks the closest entity first.",
            "Health® Attacks the entity with the least health first."
    });
    public final BooleanSetting esp = new BooleanSetting("ESP", true, "Enable to draw a box around targeted entities.");
    public final EnumSetting renderMode = new EnumSetting("ESP Mode", RenderMode.Fill, new String[]{
            "This is how the render will look.",
            "Outline® Draws a box around the edges.",
            "Fill® Draws a shaded box.",
            "Both® Draws a shaded box with outlined edges."
    });
    public final IntegerSetting lineWidth = new IntegerSetting("Line Width", 2, 1, 5, "None", "How thick the outline line should be.");
    public final IntegerSetting fillAlpha = new IntegerSetting("Fill Alpha", 50, 0, 255, "None", "How transparent the render should be. Lower values = more transparent.");
    public final ColorSetting esp_color = new ColorSetting("ESP Color", new Color(0, 0, 255, 255), "Sets the color of the ESP for target entities.");

    private Entity attackingEntity = null;

    private int attackDelay = 0;
    private int oldSlot = -1;

    @Override
    public void onEnable(boolean isNull) {
        this.attackDelay = this.delay.getValue();
    }

    @Override
    public void onDisable(boolean isNull) {
        this.attackingEntity = null;
        this.oldSlot = -1;
    }

    @Override
    public void onClientTick() {
        this.attackingEntity = null;

        if (this.attackDelay >= this.delay.getValue()) {
            this.attackDelay = 0;
        } else {
            this.attackDelay++;
            return;
        }

        if (this.autoFire.getValue() && !this.hasBowAndArrows()) {
            return;
        }

        double playerX = this.getPlayer().posX;
        double playerY = this.getPlayer().posY;
        double playerZ = this.getPlayer().posZ;

        HephFreecam freecam = this.getHackManager().getHack(HephFreecam.class);

        if (freecam != null && freecam.isEnabled()) {
            playerX = freecam.oldX;
            playerY = freecam.oldY;
            playerZ = freecam.oldZ;
        }

        ConcurrentHashMap<EntityRayCastHelper, Double> entitiesToTarget = new ConcurrentHashMap<>();

        final double finalPlayerX = playerX;
        final double finalPlayerY = playerY;
        final double finalPlayerZ = playerZ;

        this.getFilteredLoadedEntities().parallelStream().forEach(entity -> {
            if (entity == this.getPlayer() || entity instanceof FakePlayer) {
                return;
            }

            if (this.shouldTargetEntity(entity)) {
                double distance = this.getDistance(entity.posX - finalPlayerX, entity.posY - finalPlayerY, entity.posZ - finalPlayerZ);

                if (distance <= this.range.getValue()) {
                    boolean inFrustrum = !this.targetFrustrum.getValue() || RenderStatic.isBoundingBoxInFrustum(entity.boundingBox);

                    if (inFrustrum) {
                        entitiesToTarget.put(new EntityRayCastHelper(entity, finalPlayerX, finalPlayerY, finalPlayerZ), distance);
                    }
                }
            }
        });

        if (entitiesToTarget.isEmpty()) {
            return;
        }

        entitiesToTarget.entrySet().removeIf(entityRayCastHelperDoubleEntry -> !entityRayCastHelperDoubleEntry.getKey().canEntityBeTargeted());

        if (entitiesToTarget.isEmpty()) {
            return;
        }

        boolean swapped = false;

        if (this.autoFire.getValue()) {
            ItemStack mainItemStack = this.getInventory().getCurrentItem();

            if (mainItemStack == null || !(mainItemStack.getItem() instanceof ItemBow)) {
                if (this.swap.getValue()) {
                    swapped = this.swapToBow();

                } else {
                    return;
                }
            }

            if (swapped) {
                ItemStack checkItemStack = this.getInventory().getItemStack();

                if (checkItemStack == null || !(checkItemStack.getItem() instanceof ItemBow)) {
                    return;
                }
            }
        }

        List<Map.Entry<EntityRayCastHelper, Double>> entryList = new ArrayList<>(entitiesToTarget.entrySet());

        switch ((Sort) this.sort.getValue()) {
            case Health:
                entryList.sort(Comparator.comparing(entityDoubleEntry -> 20 - entityDoubleEntry.getKey().getEntity().heartsLife));
                break;
            default:
                entryList.sort(Map.Entry.comparingByValue());
                break;
        }

        Map.Entry<EntityRayCastHelper, Double> result = entryList.stream().findFirst().orElse(null);

        if (result != null) {
            this.attackingEntity = result.getKey().getEntity();

            this.attackEntity(result.getKey());
        }

        if (swapped && this.autoFire.getValue() && this.swapBack.getValue() && this.oldSlot != -1) {
            this.getInventory().currentItem = this.oldSlot;
            this.oldSlot = -1;
        }
    }

    @Override
    public void onRender3D(float renderPartialTicks) {
        if (!this.esp.getValue()) {
            return;
        }

        if (this.attackingEntity == null) {
            return;
        }

        AxisAlignedBB bb = this.attackingEntity.boundingBox;

        double dX = this.translateOffset(this.attackingEntity.lastTickPosX, this.attackingEntity.posX, renderPartialTicks);
        double dY = this.translateOffset(this.attackingEntity.lastTickPosY, this.attackingEntity.posY, renderPartialTicks);
        double dZ = this.translateOffset(this.attackingEntity.lastTickPosZ, this.attackingEntity.posZ, renderPartialTicks);

        double x = bb.minX - RenderManager.renderPosX + dX;
        double y = bb.minY - RenderManager.renderPosY + dY;
        double z = bb.minZ - RenderManager.renderPosZ + dZ;

        double wX = bb.maxX - RenderManager.renderPosX + dX;
        double wY = bb.maxY - RenderManager.renderPosY + dY;
        double wZ = bb.maxZ - RenderManager.renderPosZ + dZ;

        switch ((RenderMode) this.renderMode.getValue()) {
            case Outline:
                this.drawOutlineBox(x, y, z, wX, wY, wZ, this.lineWidth.getValue(), this.esp_color.getValueRainbow());
                break;
            case Fill:
                this.drawFillBox(x, y, z, wX, wY, wZ, new Color(this.esp_color.getValueRainbow().getRed(), this.esp_color.getValueRainbow().getGreen(), this.esp_color.getValueRainbow().getBlue(), this.fillAlpha.getValue()));
                break;
            case Both:
                this.drawFillBox(x, y, z, wX, wY, wZ, new Color(this.esp_color.getValueRainbow().getRed(), this.esp_color.getValueRainbow().getGreen(), this.esp_color.getValueRainbow().getBlue(), this.fillAlpha.getValue()));
                this.drawOutlineBox(x, y, z, wX, wY, wZ, this.lineWidth.getValue(), this.esp_color.getValueRainbow());
                break;
        }
    }

    private boolean hasBowAndArrows() {
        boolean hasBow = false;
        boolean hasArrows = false;

        for (int i = 0; i < 36; i++) {

            ItemStack stack = this.getInventory().mainInventory[i];

            if (stack == null) {
                continue;
            }

            if (!hasBow && i < 9) {
                Item item = stack.getItem();

                if (item == null) {
                    continue;
                }

                if (item instanceof ItemBow) {
                    hasBow = true;
                    continue;
                }
            }

            if (i > 9 && !hasBow) {
                continue;
            }

            if (!hasArrows) {
                Item item = stack.getItem();

                if (item == null) {
                    continue;
                }

                if (item == Item.arrow) {
                    hasArrows = true;
                }
            }
        }

        return hasBow && hasArrows;
    }

    private boolean shouldTargetEntity(Entity entity) {
        if (entity instanceof EntityLiving && !entity.isEntityAlive()) {
            return false;
        }

        if (this.checkFriendlyFire.getValue()) {
            FriendlyFire friendlyFire = this.getHackManager().getHack(FriendlyFire.class);

            if (friendlyFire != null && friendlyFire.isEnabled() && !friendlyFire.method.getValue().equals(FriendlyFire.Method.Raytrace)) {

                boolean result = friendlyFire.shouldProtectEntity(entity);

                if (result) {
                    return false;
                }
            }
        }

        if (this.players.getValue() && entity instanceof EntityOtherPlayerMP) {
            return (!this.ignoreFriends.getValue() || !this.getFriendManager().isFriend((EntityOtherPlayerMP) entity));
        }

        Class<? extends Entity> entityClass = entity.getClass();

        if (this.hostilesCustom.getFullValue().containsEntity(entityClass)) {

            switch ((Attack) this.hostiles.getValue()) {
                case All:
                    return true;
                case Custom:
                    return this.hostilesCustom.containsEntity(entityClass);
                case None:
                    return false;
            }
        }

        if (this.animalsCustom.getFullValue().containsEntity(entityClass)) {

            if (entity instanceof EntityWolf) {

                String owner = ((EntityWolf) entity).getWolfOwner();

                if (owner.isEmpty()) {
                    return this.shouldAttackAnimal(entityClass);
                }

                if (owner.equalsIgnoreCase(this.getPlayer().username)) {
                    return !this.ignoreOwnPet.getValue() && this.shouldAttackAnimal(entityClass);
                }

                if (this.getFriendManager().isFriend(owner)) {
                    return !this.ignoreFriends.getValue() && this.players.getValue();
                }

                return this.players.getValue();

            } else {
                return this.shouldAttackAnimal(entityClass);
            }
        }

        if (this.miscCustom.getFullValue().containsEntity(entityClass)) {

            switch ((Attack) this.misc.getValue()) {
                case All:
                    return true;
                case Custom:
                    return this.miscCustom.getValue().containsEntity(entityClass);
                case None:
                    return false;
            }
        }

        return false;
    }

    private boolean shouldAttackAnimal(Class<? extends Entity> entityClass) {
        switch ((Attack) this.animals.getValue()) {
            case All:
                return true;
            case Custom:
                return this.animalsCustom.containsEntity(entityClass);
            case None:
                return false;
        }

        return false;
    }

    private void attackEntity(EntityRayCastHelper entity) {
        Rotation rotation = entity.getRotationTo();

        if (rotation == null) {
            return;
        }

        if (this.autoFire.getValue()) {
            this.getRotationManager().addToRotationQueue(rotation, RotationPriority.Aimbot);

            this.sendPacketBypass(new Packet15Place(-1, -1, -1, 255, this.getInventory().getCurrentItem()));
            this.removeAnArrow();
            return;
        }

        this.getPlayer().rotationPitch = rotation.pitch;
        this.getPlayer().rotationYaw = rotation.yaw;
    }

    private void removeAnArrow() {
        for (int i = 0; i < 36; i++) {

            ItemStack stack = this.getInventory().mainInventory[i];

            if (stack == null) {
                continue;
            }

            if (stack.getItem() == Item.arrow) {

                if (stack.stackSize == 1) {
                    this.getInventory().mainInventory[i] = null;
                    break;
                }

                stack.stackSize -= 1;
                break;
            }
        }
    }

    private boolean swapToBow() {
        int oldSlot = this.getInventory().currentItem;
        int newSlot = -1;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = this.getInventory().mainInventory[i];

            if (stack == null) {
                continue;
            }

            if (stack.getItem() instanceof ItemBow) {
                newSlot = i;
                break;
            }
        }

        if (newSlot == -1) {
            return false;
        }

        this.getInventory().currentItem = newSlot;
        this.oldSlot = oldSlot;

        return true;
    }

    private enum Attack {
        All,
        None,
        Custom
    }

    private enum Sort {
        Distance,
        Health
    }

    public enum RenderMode {
        Outline,
        Fill,
        Both
    }
}
