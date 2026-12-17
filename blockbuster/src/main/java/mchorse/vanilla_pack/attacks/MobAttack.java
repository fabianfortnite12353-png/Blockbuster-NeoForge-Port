package mchorse.vanilla_pack.attacks;

import mchorse.metamorph.api.abilities.IAttackAbility;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.EntityMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class MobAttack implements IAttackAbility
{
    @Override
    public void attack(Entity target, LivingEntity source)
    {
        if (source instanceof Player)
        {
            Player player = (Player) source;
            IMorphing capability = Morphing.get(player);

            if (capability == null)
            {
                return;
            }

            AbstractMorph currentMorph = capability.getCurrentMorph();

            if (currentMorph == null)
            {
                return;
            }

            if (currentMorph instanceof EntityMorph)
            {
                EntityMorph currentEntityMorph = (EntityMorph) currentMorph;
                LivingEntity entity = currentEntityMorph.getEntity(source.level());

                if (entity != null)
                {
                    entity.doHurtTarget(target);
                }
            }
        }
    }
}
