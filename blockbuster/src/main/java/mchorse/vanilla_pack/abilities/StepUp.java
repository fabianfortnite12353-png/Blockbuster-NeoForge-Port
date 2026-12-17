package mchorse.vanilla_pack.abilities;

import mchorse.metamorph.api.abilities.Ability;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class StepUp extends Ability
{
    /* 1.21: step height is the STEP_HEIGHT attribute (base value), not a field. */
    private static void setStepHeight(LivingEntity target, double height)
    {
        AttributeInstance attribute = target.getAttribute(Attributes.STEP_HEIGHT);

        if (attribute != null && attribute.getBaseValue() != height)
        {
            attribute.setBaseValue(height);
        }
    }

    @Override
    public void update(LivingEntity target)
    {
        setStepHeight(target, 1.0);
    }

    @Override
    public void onMorph(LivingEntity target)
    {
        setStepHeight(target, 1.0);
    }

    @Override
    public void onDemorph(LivingEntity target)
    {
        setStepHeight(target, 0.6);
    }
}
