package mchorse.vanilla_pack.abilities;

import mchorse.metamorph.api.abilities.Ability;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class Fly extends Ability
{
    @Override
    public void onMorph(LivingEntity target)
    {
        if (target instanceof Player)
        {
            Player player = (Player) target;

            if (!player.getAbilities().mayfly)
            {
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
            }
        }
    }

    @Override
    public void update(LivingEntity target)
    {
        this.onMorph(target);
    }

    @Override
    public void onDemorph(LivingEntity target)
    {
        if (target instanceof Player)
        {
            Player player = (Player) target;

            if (!player.isCreative())
            {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
        }
    }
}
