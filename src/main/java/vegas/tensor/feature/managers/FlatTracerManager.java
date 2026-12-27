package vegas.tensor.feature.managers;

import net.minecraft.src.Tessellator;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;
import vegas.tensor.backend.events.constant.PreRender2DEvent;
import vegas.tensor.backend.events.constant.Render3DEvent;
import vegas.tensor.misc.event.EventAction;
import vegas.tensor.misc.event.imp.EventPriority;
import vegas.tensor.misc.imp.manager.Manager;
import vegas.tensor.misc.imp.render.Render2D;
import vegas.tensor.misc.imp.render.Tracer;

import java.awt.*;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * @author Hoosiers
 * @since 12-22-2026
 */

public class FlatTracerManager implements Manager, Render2D {

    @Override
    public String getName() {
        return "FlatTracerManager";
    }

    private final List<Tracer> tracers = new ArrayList<>();

    private final FloatBuffer modelView = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer projection = BufferUtils.createFloatBuffer(16);
    private final IntBuffer viewport = BufferUtils.createIntBuffer(16);
    private final FloatBuffer winPos = BufferUtils.createFloatBuffer(3);

    private boolean matricesCaptured;

    @SuppressWarnings("unused")
    public final EventAction<PreRender2DEvent> preRender2DEventAction = this.addEventAction(this, new EventAction<>(PreRender2DEvent.class, EventPriority.High, event -> {
        if (this.failsNullCheck() || this.tracers.isEmpty()) {
            return;
        }

        this.drawFlatTracers();
    }));

    @SuppressWarnings("unused")
    public final EventAction<Render3DEvent> render3DEventAction = this.addEventAction(this, new EventAction<>(Render3DEvent.class, EventPriority.Highest, event -> {
        this.tracers.clear();
        this.matricesCaptured = false;
    }));

    public void addFlatTracer(double renderX, double renderY, double renderZ, Color color, int lineWidth) {
        if (!this.matricesCaptured) {
            this.modelView.clear();
            this.projection.clear();
            this.viewport.clear();

            GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, this.modelView);
            GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, this.projection);
            GL11.glGetInteger(GL11.GL_VIEWPORT, this.viewport);

            this.matricesCaptured = true;
        }

        int width = this.viewport.get(2);
        int height = this.viewport.get(3);

        float centerX = width / 2f;
        float centerY = height / 2f;

        this.winPos.clear();

        if (!GLU.gluProject((float) renderX, (float) renderY, (float) renderZ, this.modelView, this.projection, this.viewport, this.winPos)) {
            return;
        }

        this.winPos.rewind();

        float sX = this.winPos.get(0);
        float sY = height - this.winPos.get(1);
        float sZ = this.winPos.get(2);

        boolean behind = sZ < 0f || sZ > 1f;

        if (behind) {
            sX = centerX - (sX - centerX);
            sY = centerY - (sY - centerY);
        }

        float dX = sX - centerX;
        float dY = sY - centerY;

        if (behind || Math.abs(dX) > centerX || Math.abs(dY) > centerY) {
            if (dX == 0f && dY == 0f) {
                sX = centerX;
                sY = 0;

            } else {
                float scaleX = dX != 0f ? centerX / Math.abs(dX) : Float.MAX_VALUE;
                float scaleY = dY != 0f ? centerY / Math.abs(dY) : Float.MAX_VALUE;
                float scale = Math.min(scaleX, scaleY);

                sX = centerX + dX * scale;
                sY = centerY + dY * scale;
            }
        }

        this.tracers.add(new Tracer(sX, sY, color.getRGB(), Math.max(1, lineWidth)));
    }

    private void drawFlatTracers() {
        int width = getMinecraft().displayWidth;
        int height = getMinecraft().displayHeight;

        this.tracers.sort(Comparator.comparingInt(t -> t.width));

        GL11.glMatrixMode(GL11.GL_PROJECTION);

        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glOrtho(0, width, height, 0, -1, 1);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);

        GL11.glPushMatrix();
        GL11.glLoadIdentity();

        boolean depthWasEnabled = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean smoothWasEnabled = GL11.glIsEnabled(GL11.GL_LINE_SMOOTH);

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_LINE_SMOOTH);

        GL11.glDepthMask(false);

        this.startFlatGL(false);

        int currentWidth = -1;

        for (Tracer tracer : this.tracers) {
            if (tracer.width != currentWidth) {
                if (currentWidth != -1) {
                    Tessellator.instance.draw();
                }

                currentWidth = tracer.width;

                GL11.glLineWidth(currentWidth);

                Tessellator.instance.startDrawing(GL11.GL_LINES);
            }

            int r = (tracer.color >> 16) & 0xFF;
            int g = (tracer.color >> 8) & 0xFF;
            int b = tracer.color & 0xFF;
            int a = (tracer.color >> 24) & 0xFF;

            Tessellator.instance.setColorRGBA(r, g, b, a);
            Tessellator.instance.addVertex(width / 2.0, height / 2.0, 0);

            Tessellator.instance.setColorRGBA(r, g, b, a);
            Tessellator.instance.addVertex(tracer.sX, tracer.sY, 0);
        }

        if (currentWidth != -1) {
            Tessellator.instance.draw();
        }

        this.finishFlatGL(false);

        GL11.glLineWidth(1.0f);
        GL11.glDepthMask(true);

        if (depthWasEnabled) {
            GL11.glEnable(GL11.GL_DEPTH_TEST);
        }

        if (smoothWasEnabled) {
            GL11.glEnable(GL11.GL_LINE_SMOOTH);
        }

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();

        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();
    }
}