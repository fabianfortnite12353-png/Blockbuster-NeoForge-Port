package mchorse.metamorph.api.creative;

import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.network.Dispatcher;
import mchorse.metamorph.network.common.creative.PacketAcquireMorph;
import mchorse.metamorph.network.common.creative.PacketClearAcquired;
import mchorse.metamorph.network.common.creative.PacketMorph;
import mchorse.metamorph.network.common.creative.PacketSyncMorph;
import mchorse.metamorph.network.common.survival.PacketFavorite;
import mchorse.metamorph.network.common.survival.PacketKeybind;
import mchorse.metamorph.network.common.survival.PacketRemoveMorph;
import mchorse.metamorph.network.common.survival.PacketSelectMorph;
import net.minecraft.world.entity.player.Player;

public class CreativeMorphNetworkImpl implements ICreativeMorphNetwork
{
    @Override
    public boolean canUse(Player player)
    {
        return (player != null && player.isCreative()) || Metamorph.allowMorphingIntoCategoryMorphs.get();
    }

    @Override
    public void morph(AbstractMorph morph)
    {
        Dispatcher.sendToServer(new PacketMorph(morph));
    }

    @Override
    public void selectMorph(int index)
    {
        Dispatcher.sendToServer(new PacketSelectMorph(index));
    }

    @Override
    public void acquireMorph(AbstractMorph morph)
    {
        Dispatcher.sendToServer(new PacketAcquireMorph(morph, false));
    }

    @Override
    public void clearAcquired()
    {
        Dispatcher.sendToServer(new PacketClearAcquired());
    }

    @Override
    public void syncMorph(AbstractMorph morph, int index)
    {
        Dispatcher.sendToServer(new PacketSyncMorph(morph, index));
    }

    @Override
    public void removeMorph(int index)
    {
        Dispatcher.sendToServer(new PacketRemoveMorph(index));
    }

    @Override
    public void keybind(int index, int keybind)
    {
        Dispatcher.sendToServer(new PacketKeybind(index, keybind));
    }

    @Override
    public void favorite(int index)
    {
        Dispatcher.sendToServer(new PacketFavorite(index));
    }
}
