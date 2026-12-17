package mchorse.blockbuster.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mchorse.aperture.client.ApertureClient;
import mchorse.blockbuster.client.gui.GuiImmersiveEditor;
import mchorse.blockbuster.client.render.GunMiscRender;
import mchorse.blockbuster.client.video.CustomResolutionCapture;
import mchorse.blockbuster.client.video.VideoCaptureWiring;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin
{
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void blockbuster$onGetFov(CallbackInfoReturnable<Double> info)
    {
        Float fov = ApertureClient.getFovOverride();

        if (fov != null)
        {
            info.setReturnValue(fov.doubleValue());

            return;
        }

        Double zoomed = GunMiscRender.fovOverride(info.getReturnValue());

        if (zoomed != null)
        {
            info.setReturnValue(zoomed);
        }

        GuiImmersiveEditor editor = GuiImmersiveEditor.current;

        if (editor != null && editor.morphs != null && editor.morphs.shouldForceFov())
        {
            info.setReturnValue((double) editor.morphs.getForcedFov());
        }
    }

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void blockbuster$onRenderWorldStart(CallbackInfo info)
    {
        CustomResolutionCapture.beginWorldRender();

        GuiImmersiveEditor editor = GuiImmersiveEditor.current;

        if (editor != null && editor.morphs != null)
        {
            editor.morphs.onRenderTickStart();
        }
    }

    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void blockbuster$onRenderWorldEnd(CallbackInfo info)
    {
        VideoCaptureWiring.onWorldRenderEnd();

        CustomResolutionCapture.endWorldRender();
    }

    @Inject(method = "render(Lnet/minecraft/client/DeltaTracker;Z)V", at = @At("TAIL"))
    private void blockbuster$onRenderEnd(CallbackInfo info)
    {
        GuiImmersiveEditor editor = GuiImmersiveEditor.current;

        if (editor != null && editor.morphs != null)
        {
            editor.morphs.onRenderTickEnd();
        }
    }

    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onTiltViewWhenHurt(PoseStack matrices, float tickDelta, CallbackInfo info)
    {
        float roll = ApertureClient.getRoll(tickDelta);
        boolean active = ApertureClient.isCameraActive();

        GuiImmersiveEditor editor = GuiImmersiveEditor.current;

        if (editor != null && editor.morphs != null && editor.morphs.shouldZeroRoll())
        {
            roll = 0;
        }

        if (roll != 0)
        {
            matrices.mulPose(Axis.ZP.rotationDegrees(roll));

            info.cancel();
        }
        else if (active)
        {
            /* Suppress hurt tilt during playback/preview */
            info.cancel();
        }
    }

    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onBobView(PoseStack matrices, float tickDelta, CallbackInfo info)
    {
        if (ApertureClient.isCameraActive())
        {
            info.cancel();
        }
    }

    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onRenderHand(CallbackInfo info)
    {
        if (ApertureClient.isCameraActive())
        {
            info.cancel();
        }
    }
}
