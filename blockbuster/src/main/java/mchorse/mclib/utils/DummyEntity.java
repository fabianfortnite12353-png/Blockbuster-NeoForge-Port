package mchorse.mclib.utils;

import java.util.Arrays;
import java.util.EnumMap;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class DummyEntity extends LivingEntity
{
    private final EnumMap<EquipmentSlot, ItemStack> equipment = new EnumMap<EquipmentSlot, ItemStack>(EquipmentSlot.class);

    public ItemStack right;
    public ItemStack left;

    public DummyEntity(EntityType<? extends LivingEntity> type, Level worldIn)
    {
        super(type, worldIn);

        this.right = new ItemStack(Items.DIAMOND_SWORD);
        this.left = new ItemStack(Items.GOLDEN_SWORD);

        for (EquipmentSlot slot : EquipmentSlot.values())
        {
            this.equipment.put(slot, ItemStack.EMPTY);
        }
    }

    public void setItems(ItemStack left, ItemStack right)
    {
        this.left = left;
        this.right = right;
    }

    public void toggleItems(boolean toggle)
    {
        if (toggle)
        {
            this.equipment.put(EquipmentSlot.MAINHAND, this.right);
            this.equipment.put(EquipmentSlot.OFFHAND, this.left);
        }
        else
        {
            this.equipment.put(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            this.equipment.put(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        }
    }

    @Override
    public Iterable<ItemStack> getArmorSlots()
    {
        return Arrays.asList(
            this.equipment.get(EquipmentSlot.FEET),
            this.equipment.get(EquipmentSlot.LEGS),
            this.equipment.get(EquipmentSlot.CHEST),
            this.equipment.get(EquipmentSlot.HEAD)
        );
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot)
    {
        ItemStack stack = this.equipment.get(slot);

        return stack == null ? ItemStack.EMPTY : stack;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack)
    {
        this.equipment.put(slot, stack);
    }

    @Override
    public HumanoidArm getMainArm()
    {
        return HumanoidArm.RIGHT;
    }
}
