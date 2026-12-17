package mchorse.metamorph.api.creative;

import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.entity.player.Player;

public interface ICreativeMorphNetwork
{
    /** Mirrors {@code Metamorph.proxy.canUse(player)} (OP / creative gate). */
    boolean canUse(Player player);

    void morph(AbstractMorph morph);

    void selectMorph(int index);

    /** {@code PacketAcquireMorph(morph, false)}. */
    void acquireMorph(AbstractMorph morph);

    /** {@code PacketClearAcquired}. */
    void clearAcquired();

    /** {@code PacketSyncMorph(morph, index)}. */
    void syncMorph(AbstractMorph morph, int index);

    /** {@code PacketRemoveMorph(index)}. */
    void removeMorph(int index);

    void keybind(int index, int keybind);

    void favorite(int index);

    class Noop implements ICreativeMorphNetwork
    {
        public boolean canUse(Player player)
        {
            return false;
        }

        public void morph(AbstractMorph morph)
        {}

        public void selectMorph(int index)
        {}

        public void acquireMorph(AbstractMorph morph)
        {}

        public void clearAcquired()
        {}

        public void syncMorph(AbstractMorph morph, int index)
        {}

        public void removeMorph(int index)
        {}

        public void keybind(int index, int keybind)
        {}

        public void favorite(int index)
        {}
    }
}
