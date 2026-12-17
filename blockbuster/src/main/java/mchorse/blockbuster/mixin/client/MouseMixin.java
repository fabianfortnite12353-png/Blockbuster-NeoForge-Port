package mchorse.blockbuster.mixin.client;

import mchorse.aperture.Aperture;
import mchorse.aperture.ClientProxy;
import mchorse.blockbuster.client.render.GunMiscRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseMixin
{
    @Shadow
    private double accumulatedDX;

    @Shadow
    private double accumulatedDY;

    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onUpdateMouse(double deltaTime, CallbackInfo info)
    {
        Minecraft mc = Minecraft.getInstance();

        if (Aperture.smooth.get() && mc.screen == null && mc.player != null)
        {
            ClientProxy.renderer.accumulateMouse(this.accumulatedDX, this.accumulatedDY);

            this.accumulatedDX = 0;
            this.accumulatedDY = 0;

            info.cancel();
        }
    }

    @Redirect(
        method = "turnPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;",
            ordinal = 0))
    private Object blockbuster$gunZoomSensitivity(OptionInstance<?> option)
    {
        Object value = option.get();

        if (value instanceof Double)
        {
            Double zoomed = GunMiscRender.sensitivityOverride((Double) value);

            if (zoomed != null)
            {
                return zoomed;
            }
        }

        return value;
    }
}
