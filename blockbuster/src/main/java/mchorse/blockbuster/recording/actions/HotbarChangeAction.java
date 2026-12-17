package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.legacy.LegacyIdMap;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class HotbarChangeAction extends Action
{
    private int slotToChange = -1;
    private CompoundTag newItemStack;

    public HotbarChangeAction()
    {
        this.newItemStack = new CompoundTag();
    }

    public HotbarChangeAction(int slotToChange, ItemStack newItemStack)
    {
        this();
        this.slotToChange = slotToChange;

        if (newItemStack != null)
        {
            this.newItemStack = mchorse.blockbuster.utils.StackNBT.saveStack(newItemStack, mchorse.blockbuster.utils.RegistryHelper.provider());
        }
    }

    public int getSlot()
    {
        return this.slotToChange;
    }

    public void setSlot(int slot)
    {
        this.slotToChange = slot;
    }

    public ItemStack getItemStack()
    {
        return LegacyIdMap.itemStack(this.newItemStack);
    }

    public void setItemStack(ItemStack itemStack)
    {
        if (itemStack != null)
        {
            this.newItemStack = mchorse.blockbuster.utils.StackNBT.saveStack(itemStack, mchorse.blockbuster.utils.RegistryHelper.provider());
        }
    }

    @Override
    public void apply(LivingEntity entity)
    {
        if (entity instanceof Player && this.slotToChange != -1)
        {
            Player player = (Player) entity;

            player.getInventory().setItem(this.slotToChange, LegacyIdMap.itemStack(this.newItemStack));
        }
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);
        this.slotToChange = buf.readInt();
        this.newItemStack = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);

        buf.writeInt(this.slotToChange);
        buf.writeNbt(this.newItemStack);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        this.slotToChange = tag.contains("Slot") ? tag.getInt("Slot") : this.slotToChange;

        if (tag.contains("ItemStack"))
        {
            this.newItemStack = tag.getCompound("ItemStack");
        }
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        if (this.slotToChange != -1)
        {
            tag.putInt("Slot", this.slotToChange);
        }

        if (this.newItemStack != null)
        {
            tag.put("ItemStack", this.newItemStack);
        }
    }

    @Override
    public boolean isSafe()
    {
        return true;
    }
}
