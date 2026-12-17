package mchorse.metamorph.client;

import mchorse.metamorph.api.creative.CreativeMorphNetwork;
import mchorse.metamorph.api.creative.CreativeMorphNetworkImpl;
import mchorse.metamorph.api.creative.sections.UserSection;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import java.util.Collections;
import java.util.List;

public final class MetamorphCreativeWiring
{
    private MetamorphCreativeWiring()
    {}

    public static void install()
    {
        CreativeMorphNetwork.INSTANCE = new CreativeMorphNetworkImpl();
        UserSection.acquiredMorphsSupplier = MetamorphCreativeWiring::acquiredMorphs;
    }

    public static List<AbstractMorph> acquiredMorphs()
    {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc == null ? null : mc.player;

        return acquiredMorphsOf(player == null ? null : Morphing.get(player));
    }

    public static List<AbstractMorph> acquiredMorphsOf(IMorphing morphing)
    {
        return morphing == null ? Collections.emptyList() : morphing.getAcquiredMorphs();
    }
}
