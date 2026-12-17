package mchorse.metamorph.api.abilities;

import org.jetbrains.annotations.Nullable;

import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.entity.LivingEntity;

public interface IAction
{
    public void execute(LivingEntity target, @Nullable AbstractMorph morph);
}
