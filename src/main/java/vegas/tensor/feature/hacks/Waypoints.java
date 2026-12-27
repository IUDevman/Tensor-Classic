package vegas.tensor.feature.hacks;

import vegas.tensor.misc.helpers.waypoint.Waypoint;
import vegas.tensor.misc.helpers.waypoint.WaypointList;
import vegas.tensor.misc.helpers.waypoint.WaypointRender;
import vegas.tensor.misc.imp.hack.Category;
import vegas.tensor.misc.imp.hack.Hack;
import vegas.tensor.misc.imp.hack.render.Render3DHack;
import vegas.tensor.misc.imp.hack.render.RenderOrder;
import vegas.tensor.misc.imp.setting.settings.*;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author Hoosiers
 * @since 04-07-2026
 */

@Hack.Info(name = "Waypoints", category = Category.Render, description = "Renders defined markers in your world for pathfinding.")
public final class Waypoints extends Render3DHack {

    @Override
    public RenderOrder getRenderOrder() {
        return RenderOrder.Waypoints;
    }

    @Override
    public boolean overridesBlockGL() {
        return true;
    }

    public final WaypointListSetting waypointList = new WaypointListSetting("List", new WaypointList(WaypointList.EMPTY()), "", "Add, remove, or toggle waypoints.");
    public final BooleanSetting title = new BooleanSetting("Title", true, "Render the name of the waypoint.");
    public final BooleanSetting showCoords = new BooleanSetting("Show Coordinates", true, "Render the coordinates of the waypoint.");
    public final BooleanSetting showDistance = new BooleanSetting("Show Distance", false, "Render the distance the player is to the waypoint.");
    public final DoubleSetting tagScale = new DoubleSetting("Tag Scale", 1.00, 0.10, 2.00, 2, "None", "How big the tag should be.");
    public final IntegerSetting tagDistanceMultiplier = new IntegerSetting("Tag Distance Multiplier", 8, 2, 10, "None", "How big the tag should be far away. Higher values = larger tag far away.");
    public final BooleanSetting tagBackground = new BooleanSetting("Tag Background", false, "Applies a flat background to the waypoint tag render.");
    public final ColorNoAlphaSetting tagTextColor = new ColorNoAlphaSetting("Text Color", WaypointRender.defaultTagTextColor, "Sets the color of the waypoint tag text.");
    public final ColorSetting tagBackgroundColor = new ColorSetting("Background Color", WaypointRender.defaultBackgroundColor, "Sets the color of the waypoint tag background if enabled.");
    public final EnumSetting renderMode = new EnumSetting("Render Mode", Mode.Monolith, new String[]{
            "This is how waypoint boxes will be displayed.",
            "Prism® Renders a 1x6 box.",
            "Monolith® Tall box that extends from the void to high in the air.",
            "None® No boxes rendered."
    });
    public final BooleanSetting onlyCloseMonoliths = new BooleanSetting("Only Close Monoliths", false, "Only spawns monolith waypoints if within the player's render distance.");
    public final EnumSetting renderType = new EnumSetting("Render Type", Type.Both, new String[]{
            "This is how the render will look.",
            "Outline® Draws a box around the edges.",
            "Fill® Draws a shaded box.",
            "Both® Draws a shaded box with outlined edges."
    });
    public final IntegerSetting boxLineWidth = new IntegerSetting("Box Line Width", WaypointRender.defaultBoxLineWidth, 1, 5, "None", "How thick the outline line should be.");
    public final IntegerSetting boxFillAlpha = new IntegerSetting("Box Fill Alpha", WaypointRender.defaultBoxFillAlpha, 0, 255, "None", "How transparent the render should be. Lower values = more transparent.");
    public final ColorSetting boxColor = new ColorSetting("Box Color", WaypointRender.defaultBoxColor, "Sets the color of the waypoint render.");

    public final CopyOnWriteArrayList<Waypoint> waypointsToRender = new CopyOnWriteArrayList<>();

    private int renderDistance = 256;

    @Override
    public void onDisable(boolean isNull) {
        this.waypointsToRender.clear();
    }

    @Override
    public void onClientTick() {
        this.waypointsToRender.clear();
        this.waypointsToRender.addAll(this.waypointList.getValue().getSortedWaypointsFor(!this.isNetherNullSafe(), this.getWaypointServerName()));

        this.renderDistance = this.getMaxXZForRenderDistance();
    }

    @Override
    public void onRender3D(float renderPartialTicks) {
        this.waypointsToRender.forEach(waypoint -> {

            if (waypoint.isEnabled()) {
                WaypointRender.RenderType type = null;

                switch ((Type) this.renderType.getValue()) {
                    case Fill:
                        type = WaypointRender.RenderType.Fill;
                        break;
                    case Outline:
                        type = WaypointRender.RenderType.Outline;
                        break;
                    case Both:
                        type = WaypointRender.RenderType.Both;
                        break;
                }

                boolean renderBox = false;
                boolean monolith = false;

                switch ((Mode) this.renderMode.getValue()) {
                    case None:
                        renderBox = false;
                        monolith = false;
                        break;
                    case Monolith:
                        renderBox = false;
                        monolith = true;
                        break;
                    case Prism:
                        renderBox = true;
                        monolith = false;
                        break;
                }

                waypoint.getRender().render(
                        this.title.getValue(),
                        this.showCoords.getValue(),
                        this.showDistance.getValue(),
                        this.tagBackground.getValue(),
                        this.tagScale.getValue(),
                        this.tagDistanceMultiplier.getValue(),
                        this.tagTextColor.getValueRainbow(),
                        this.tagBackgroundColor.getValueRainbow(),
                        renderBox,
                        monolith,
                        onlyCloseMonoliths.getValue(),
                        type,
                        this.boxLineWidth.getValue(),
                        this.boxColor.getValueRainbow(),
                        this.boxFillAlpha.getValue(),
                        this.renderDistance);
            }
        });
    }

    private enum Mode {
        Prism,
        Monolith,
        None
    }

    private enum Type {
        Outline,
        Fill,
        Both,
    }
}
