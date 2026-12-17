package mchorse.blockbuster.mixin.client;

import mchorse.blockbuster.BlockbusterClient;
import mchorse.blockbuster.aperture.CameraHandlerClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftClientMixin
{
    @Inject(method = "setScreen", at = @At("HEAD"))
    private void blockbuster$onSetScreen(Screen screen, CallbackInfo ci)
    {
        if (BlockbusterClient.mclibKeys != null)
        {
            BlockbusterClient.mclibKeys.onScreenChange(screen);
        }

        CameraHandlerClient.onScreenChange(screen);
    }
}
