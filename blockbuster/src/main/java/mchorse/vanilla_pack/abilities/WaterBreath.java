package mchorse.vanilla_pack.abilities;

import mchorse.metamorph.api.abilities.Ability;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class WaterBreath extends Ability
{
    public static final int MAX_SQUID_AIR = 300;

    public static final int DROWN_AIR = -20;

    public static int nextSquidAirOnLand(int squidAir)
    {
        int air = squidAir - 1;

        return air <= DROWN_AIR ? 0 : air;
    }

    public static boolean drownsOnLand(int squidAir)
    {
        return squidAir - 1 <= DROWN_AIR;
    }

    @Override
    public void update(LivingEntity target)
    {
        updateAir(target);
    }

    private void updateAir(LivingEntity target)
    {
        if (target instanceof Player)
        {
            IMorphing morphing = Morphing.get((Player) target);

            if (morphing != null)
            {
                if (target.isInWater())
                {
                    morphing.setSquidAir(MAX_SQUID_AIR);
                    target.setAirSupply(MAX_SQUID_AIR);
                }
                else
                {
                    int squidAir = morphing.getSquidAir();

                    if (drownsOnLand(squidAir))
                    {
                        target.hurt(target.damageSources().drown(), 2.0F);
                    }

                    morphing.setSquidAir(nextSquidAirOnLand(squidAir));
                }
            }
        }
    }

    /**
     * On morph, show squid air
     */
    @Override
    public void onMorph(LivingEntity target)
    {
        if (!(target instanceof Player))
        {
            return;
        }

        IMorphing morphing = Morphing.get((Player) target);

        if (morphing != null)
        {
            morphing.setSquidAir(target.getAirSupply());
            morphing.setHasSquidAir(true);
        }
    }

    /**
     * On demorph, show regular player air again
     */
    @Override
    public void onDemorph(LivingEntity target)
    {
        if (!(target instanceof Player))
        {
            return;
        }

        IMorphing morphing = Morphing.get((Player) target);

        if (morphing != null)
        {
            target.setAirSupply(morphing.getSquidAir());
            morphing.setHasSquidAir(false);
        }
    }
}
