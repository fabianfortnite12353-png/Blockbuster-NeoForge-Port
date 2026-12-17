package mchorse.blockbuster.mixin.client;

import mchorse.blockbuster.client.gui.GuiImmersiveEditor;
import mchorse.blockbuster.client.render.GunMiscRender;
import mchorse.metamorph.client.MetamorphHudWiring;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class InGameHudMixin
{
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onRenderCrosshair(GuiGraphics context, DeltaTracker deltaTracker, CallbackInfo info)
    {
        if (GunMiscRender.shouldCancelCrosshair())
        {
            info.cancel();
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onRenderHud(GuiGraphics context, DeltaTracker deltaTracker, CallbackInfo ci)
    {
        GuiImmersiveEditor editor = GuiImmersiveEditor.current;

        if (editor != null && editor.morphs != null && editor.morphs.hudSuppressed())
        {
            ci.cancel();
        }
    }

    @Redirect(method = "renderAirLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAirSupply()I"))
    private int blockbuster$squidAir(Player player)
    {
        return MetamorphHudWiring.airBarValue(player.getAirSupply());
    }

    @Redirect(method = "renderAirLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean blockbuster$squidAirSubmerged(Player player, TagKey<Fluid> tag)
    {
        return MetamorphHudWiring.airBarSubmerged(player.isEyeInFluid(tag));
    }
}
