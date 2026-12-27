package vegas.tensor.feature.hacks;

import net.minecraft.src.*;
import vegas.tensor.misc.helpers.entity.EntityTypeList;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.hack.render.Render3DHack;
import vegas.tensor.misc.imp.hack.render.RenderOrder;
import vegas.tensor.misc.imp.render.RenderStatic;
import vegas.tensor.misc.imp.setting.settings.*;

import java.awt.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Hoosiers
 * @since 03-31-2026
 */

@Hack.Info(name = "EntityESP", category = Category.Render, description = "Outlines selected entity bounding boxes.")
public final class EntityESP extends Render3DHack {

    @Override
    public RenderOrder getRenderOrder() {
        return RenderOrder.EntityESP;
    }

    public final BooleanSetting players = new BooleanSetting("Players", true, "Enable to draw ESP for players.");
    public final BooleanSetting friends = new BooleanSetting("Friends", true, "Enable to draw ESP for friends.");
    public final BooleanSetting animals = new BooleanSetting("Animals", true, "Enable to draw ESP for animals. Modify what types in the list below.");
    public final EntityTypeListSetting customAnimals = new EntityTypeListSetting("Animals List", new EntityTypeList(EntityTypeList.ANIMALS()), new EntityTypeList(EntityTypeList.ANIMALS()), "List of animals to render ESP for.");
    public final BooleanSetting hostiles = new BooleanSetting("Hostiles", true, "Enable to draw ESP for hostile mobs. Modify what types in the list below.");
    public final EntityTypeListSetting customHostiles = new EntityTypeListSetting("Hostiles List", new EntityTypeList(EntityTypeList.HOSTILES()), new EntityTypeList(EntityTypeList.HOSTILES()), "List of hostile mobs to render ESP for.");
    public final BooleanSetting items = new BooleanSetting("Items", false, "Enable to draw ESP for items.");
    public final BooleanSetting misc = new BooleanSetting("Misc", false, "Enable to draw ESP for miscellaneous entities. Modify what types in the list below.");
    public final EntityTypeListSetting customMisc = new EntityTypeListSetting("Misc List", new EntityTypeList(EntityTypeList.EMPTY()), new EntityTypeList(EntityTypeList.MISC()), "List of miscellaneous entities to render ESP for.");
    public final ColorSetting playersColor = new ColorSetting("Player Color", Color.ORANGE, "Sets the color of renders for players.");
    public final ColorSetting friendsColor = new ColorSetting("Friend Color", Color.CYAN, "Sets the color of renders for friends.");
    public final ColorSetting animalsColor = new ColorSetting("Animal Color", Color.GREEN, "Sets the color of renders for animals.");
    public final ColorSetting hostilesColor = new ColorSetting("Hostile Color", Color.RED, "Sets the color of renders for hostile mobs.");
    public final ColorSetting itemColor = new ColorSetting("Item Color", Color.YELLOW, "Sets the color of renders for items.");
    public final ColorSetting miscColor = new ColorSetting("Misc Color", Color.PINK, "Sets the color of renders for miscellaneous entities.");
    public final BooleanSetting frustrum = new BooleanSetting("Frustrum Renders", true, "Speed boost. Only render ESP for entities in the player's vision.");
    public final EnumSetting mode = new EnumSetting("Render", Mode.Outline, new String[]{
            "This is how the render will look.",
            "Outline® Draws a box around the edges.",
            "Fill® Draws a shaded box.",
            "Both® Draws a shaded box with outlined edges."
    });
    public final IntegerSetting lineWidth = new IntegerSetting("Line Width", 2, 1, 5, "None", "How thick the outline line should be.");
    public final IntegerSetting fillAlpha = new IntegerSetting("Fill Alpha", 50, 0, 255, "None", "How transparent the render should be. Lower values = more transparent.");

    private final ConcurrentHashMap<Entity, Color> entitiesWithColorToRender = new ConcurrentHashMap<>();

    @Override
    public void onDisable(boolean isNull) {
        this.entitiesWithColorToRender.clear();
    }

