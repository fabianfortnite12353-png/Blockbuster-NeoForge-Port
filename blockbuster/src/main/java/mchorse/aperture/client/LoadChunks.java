package mchorse.aperture.client;

import mchorse.aperture.Aperture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.network.chat.Component;

public final class LoadChunks
{
    private LoadChunks()
    {}

    public static void run(CommandSourceStack source)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.levelRenderer == null || mc.level == null)
        {
            return;
        }

        try
        {
            mc.levelRenderer.allChanged();
            source.sendSuccess(() -> Component.translatable("aperture.info.commands.load_chunks"), false);
        }
        catch (Exception e)
        {
            Aperture.LOGGER.error("/load_chunks failed to schedule a terrain rebuild", e);
            source.sendFailure(Component.translatable("aperture.error.commands.load_chunks"));
        }
    }
}
