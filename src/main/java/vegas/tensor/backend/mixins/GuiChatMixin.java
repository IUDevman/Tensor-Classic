package vegas.tensor.backend.mixins;

import net.minecraft.src.ChatAllowedCharacters;
import net.minecraft.src.GuiChat;
import net.minecraft.src.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.variable.GuiChatScreenEvent;
import vegas.tensor.feature.hacks.ChatHelper;
import vegas.tensor.misc.helpers.text.Translit;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 03-24-2026
 */

@Mixin(value = GuiChat.class, priority = MixinPriority.VALUE)
public final class GuiChatMixin extends GuiScreen implements Globals {

    @Shadow
    private String message;

    @Inject(method = "drawScreen", at = @At("HEAD"))
    public void tensor_onDrawScreen(int x, int y, float partialTicks, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.message != null && this.shouldCallEvent(GuiChatScreenEvent.class)) {
            EventCache.getCachedEvent(GuiChatScreenEvent.class).withVariables(this.message, 2, this.width - 2, this.height - 14, this.height - 2).call(true);
        }

        ChatHelper chatHelper = this.getHackManager().getHack(ChatHelper.class);

        if (chatHelper != null && chatHelper.isEnabled()) {
            chatHelper.onDrawScreen(x, y, this.height);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    public void tensor_onMouseClicked(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        ChatHelper chatHelper = this.getHackManager().getHack(ChatHelper.class);

        if (chatHelper != null && chatHelper.isEnabled()) {
            String result = chatHelper.onMouseClicked(mouseButton, this.message);

            if (result != null) {
                String newMessage = Translit.postTranslit(this.message += result);

                for (int i = 0; i < newMessage.length(); i++) {
                    String c = String.valueOf(newMessage.charAt(i));

                    if (!ChatAllowedCharacters.allowedCharacters.contains(c)) {
                        newMessage = newMessage.replace(c, "X");
                    }
                }

                if (newMessage.length() >= 100) {
                    newMessage = newMessage.substring(0, 99);
                }

                this.message = newMessage;
            }
        }
    }

    @Inject(method = "keyTyped", at = @At("HEAD"))
    public void tensor_onKeyTyped(char character, int keyCode, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        ChatHelper chatHelper = this.getHackManager().getHack(ChatHelper.class);

        if (chatHelper != null && chatHelper.isEnabled()) {
            String historyString = chatHelper.handleKeyTyped(keyCode, this.message);

            if (historyString != null) {
                this.message = historyString;
            }
        }
    }
}
