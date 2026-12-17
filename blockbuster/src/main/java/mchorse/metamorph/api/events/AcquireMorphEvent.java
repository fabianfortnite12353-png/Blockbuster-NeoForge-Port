package mchorse.metamorph.api.events;

import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.entity.player.Player;

public abstract class AcquireMorphEvent
{
    public Player player;
    public AbstractMorph morph;

    public AcquireMorphEvent(Player player, AbstractMorph morph)
    {
        this.player = player;
        this.morph = morph;
    }

    public boolean hasMorph()
    {
        return false;
    }

    public static class Pre extends AcquireMorphEvent
    {
        public Pre(Player player, AbstractMorph morph)
        {
            super(player, morph);
        }
    }

    /**
     * Fires after a player successfully acquires a morph.
     */
    public static class Post extends AcquireMorphEvent
    {
        public Post(Player player, AbstractMorph morph)
        {
            super(player, morph);
        }
    }
}
