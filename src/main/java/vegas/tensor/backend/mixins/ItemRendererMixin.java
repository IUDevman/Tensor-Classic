package vegas.tensor.backend.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.TensorRedirect;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.variable.RenderOverlayEvent;
import vegas.tensor.feature.hacks.ViewModel;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 03-28-2026
 */

@Mixin(value = ItemRenderer.class, priority = MixinPriority.VALUE)
public abstract class ItemRendererMixin implements Globals {

    @Shadow
    public abstract void renderItem(EntityLiving arg, ItemStack arg2);

    @Shadow
    private MapItemRenderer field_28131_f;

    @Shadow
    private ItemStack itemToRender;

    @Shadow
    private float prevEquippedProgress;

    @Shadow
    private float equippedProgress;

    @Inject(method = "renderInsideOfBlock", at = @At("HEAD"), cancellable = true)
    public void tensor_onRenderInsideOfBlock(float partialTicks, int color, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(RenderOverlayEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(RenderOverlayEvent.class).withVariables(RenderOverlayEvent.Type.BLOCK).call(true, event -> {

            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }

    @Inject(method = "renderFireInFirstPerson", at = @At("HEAD"), cancellable = true)
    public void tensor_onRenderFireInFirstPerson(float partialTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(RenderOverlayEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(RenderOverlayEvent.class).withVariables(RenderOverlayEvent.Type.FIRE).call(true, event -> {

            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }

    @Inject(method = "renderWarpedTextureOverlay", at = @At("HEAD"), cancellable = true)
    public void tensor_onRenderWarpedTextureOverlay(float partialTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(RenderOverlayEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(RenderOverlayEvent.class).withVariables(RenderOverlayEvent.Type.WATER).call(true, event -> {

            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }

    @TensorRedirect
    @WrapOperation(method = "updateEquippedItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/InventoryPlayer;getCurrentItem()Lnet/minecraft/src/ItemStack;"))
    public ItemStack tensor_updateEquippedItemSlot9Fix(InventoryPlayer inventoryPlayer, Operation<ItemStack> original) {
        if (inventoryPlayer.currentItem == 9) {
            return inventoryPlayer.getStackInSlot(9);
        }

        return inventoryPlayer.getCurrentItem();
    }

    @Inject(method = "renderItemInFirstPerson", at = @At("HEAD"), cancellable = true)
    public void tensor_onRenderItemInFirstPerson(float renderPartialTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.getMinecraft().gameSettings.thirdPersonView) {
            return;
        }

        ViewModel viewModel = this.getHackManager().getHack(ViewModel.class);

        if (viewModel == null || !viewModel.isEnabled()) {
            return;
        }

        float equippedProgress = this.prevEquippedProgress + (this.equippedProgress - this.prevEquippedProgress) * renderPartialTicks;
        float rotation = this.getPlayer().prevRotationPitch + (this.getPlayer().rotationPitch - this.getPlayer().prevRotationPitch) * renderPartialTicks;


        GL11.glPushMatrix();

        GL11.glRotatef(rotation, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(this.getPlayer().prevRotationYaw + (this.getPlayer().rotationYaw - this.getPlayer().prevRotationYaw) * renderPartialTicks, 0.0F, 1.0F, 0.0F);
        RenderHelper.enableStandardItemLighting();

        GL11.glPopMatrix();

        float baseColor = this.getWorld().method_1782(MathHelper.floor_double(this.getPlayer().posX), MathHelper.floor_double(this.getPlayer().posY), MathHelper.floor_double(this.getPlayer().posZ));

        if (this.itemToRender != null) {
            int itemColor = Item.itemsList[this.itemToRender.itemID].getColorFromDamage(this.itemToRender.getItemDamage());

            GL11.glColor4f(baseColor * ((itemColor >> 16 & 255) / 255.0F), baseColor * ((itemColor >> 8 & 255) / 255.0F), baseColor * ((itemColor & 255) / 255.0F), 1.0F);

        } else {
            GL11.glColor4f(baseColor, baseColor, baseColor, 1.0F);
        }

        if (this.itemToRender != null && this.itemToRender.itemID == Item.mapItem.shiftedIndex) {
            GL11.glPushMatrix();

            float rotateY = this.getPlayer().getSwingProgress(renderPartialTicks);
            float rotateZ = MathHelper.sin(rotateY * (float) Math.PI);
            float rotateX = MathHelper.sin(MathHelper.sqrt_float(rotateY) * (float) Math.PI);

            GL11.glTranslatef(-rotateX * 0.4F, MathHelper.sin(MathHelper.sqrt_float(rotateY) * (float) Math.PI * 2.0F) * 0.2F, -rotateZ * 0.2F);

            rotateY = 1.0F - rotation / 45.0F + 0.1F;

            if (rotateY < 0.0F) {
                rotateY = 0.0F;

            } else if (rotateY > 1.0F) {
                rotateY = 1.0F;
            }

            rotateY = -MathHelper.cos(rotateY * (float) Math.PI) * 0.5F + 0.5F;

            GL11.glTranslatef(0.0F, 0.0F * 0.8F - (1.0F - equippedProgress) * 1.2F - rotateY * 0.5F + 0.04F, -0.9F * 0.8F);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(rotateY * -85.0F, 0.0F, 0.0F, 1.0F);

            GL11.glEnable(GL12.GL_RESCALE_NORMAL);

            GL11.glBindTexture(GL11.GL_TEXTURE_2D, this.getRenderEngine().getTextureForDownloadableImage(this.getPlayer().skinUrl, this.getPlayer().getEntityTexture()));

            for (int i = 0; i < 2; ++i) {
                GL11.glPushMatrix();

                GL11.glTranslatef(-0.0F, -0.6F, 1.1F * (float) (i * 2 - 1));
                GL11.glRotatef((float) (-45 * (i * 2 - 1)), 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(59.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef((float) (-65 * (i * 2 - 1)), 0.0F, 1.0F, 0.0F);
                GL11.glScalef(1.0F, 1.0F, 1.0F);

                ((RenderPlayer) RenderManager.instance.getEntityRenderObject(this.getPlayer())).drawFirstPersonHand();

                GL11.glPopMatrix();
            }

            rotateZ = this.getPlayer().getSwingProgress(renderPartialTicks);
            rotateX = MathHelper.sin(rotateZ * rotateZ * (float) Math.PI);
            float rotateAngle = MathHelper.sin(MathHelper.sqrt_float(rotateZ) * (float) Math.PI);

            GL11.glRotatef(-rotateX * 20.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-rotateAngle * 20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-rotateAngle * 80.0F, 1.0F, 0.0F, 0.0F);

            GL11.glScalef(0.38F, 0.38F, 0.38F);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(-1.0F, -1.0F, 0.0F);
            GL11.glScalef(0.015625F, 0.015625F, 0.015625F);

            this.getRenderEngine().bindTexture(this.getRenderEngine().getTexture("/misc/mapbg.png"));

            GL11.glNormal3f(0.0F, 0.0F, -1.0F);

            Tessellator.instance.startDrawingQuads();
            Tessellator.instance.addVertexWithUV(-7, 128 + 7, 0.0F, 0.0F, 1.0F);
            Tessellator.instance.addVertexWithUV(128 + 7, 128 + 7, 0.0F, 1.0F, 1.0F);
            Tessellator.instance.addVertexWithUV(128 + 7, -7, 0.0F, 1.0F, 0.0F);
            Tessellator.instance.addVertexWithUV(-7, -7, 0.0F, 0.0F, 0.0F);
            Tessellator.instance.draw();

            this.field_28131_f.func_28157_a(this.getPlayer(), this.getRenderEngine(), Item.mapItem.func_28012_a(this.itemToRender, this.getWorld()));

            GL11.glPopMatrix();

        } else if (this.itemToRender != null) {
            GL11.glPushMatrix();

            float rotateY = this.getPlayer().getSwingProgress(renderPartialTicks);
            float rotateZ = MathHelper.sin(rotateY * (float) Math.PI);
            float rotateX = MathHelper.sin(MathHelper.sqrt_float(rotateY) * (float) Math.PI);

            GL11.glTranslatef(-rotateX * 0.4F, MathHelper.sin(MathHelper.sqrt_float(rotateY) * (float) Math.PI * 2.0F) * 0.2F, -rotateZ * 0.2F);
            GL11.glTranslatef(0.7F * 0.8F, -0.65F * 0.8F - (1.0F - equippedProgress) * 0.6F, -0.9F * 0.8F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            GL11.glRotatef(-MathHelper.sin(this.getPlayer().getSwingProgress(renderPartialTicks) * this.getPlayer().getSwingProgress(renderPartialTicks) * (float) Math.PI) * 20.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-MathHelper.sin(MathHelper.sqrt_float(this.getPlayer().getSwingProgress(renderPartialTicks)) * (float) Math.PI) * 20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-MathHelper.sin(MathHelper.sqrt_float(this.getPlayer().getSwingProgress(renderPartialTicks)) * (float) Math.PI) * 80.0F, 1.0F, 0.0F, 0.0F);
            GL11.glScalef(0.4F, 0.4F, 0.4F);

            if (this.itemToRender.getItem().shouldRotateAroundWhenRendering()) {
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            GL11.glTranslated(viewModel.x.getValue(), viewModel.y.getValue(), viewModel.z.getValue());

            double scale = viewModel.scale.getValue();

            if (scale != 1) {
                GL11.glScaled(scale, scale, scale);
            }

            this.renderItem(this.getPlayer(), this.itemToRender);

            GL11.glPopMatrix();

        } else if (viewModel.renderHand.getValue()) {
            GL11.glPushMatrix();

            GL11.glTranslatef(-MathHelper.sin(MathHelper.sqrt_float(this.getPlayer().getSwingProgress(renderPartialTicks)) * (float) Math.PI) * 0.3F, MathHelper.sin(MathHelper.sqrt_float(this.getPlayer().getSwingProgress(renderPartialTicks)) * (float) Math.PI * 2.0F) * 0.4F, -MathHelper.sin(this.getPlayer().getSwingProgress(renderPartialTicks) * (float) Math.PI) * 0.4F);
            GL11.glTranslatef(0.8F * 0.8F, -0.75F * 0.8F - (1.0F - equippedProgress) * 0.6F, -0.9F * 0.8F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            GL11.glRotatef(MathHelper.sin(MathHelper.sqrt_float(this.getPlayer().getSwingProgress(renderPartialTicks)) * (float) Math.PI) * 70.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-MathHelper.sin(this.getPlayer().getSwingProgress(renderPartialTicks) * this.getPlayer().getSwingProgress(renderPartialTicks) * (float) Math.PI) * 20.0F, 0.0F, 0.0F, 1.0F);

            GL11.glBindTexture(GL11.GL_TEXTURE_2D, this.getRenderEngine().getTextureForDownloadableImage(this.getPlayer().skinUrl, this.getPlayer().getEntityTexture()));

            GL11.glTranslatef(-1.0F, 3.6F, 3.5F);
            GL11.glRotatef(120.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(200.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(1.0F, 1.0F, 1.0F);
            GL11.glTranslatef(5.6F, 0.0F, 0.0F);
            GL11.glScalef(1.0F, 1.0F, 1.0F);

            if (viewModel.applyHandScale.getValue()) {
                double scale = viewModel.scale.getValue();

                if (scale != 1) {
                    GL11.glScaled(scale, scale, scale);
                }
            }

            ((RenderPlayer) RenderManager.instance.getEntityRenderObject(this.getPlayer())).drawFirstPersonHand();

            GL11.glPopMatrix();
        }

        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();

        ci.cancel();
    }
}
