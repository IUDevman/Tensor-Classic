package vegas.tensor.backend.mixins;

import net.minecraft.src.GuiConnectFailed;
import net.minecraft.src.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.feature.hacks.CombatLog;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 04-11-2026
 */

@Mixin(value = GuiConnectFailed.class, priority = MixinPriority.VALUE)
public abstract class GuiConnectFailedMixin extends GuiScreen implements Globals {

    @Inject(method = "<init>", at = @At("TAIL"))
    public void tensor_onInit(String errorMessage, String errorDetail, Object[] errorDetails, CallbackInfo ci) {
        if (!this.isAutoReconnectEnabled()) {
            return;
        }

        this.getAutoReconnect().setUp();
    }

    @Inject(method = "updateScreen", at = @At("TAIL"))
    public void tensor_onUpdateScreen(CallbackInfo ci) {
        if (!this.isAutoReconnectEnabled()) {
            return;
        }

        this.getAutoReconnect().updateScreen();
    }

    @Inject(method = "drawScreen", at = @At("TAIL"))
    public void tensor_onDrawScreen(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!this.isAutoReconnectEnabled()) {
            CombatLog combatLog = this.getHackManager().getHack(CombatLog.class);

            if (combatLog != null && combatLog.isEnabled() && combatLog.hasDisconnected()) {
                combatLog.drawScreen(this.width, this.height);
            }

            return;
        }

        this.getAutoReconnect().drawScreen(this.width, this.height);
    }
}
