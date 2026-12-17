package mchorse.metamorph.entity;

import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import net.minecraft.world.entity.player.Player;

public final class SoundHandlerWiring
{
    private SoundHandlerWiring()
    {}

    /** Idempotent. */
    public static void install()
    {
        SoundHandler.provider = SoundHandlerWiring::currentMorph;
    }

    public static AbstractMorph currentMorph(Player player)
    {
        IMorphing morphing = player == null ? null : Morphing.get(player);

        return morphing == null ? null : morphing.getCurrentMorph();
    }
}
