package mchorse.vanilla_pack.actions;

import org.jetbrains.annotations.Nullable;

import mchorse.metamorph.api.abilities.IAction;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Potions implements IAction
{
    public static Holder<Potion> pickPotion(RandomSource random)
    {
        Holder<Potion> effect = net.minecraft.world.item.alchemy.Potions.HARMING;

        if (random.nextFloat() < 0.2)
        {
            effect = net.minecraft.world.item.alchemy.Potions.SLOWNESS;
        }
        else if (random.nextFloat() < 0.1)
        {
            effect = net.minecraft.world.item.alchemy.Potions.WEAKNESS;
        }
        else if (random.nextFloat() < 0.05)
        {
            effect = net.minecraft.world.item.alchemy.Potions.POISON;
        }

        return effect;
    }

    @Override
    public void execute(LivingEntity target, @Nullable AbstractMorph morph)
    {
        Level world = target.level();

        if (world.isClientSide)
        {
            return;
        }

        if (target instanceof Player && ((Player) target).getAttackStrengthScale(0.0F) < 1)
        {
            return;
        }

        Vec3 look = target.getViewVector(1.0F);
        Holder<Potion> effect = pickPotion(target.getRandom());

        ItemStack stack = new ItemStack(Items.SPLASH_POTION);
        ThrownPotion potion = new ThrownPotion(world, target);

        stack.set(DataComponents.POTION_CONTENTS, new PotionContents(effect));

        potion.setItem(stack);

        potion.setXRot(potion.getXRot() + 20.0F);
        potion.shoot(look.x, look.y, look.z, 0.85F, 2.0F);

        world.addFreshEntity(potion);

        if (target instanceof Player)
        {
            ((Player) target).resetAttackStrengthTicker();
        }
    }
}
