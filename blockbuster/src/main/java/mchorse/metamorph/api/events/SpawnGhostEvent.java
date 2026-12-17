package mchorse.metamorph.api.events;

import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.entity.player.Player;

public abstract class SpawnGhostEvent
{
    public Player player;
    public AbstractMorph morph;

    public SpawnGhostEvent(Player player, AbstractMorph morph)
    {
        this.player = player;
        this.morph = morph;
    }

    public static class Pre extends SpawnGhostEvent
    {
        public Pre(Player player, AbstractMorph morph)
        {
            super(player, morph);
        }
    }

    /**
     * Fires after a ghost successfully spawns.
     */
    public static class Post extends SpawnGhostEvent
    {
        public Post(Player player, AbstractMorph morph)
        {
            super(player, morph);
        }
    }
}
