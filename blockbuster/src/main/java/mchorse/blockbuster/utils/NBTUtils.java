package mchorse.blockbuster.utils;

import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.item.IGunItem;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class NBTUtils
{
    /* GunProps ("Gun" stack-tag contract) */

    public static boolean saveGunProps(ItemStack stack, CompoundTag tag)
    {
        if (!(stack.getItem() instanceof IGunItem))
        {
            return false;
        }

        StackNBT.edit(stack, (stackTag) -> stackTag.put("Gun", tag));

        return true;
    }

    public static GunProps getGunProps(ItemStack stack)
    {
        if (!(stack.getItem() instanceof IGunItem))
        {
            return null;
        }

        CompoundTag tag = StackNBT.get(stack);

        if (tag != null && tag.contains("Gun"))
        {
            return new GunProps(tag.getCompound("Gun"));
        }

        return new GunProps();
    }

    /* BlockPos */

    /**
     * Save given {@link BlockPos} into {@link CompoundTag} tag
     */
    public static void saveBlockPos(String key, CompoundTag tag, BlockPos pos)
    {
        tag.putInt(key + "X", pos.getX());
        tag.putInt(key + "Y", pos.getY());
        tag.putInt(key + "Z", pos.getZ());
    }

    /**
     * Get {@link BlockPos} position from {@link CompoundTag} tag
     */
    public static BlockPos getBlockPos(String key, CompoundTag tag)
    {
        String x = key + "X";
        String y = key + "Y";
        String z = key + "Z";

        if (tag == null || !tag.contains(x) || !tag.contains(y) || !tag.contains(z))
        {
            return null;
        }

        return new BlockPos(tag.getInt(x), tag.getInt(y), tag.getInt(z));
    }
}
