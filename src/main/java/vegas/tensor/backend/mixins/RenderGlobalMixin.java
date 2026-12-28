package vegas.tensor.backend.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.TensorRedirect;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.variable.RenderBlockBreakEvent;
import vegas.tensor.backend.events.variable.RenderEntityEvent;
import vegas.tensor.backend.events.variable.RenderSelectionBoxEvent;
import vegas.tensor.backend.events.variable.RenderSkyEvent;
import vegas.tensor.feature.hacks.Chams;
import vegas.tensor.feature.hacks.CustomSky;
import vegas.tensor.misc.helpers.extensions.TensorImageBuffer;
import vegas.tensor.misc.imp.Globals;

import java.awt.*;

/**
 * @author Hoosiers
 * @since 03-27-2026
 */

@Mixin(value = RenderGlobal.class, priority = MixinPriority.VALUE)
public final class RenderGlobalMixin implements Globals {

    @Shadow
    private int glSkyList;

    @Shadow
    private int starGLCallList;

    @Shadow
    private int glSkyList2;

    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
    public void tensor_onRenderClouds(float partialTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.isXrayEnabled() && !this.getXray().clouds.getValue()) {
            ci.cancel();
            return;
        }

        if (!this.shouldCallEvent(RenderSkyEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(RenderSkyEvent.class).withVariables(RenderSkyEvent.Type.CLOUDS).call(true, event -> {

            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }

    @Inject(method = "renderClouds", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Tessellator;setColorRGBA_F(FFFF)V", shift = At.Shift.AFTER))
    public void tensor_onRenderCloudsInvoke(float partialTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.getMinecraft().gameSettings.fancyGraphics) {
            return;
        }

        if (this.getWorld().worldProvider.isHellWorld) {
            return;
        }

        if (!this.shouldCallEvent(RenderSkyEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(RenderSkyEvent.class).withVariables(RenderSkyEvent.Type.CLOUDS).call(true, event -> {

            if (event.isUpdated()) {
                Color color = event.getNewColor();

                Tessellator.instance.setColorRGBA_F(color.getRed() / 255F, color.getGreen() / 255F, color.getBlue() / 255F, 0.8F);
            }
        });
    }

    @Inject(method = "renderCloudsFancy", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Tessellator;setColorRGBA_F(FFFF)V", shift = At.Shift.AFTER))
    public void tensor_onRenderCloudsFancyInvoke(float partialTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.getWorld().worldProvider.isHellWorld) {
            return;
        }

        if (!this.shouldCallEvent(RenderSkyEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(RenderSkyEvent.class).withVariables(RenderSkyEvent.Type.CLOUDS).call(true, event -> {

            if (event.isUpdated()) {
                Color color = event.getNewColor();

                Tessellator.instance.setColorRGBA_F(color.getRed() / 255F, color.getGreen() / 255F, color.getBlue() / 255F, 0.8F);
            }
        });
    }

    @Inject(method = "renderCloudsFancy", at = @At("HEAD"))
    public void tensor_fixGLGlitchHead(float partialTicks, CallbackInfo ci) {
        GL11.glPushMatrix();
    }

    @Inject(method = "renderCloudsFancy", at = @At("TAIL"))
    public void tensor_fixGLGlitchTail(float partialTicks, CallbackInfo ci) {
        GL11.glPopMatrix();
    }

    @Inject(method = "drawSelectionBox", at = @At("HEAD"), cancellable = true)
    public void tensor_onDrawSelectionBox(EntityPlayer entityPlayer, MovingObjectPosition movingObjectPosition, int allFaces, ItemStack itemStack, float partialTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (allFaces == 0 && movingObjectPosition.typeOfHit == EnumMovingObjectType.TILE && this.shouldCallEvent(RenderSelectionBoxEvent.class)) {
            EventCache.getCachedEvent(RenderSelectionBoxEvent.class).withVariables(movingObjectPosition).call(true, event -> {

                if (event.isCancelled()) {
                    ci.cancel();
                }
            });
        }
    }

    @Inject(method = "drawBlockBreaking", at = @At("HEAD"), cancellable = true)
    public void tensor_onDrawBlockBreaking(EntityPlayer entityPlayer, MovingObjectPosition movingObjectPosition, int allFaces, ItemStack itemStack, float partialTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (entityPlayer != this.getPlayer()) {
            return;
        }

        if (allFaces == 0 && movingObjectPosition.typeOfHit == EnumMovingObjectType.TILE && this.shouldCallEvent(RenderBlockBreakEvent.class)) {
            EventCache.getCachedEvent(RenderBlockBreakEvent.class).withVariables(movingObjectPosition).call(true, event -> {

                if (event.isCancelled()) {
                    ci.cancel();
                }
            });
        }
    }

    @TensorRedirect
    @WrapOperation(method = "obtainEntitySkin", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/RenderEngine;obtainImageData(Ljava/lang/String;Lnet/minecraft/src/ImageBuffer;)Lnet/minecraft/src/ThreadDownloadImageData;", opcode = 1))
    public ThreadDownloadImageData tensor_onObtainEntitySkinImageBuffer(RenderEngine renderEngine, String skinURL, ImageBuffer imageBuffer, Operation<ThreadDownloadImageData> original) {
        if (skinURL.endsWith("files/tensor/cape.png")) {
            return renderEngine.obtainImageData(skinURL, new TensorImageBuffer());

        } else {
            return renderEngine.obtainImageData(skinURL, new ImageBufferDownload());
        }
    }

    @Inject(method = "renderEntities", at = @At("HEAD"))
    public void tensor_onRenderEntities(Vec3D player, ICamera camera, float partialTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        Chams chams = this.getHackManager().getHack(Chams.class);

        if (chams != null && chams.isEnabled()) {
            chams.resetEntityCache();
        }
    }

    @TensorRedirect
    @WrapOperation(method = "renderEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Entity;isInRangeToRenderVec3D(Lnet/minecraft/src/Vec3D;)Z"))
    public boolean tensor_onRenderEntitiesWithinRange(Entity entity, Vec3D camera, Operation<Boolean> original) {
        if (this.failsNullCheck()) {
            return entity.isInRangeToRenderVec3D(camera);
        }

        if (this.isXrayEnabled()) {
            return entity.isInRangeToRenderVec3D(camera);
        }

        if (!this.shouldCallEvent(RenderEntityEvent.class)) {
            return entity.isInRangeToRenderVec3D(camera);
        }

        RenderEntityEvent event = EventCache.getCachedEvent(RenderEntityEvent.class).withVariables(entity).call(true);

        if (event.isCancelled()) {
            return true;
        }

        return entity.isInRangeToRenderVec3D(camera);
    }

    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    public void tensor_onRenderSky(float renderTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.isNetherNullSafe()) {
            return;
        }

        CustomSky customSky = this.getHackManager().getHack(CustomSky.class);

        if (customSky == null || !customSky.isEnabled()) {
            return;
        }

        Vec3D customColor = customSky.getCustomColor();

        GL11.glDisable(GL11.GL_TEXTURE_2D);

        GL11.glColor4f((float) customColor.xCoord, (float) customColor.yCoord, (float) customColor.zCoord, 1F);

        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_FOG);

        GL11.glColor4f((float) customColor.xCoord, (float) customColor.yCoord, (float) customColor.zCoord, 1F);

        GL11.glCallList(this.glSkyList);

        GL11.glDisable(GL11.GL_FOG);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        RenderHelper.disableStandardItemLighting();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, 1);

        GL11.glPushMatrix();

        float celestialBrightness = 1.0F - this.getWorld().func_27162_g(renderTicks);

        GL11.glColor4f(1.0F, 1.0F, 1.0F, celestialBrightness);

        GL11.glTranslatef(0F, 0F, 0F);
        GL11.glRotatef(0.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(this.getWorld().getCelestialAngle(renderTicks) * 360.0F, 1.0F, 0.0F, 0.0F);

        if (customSky.renderSun.getValue()) {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, this.getRenderEngine().getTexture("/terrain/sun.png"));

            Tessellator.instance.startDrawingQuads();

            Tessellator.instance.addVertexWithUV(-30.0F, 100.0F, -30.0F, 0.0F, 0.0F);
            Tessellator.instance.addVertexWithUV(30.0F, 100.0F, -30.0F, 1.0F, 0.0F);
            Tessellator.instance.addVertexWithUV(30.0F, 100.0F, 30.0F, 1.0F, 1.0F);
            Tessellator.instance.addVertexWithUV(-30.0F, 100.0F, 30.0F, 0.0F, 1.0F);

            Tessellator.instance.draw();
        }

        if (customSky.renderMoon.getValue()) {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, this.getRenderEngine().getTexture("/terrain/moon.png"));

            Tessellator.instance.startDrawingQuads();

            Tessellator.instance.addVertexWithUV(-20.0F, -100.0F, 20.0F, 1.0F, 1.0F);
            Tessellator.instance.addVertexWithUV(20.0F, -100.0F, 20.0F, 0.0F, 1.0F);
            Tessellator.instance.addVertexWithUV(20.0F, -100.0F, -20.0F, 0.0F, 0.0F);
            Tessellator.instance.addVertexWithUV(-20.0F, -100.0F, -20.0F, 1.0F, 0.0F);

            Tessellator.instance.draw();
        }

        GL11.glDisable(GL11.GL_TEXTURE_2D);

        float starBrightness = this.getWorld().getStarBrightness(renderTicks) * celestialBrightness;

        if (starBrightness > 0.0F && customSky.renderStars.getValue()) {
            GL11.glColor4f(starBrightness, starBrightness, starBrightness, starBrightness);
            GL11.glCallList(this.starGLCallList);
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_FOG);

        GL11.glPopMatrix();

        GL11.glColor4f((float) customColor.xCoord, (float) customColor.yCoord, (float) customColor.zCoord, 1F);

        GL11.glDisable(GL11.GL_TEXTURE_2D);

        GL11.glCallList(this.glSkyList2);

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDepthMask(true);

        ci.cancel();
    }
}
