package mchorse.metamorph.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.aperture.camera.CameraOutside;
import mchorse.metamorph.client.render.MorphRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerEntityRendererMixin
{
    @Inject(
        method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void metamorph$onRenderMorph(AbstractClientPlayer player, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, CallbackInfo ci)
    {
        MorphRenderer.beginVanillaFade(MorphRenderer.NO_FADE);

        if (CameraOutside.hidesPlayer(player))
        {
            ci.cancel();

            return;
        }

        if (MorphRenderer.renderPlayer(player, tickDelta, matrices, vertexConsumers, light))
        {
            ci.cancel();

            return;
        }

        MorphRenderer.beginVanillaFade(MorphRenderer.vanillaFade(player, tickDelta));
    }

    @Inject(
        method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At("RETURN")
    )
    private void metamorph$endVanillaFade(AbstractClientPlayer player, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, CallbackInfo ci)
    {
        MorphRenderer.endVanillaFade();
    }

    @Inject(
        method = "renderRightHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void metamorph$onRenderRightArm(PoseStack matrices, MultiBufferSource vertexConsumers, int light, AbstractClientPlayer player, CallbackInfo ci)
    {
        if (MorphRenderer.suppressVanillaHand(player, InteractionHand.MAIN_HAND, matrices, vertexConsumers, light, tickDelta()))
        {
            ci.cancel();
        }
    }

    @Inject(
        method = "renderLeftHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void metamorph$onRenderLeftArm(PoseStack matrices, MultiBufferSource vertexConsumers, int light, AbstractClientPlayer player, CallbackInfo ci)
    {
        if (MorphRenderer.suppressVanillaHand(player, InteractionHand.OFF_HAND, matrices, vertexConsumers, light, tickDelta()))
        {
            ci.cancel();
        }
    }

    private static float tickDelta()
    {
        Minecraft mc = Minecraft.getInstance();

        return mc == null ? 0F : mc.getTimer().getGameTimeDeltaPartialTick(false);
    }
}
