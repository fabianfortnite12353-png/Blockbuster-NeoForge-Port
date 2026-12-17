package mchorse.metamorph.api.events;

import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.entity.player.Player;

public abstract class MorphEvent
{
    public Player player;
    public AbstractMorph morph;
    public boolean force;

    public MorphEvent(Player player, AbstractMorph morph, boolean force)
    {
        this.player = player;
        this.morph = morph;
        this.force = force;
    }

    /**
     * Whether the given player is about to demorph.
     */
    public boolean isDemorphing()
    {
        return this.morph == null;
    }

    public static class Pre extends MorphEvent
    {
        public Pre(Player player, AbstractMorph morph, boolean force)
        {
            super(player, morph, force);
        }
    }

    /**
     * Fires after a player successfully morphed.
     */
    public static class Post extends MorphEvent
    {
        public Post(Player player, AbstractMorph morph, boolean force)
        {
            super(player, morph, force);
        }
    }
}