    @Override
    public void onClientTick() {
        this.entitiesWithColorToRender.clear();

        final boolean shouldItems = !(this.getHackManager().getHack(NoItemRender.class) != null && this.getHackManager().getHack(NoItemRender.class).isEnabled());

        this.getFilteredLoadedEntities().parallelStream().forEach(entity -> {
            if (entity instanceof EntityOtherPlayerMP) {

                EntityOtherPlayerMP otherPlayer = (EntityOtherPlayerMP) entity;

                if (this.friends.getValue() && this.getFriendManager().isFriend(otherPlayer.username)) {
                    this.entitiesWithColorToRender.put(otherPlayer, this.friendsColor.getValueRainbow());
                    return;
                }

                if (this.players.getValue()) {
                    this.entitiesWithColorToRender.put(otherPlayer, this.playersColor.getValueRainbow());
                    return;
                }

                return;
            }

            Class<? extends Entity> entityClass = entity.getClass();

            if (this.animals.getValue() && this.customAnimals.containsEntity(entityClass)) {
                this.entitiesWithColorToRender.put(entity, this.animalsColor.getValueRainbow());
                return;
            }

            if (this.hostiles.getValue() && this.customHostiles.containsEntity(entityClass)) {
                this.entitiesWithColorToRender.put(entity, this.hostilesColor.getValueRainbow());
                return;
            }

            if (shouldItems && this.items.getValue() && entity instanceof EntityItem) {
                this.entitiesWithColorToRender.put(entity, this.itemColor.getValueRainbow());
                return;
            }

            if (this.misc.getValue() && this.customMisc.containsEntity(entityClass)) {
                this.entitiesWithColorToRender.put(entity, this.miscColor.getValueRainbow());
            }
        });
    }

    @Override
    public void onRender3D(float renderPartialTicks) {
        if (this.frustrum.getValue()) {
            RenderStatic.setFrustrumPosition(RenderManager.renderPosX, RenderManager.renderPosY, RenderManager.renderPosZ);

            this.entitiesWithColorToRender.forEach((entity, color) -> {
                if (RenderStatic.isBoundingBoxInFrustum(entity.boundingBox)) {
                    this.renderESPForEntity(entity, color, renderPartialTicks);
                }
            });

        } else {
            this.entitiesWithColorToRender.forEach((entity, color) -> this.renderESPForEntity(entity, color, renderPartialTicks));
        }
    }

    private void renderESPForEntity(Entity entity, Color color, float renderPartialTicks) {
        AxisAlignedBB bb = entity.boundingBox;

        double dX = this.translateOffset(entity.lastTickPosX, entity.posX, renderPartialTicks);
        double dY = this.translateOffset(entity.lastTickPosY, entity.posY, renderPartialTicks);
        double dZ = this.translateOffset(entity.lastTickPosZ, entity.posZ, renderPartialTicks);

        double x = bb.minX - RenderManager.renderPosX + dX;
        double y = bb.minY - RenderManager.renderPosY + dY;
        double z = bb.minZ - RenderManager.renderPosZ + dZ;

        double wX = bb.maxX - RenderManager.renderPosX + dX;
        double wY = bb.maxY - RenderManager.renderPosY + dY;
        double wZ = bb.maxZ - RenderManager.renderPosZ + dZ;

        switch ((Mode) this.mode.getValue()) {
            case Outline:
                this.drawOutlineBox(x, y, z, wX, wY, wZ, this.lineWidth.getValue(), color);
                break;
            case Fill:
                this.drawFillBox(x, y, z, wX, wY, wZ, new Color(color.getRed(), color.getGreen(), color.getBlue(), this.fillAlpha.getValue()));
                break;
            case Both:
                this.drawFillBox(x, y, z, wX, wY, wZ, new Color(color.getRed(), color.getGreen(), color.getBlue(), this.fillAlpha.getValue()));
                this.drawOutlineBox(x, y, z, wX, wY, wZ, this.lineWidth.getValue(), color);
                break;
        }
    }

    public enum Mode {
        Outline,
        Fill,
        Both
    }
}
