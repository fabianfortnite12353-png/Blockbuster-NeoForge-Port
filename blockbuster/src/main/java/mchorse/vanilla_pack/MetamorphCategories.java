package mchorse.vanilla_pack;

import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Slime;

public class MetamorphCategories
{
    /** Category id for miscellaneous / uncategorized entity morphs. */
    public static final String GENERIC = "generic";

    public static String getCategory(String name, Class<?> cls)
    {
        if (!name.startsWith("minecraft:"))
        {
            return name.substring(0, name.indexOf(":"));
        }

        if (isAssignable(cls, EnderDragon.class)
            || isAssignable(cls, WitherBoss.class)
            || isAssignable(cls, Giant.class))
        {
            return "boss";
        }

        if (isAssignable(cls, Animal.class)
            || name.equals("minecraft:bat")
            || name.equals("minecraft:squid"))
        {
            return "animal";
        }

        if (isAssignable(cls, Monster.class)
            || name.equals("minecraft:ghast")
            || name.equals("minecraft:magma_cube")
            || name.equals("minecraft:slime")
            || name.equals("minecraft:shulker"))
        {
            return "hostile";
        }

        return GENERIC;
    }

    private static boolean isAssignable(Class<?> cls, Class<?> parent)
    {
        return cls != null && parent.isAssignableFrom(cls);
    }
}
