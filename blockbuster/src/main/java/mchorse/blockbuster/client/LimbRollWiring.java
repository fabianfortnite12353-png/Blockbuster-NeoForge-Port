package mchorse.blockbuster.client;

import mchorse.blockbuster.recording.data.Record;
import mchorse.blockbuster.utils.EntityUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;

public final class LimbRollWiring
{
    private LimbRollWiring()
    {}

    public static void install()
    {
        EntityUtils.clientPlayer = LimbRollWiring::clientPlayer;
        Record.clientSneakInput = LimbRollWiring::applySneakInput;
    }

    public static LivingEntity clientPlayer()
    {
        Minecraft mc = Minecraft.getInstance();

        return mc == null ? null : mc.player;
    }

    public static void applySneakInput(LivingEntity actor, boolean sneaking)
    {
        if (actor instanceof LocalPlayer player && player.input != null)
        {
            player.input.shiftKeyDown = sneaking;
        }
    }
}
