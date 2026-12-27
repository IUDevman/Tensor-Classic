package vegas.tensor.backend.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.src.GuiIngame;
import net.minecraft.src.ItemStack;
import net.minecraft.src.ScaledResolution;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.constant.PreRender2DEvent;
import vegas.tensor.backend.events.constant.Render2DEvent;
import vegas.tensor.backend.events.variable.RenderOverlayEvent;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 03-20-2026
 */

@Mixin(value = GuiIngame.class, priority = MixinPriority.VALUE)
public abstract class GuiIngameMixin implements Globals {

    @Shadow
    private Minecraft mc;

    @Shadow
    protected abstract void renderInventorySlot(int slot, int width, int height, float partialTicks);

    @Inject(method = "renderGameOverlay", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 0, shift = At.Shift.BEFORE), remap = false)
    public void tensor_onRenderGameOverlayInvoke(float partialTicks, boolean flag, int x, int y, CallbackInfo ci) {
        if (this.failsNullCheck() || this.getInGameGUI() == null) {
            return;
        }

        EventCache.getCachedEvent(PreRender2DEvent.class).call(false);
    }

    @Inject(method = "renderGameOverlay", at = @At("TAIL"))
    public void tensor_onRenderGameOverlayTail(float partialTicks, boolean flag, int x, int y, CallbackInfo ci) {
        if (this.failsNullCheck() || this.getInGameGUI() == null) {
            return;
        }

        EventCache.getCachedEvent(Render2DEvent.class).call(false);
    }

    @Inject(method = "renderVignette", at = @At("HEAD"), cancellable = true)
    public void tensor_onRenderVignette(float partialTicks, int x, int y, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(RenderOverlayEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(RenderOverlayEvent.class).withVariables(RenderOverlayEvent.Type.VIGNETTE).call(true, event -> {

            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }

    @Inject(method = "renderPumpkinBlur", at = @At("HEAD"), cancellable = true)
    public void tensor_onRenderPumpkinBlur(int x, int y, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(RenderOverlayEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(RenderOverlayEvent.class).withVariables(RenderOverlayEvent.Type.PUMPKIN).call(true, event -> {

            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }

    @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
    public void tensor_onRenderPortalOverlay(float partialTicks, int x, int y, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(RenderOverlayEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(RenderOverlayEvent.class).withVariables(RenderOverlayEvent.Type.PORTAL).call(true, event -> {
            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }

    @Inject(method = "renderGameOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/RenderHelper;disableStandardItemLighting()V", shift = At.Shift.BEFORE))
    public void tensor_onRenderGameOverlaySlot9Fix(float partialTicks, boolean flag, int x, int y, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.getInventory().currentItem != 9) {
            return;
        }

        ItemStack slot9 = this.getInventory().getStackInSlot(9);

        if (slot9 == null) {
            return;
        }

        ScaledResolution sr = new ScaledResolution(this.mc.gameSettings, this.mc.displayWidth, this.mc.displayHeight);
        this.renderInventorySlot(9, sr.getScaledWidth() / 2 - 90 + 9 * 20 + 2, sr.getScaledHeight() - 16 - 3, partialTicks);
    }
}
