package mchorse.metamorph.api;

import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.events.AcquireMorphEvent;
import mchorse.metamorph.api.events.MorphEvent;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.network.Dispatcher;
import mchorse.metamorph.network.common.creative.PacketAcquireMorph;
import mchorse.metamorph.network.common.creative.PacketMorph;
import mchorse.metamorph.network.common.survival.PacketMorphPlayer;
import mchorse.metamorph.network.common.survival.PacketMorphState;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class MorphAPI
{
    /**
     * Demorph given player
     */
    public static boolean demorph(Player player)
    {
        return morph(player, null, false);
    }

    public static boolean morph(Player player, AbstractMorph morph, boolean force)
    {
        IMorphing morphing = Morphing.get(player);

        if (morphing == null)
        {
            return false;
        }

        if (!force && !player.noPhysics && !Metamorph.morphInTightSpaces.get() && !EntityUtils.canPlayerMorphFit(player, morphing.getCurrentMorph(), morph))
        {
            if (!player.level().isClientSide)
            {
                player.displayClientMessage(Component.translatable("metamorph.gui.status.tight_space"), true);
            }

            return false;
        }

        MorphEvent.Pre event = new MorphEvent.Pre(player, morph, force);

        if (MetamorphEvents.MORPH_PRE.invoker().onMorph(event))
        {
            return false;
        }

        boolean morphed = morphing.setCurrentMorph(event.morph, player, event.force);

        if (!player.level().isClientSide && morphed)
        {
            Dispatcher.sendTo(new PacketMorph(morph), (ServerPlayer) player);
            Dispatcher.sendToTracked(player, new PacketMorphPlayer(player.getId(), morph));
            Dispatcher.sendTo(new PacketMorphState(player, morphing), (ServerPlayer) player);
        }

        if (morphed)
        {
            MetamorphEvents.MORPH_POST.invoker().accept(new MorphEvent.Post(player, event.morph, force));
        }

        return morphed;
    }

    public static boolean acquire(Player player, AbstractMorph morph)
    {
        return acquire(player, morph, true);
    }

    public static boolean acquire(Player player, AbstractMorph morph, boolean notify)
    {
        if (morph == null)
        {
            return false;
        }

        AcquireMorphEvent.Pre event = new AcquireMorphEvent.Pre(player, morph);

        if (MetamorphEvents.ACQUIRE_MORPH_PRE.invoker().onAcquire(event))
        {
            return false;
        }

        boolean acquired = Morphing.get(player).acquireMorph(event.morph);

        if (notify && !player.level().isClientSide && acquired)
        {
            Dispatcher.sendTo(new PacketAcquireMorph(event.morph), (ServerPlayer) player);
        }

        if (acquired)
        {
            MetamorphEvents.ACQUIRE_MORPH_POST.invoker().accept(new AcquireMorphEvent.Post(player, event.morph));
        }

        return acquired;
    }
}
