package mchorse.metamorph.api.events;

import mchorse.metamorph.api.abilities.IAction;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.entity.player.Player;

public class MorphActionEvent
{
    public Player player;
    public IAction action;
    public AbstractMorph morph;

    public MorphActionEvent(Player player, IAction action, AbstractMorph morph)
    {
        this.player = player;
        this.action = action;
        this.morph = morph;
    }

    public boolean isValid()
    {
        return this.action != null;
    }
}
