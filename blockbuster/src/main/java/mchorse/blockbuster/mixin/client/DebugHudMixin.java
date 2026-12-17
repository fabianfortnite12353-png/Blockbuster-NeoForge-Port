package mchorse.blockbuster.mixin.client;

import mchorse.aperture.client.RenderingHandler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(DebugScreenOverlay.class)
public class DebugHudMixin
{
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;)V", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onRenderDebugHud(GuiGraphics context, CallbackInfo ci)
    {
        if (RenderingHandler.shouldHideDebugHud())
        {
            ci.cancel();
        }
    }

    @Inject(method = "getGameInformation", at = @At("RETURN"))
    private void blockbuster$onGetLeftText(CallbackInfoReturnable<List<String>> cir)
    {
        String line = RenderingHandler.debugTickLine();

        if (line == null)
        {
            return;
        }

        List<String> list = cir.getReturnValue();

        if (list == null)
        {
            return;
        }

        /* Totality: some other mod may have swapped in an immutable list. */
        try
        {
            list.add(line);
        }
        catch (UnsupportedOperationException e)
        {
        }
    }
}
