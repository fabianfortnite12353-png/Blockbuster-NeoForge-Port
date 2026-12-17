package mchorse.blockbuster.mixin.client;

import com.mojang.blaze3d.platform.Window;
import mchorse.blockbuster.client.video.CustomResolutionCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Window.class)
public class WindowMixin
{
    @Shadow
    private double guiScale;

    @Inject(method = "getScreenWidth", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onGetWidth(CallbackInfoReturnable<Integer> info)
    {
        if (CustomResolutionCapture.isActive())
        {
            info.setReturnValue(CustomResolutionCapture.width());
        }
    }

    @Inject(method = "getScreenHeight", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onGetHeight(CallbackInfoReturnable<Integer> info)
    {
        if (CustomResolutionCapture.isActive())
        {
            info.setReturnValue(CustomResolutionCapture.height());
        }
    }

    @Inject(method = "getWidth", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onGetFramebufferWidth(CallbackInfoReturnable<Integer> info)
    {
        if (CustomResolutionCapture.isActive())
        {
            info.setReturnValue(CustomResolutionCapture.width());
        }
    }

    @Inject(method = "getHeight", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onGetFramebufferHeight(CallbackInfoReturnable<Integer> info)
    {
        if (CustomResolutionCapture.isActive())
        {
            info.setReturnValue(CustomResolutionCapture.height());
        }
    }

    @Inject(method = "getGuiScaledWidth", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onGetScaledWidth(CallbackInfoReturnable<Integer> info)
    {
        if (CustomResolutionCapture.isActive())
        {
            info.setReturnValue(CustomResolutionCapture.scaled(CustomResolutionCapture.width(), this.guiScale));
        }
    }

    @Inject(method = "getGuiScaledHeight", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onGetScaledHeight(CallbackInfoReturnable<Integer> info)
    {
        if (CustomResolutionCapture.isActive())
        {
            info.setReturnValue(CustomResolutionCapture.scaled(CustomResolutionCapture.height(), this.guiScale));
        }
    }
}
