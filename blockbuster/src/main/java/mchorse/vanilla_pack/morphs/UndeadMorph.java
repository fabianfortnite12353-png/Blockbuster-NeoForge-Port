package mchorse.vanilla_pack.morphs;

import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.EntityMorph;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Unbreakable;

public class UndeadMorph extends EntityMorph
{
    protected static final ItemStack HELMET;

    static
    {
        HELMET = new ItemStack(Items.LEATHER_HELMET);
        HELMET.set(DataComponents.UNBREAKABLE, new Unbreakable(true));
    }

    @Override
    protected void updateEntity(LivingEntity target)
    {
        boolean preventNoise = !target.isOnFire();

        if (preventNoise)
        {
            this.entity.setItemSlot(EquipmentSlot.HEAD, HELMET);
        }

        super.updateEntity(target);

        if (preventNoise)
        {
            this.entity.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        }
    }

    @Override
    public AbstractMorph create()
    {
        return new UndeadMorph();
    }
}
