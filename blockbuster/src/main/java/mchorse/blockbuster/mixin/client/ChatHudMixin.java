package mchorse.blockbuster.mixin.client;

import mchorse.aperture.client.RenderingHandler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public class ChatHudMixin
{
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onRenderChat(GuiGraphics context, int currentTick, int mouseX, int mouseY, boolean focused, CallbackInfo ci)
    {
        if (RenderingHandler.shouldHideChat())
        {
            ci.cancel();
        }
    }
}
