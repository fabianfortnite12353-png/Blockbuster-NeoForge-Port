package mchorse.blockbuster.mixin.client;

import mchorse.blockbuster.client.video.ScreenshotCapture;
import mchorse.blockbuster.client.video.ScreenshotConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mojang.blaze3d.pipeline.RenderTarget;
import java.io.File;
import java.util.function.Consumer;

@Mixin(Screenshot.class)
public class ScreenshotRecorderMixin
{
    @Inject(method = "grab(Ljava/io/File;Lcom/mojang/blaze3d/pipeline/RenderTarget;Ljava/util/function/Consumer;)V",
        at = @At("HEAD"), cancellable = true)
    private static void blockbuster$onSaveScreenshot(File directory, RenderTarget framebuffer,
        Consumer<Component> messageReceiver, CallbackInfo ci)
    {
        Minecraft mc = Minecraft.getInstance();
        boolean hasWorld = mc != null && mc.level != null;
        boolean screenOpen = mc == null || mc.screen != null;

        if (!ScreenshotConfig.interceptsVanillaScreenshot(hasWorld, screenOpen))
        {
            return;
        }

        ScreenshotCapture.requestWorldCapture(file -> messageReceiver.accept(
            Component.translatable("blockbuster.screenshot.transparent_success", blockbuster$link(file))));

        ci.cancel();
    }

    /** Vanilla's own clickable-file styling for the chat report. */
    private static Component blockbuster$link(File file)
    {
        return Component.literal(file.getName()).withStyle((style) -> style
            .applyFormat(ChatFormatting.UNDERLINE)
            .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, file.getAbsolutePath())));
    }
}
