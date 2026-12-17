package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.legacy.LegacyIdMap;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class EquipAction extends Action
{
    public byte armorSlot;
    public CompoundTag itemData;
    private byte hotbarSlot = -1;

    public EquipAction()
    {
        this.itemData = new CompoundTag();
    }

    public EquipAction(byte armorSlot, ItemStack item)
    {
        this();
        this.armorSlot = armorSlot;

        if (item != null)
        {
            mchorse.blockbuster.utils.StackNBT.saveStackInto(item, mchorse.blockbuster.utils.RegistryHelper.provider(), this.itemData);
        }
    }

    public EquipAction(byte armorSlot, byte hotbarSlot, ItemStack item)
    {
        this(armorSlot, item);

        this.hotbarSlot = hotbarSlot;
    }

    @Override
    public void apply(LivingEntity actor)
    {
        EquipmentSlot slot = this.getSlotByIndex(this.armorSlot);

        if (slot == null)
        {
            return;
        }

        if (this.itemData == null)
        {
            this.updateCurrentItemIndex(actor, slot);

            actor.setItemSlot(slot, ItemStack.EMPTY);
        }
        else
        {
            this.updateCurrentItemIndex(actor, slot);

            actor.setItemSlot(slot, LegacyIdMap.itemStack(this.itemData));
        }
    }

    private void updateCurrentItemIndex(LivingEntity entity, EquipmentSlot slot)
    {
        if (entity instanceof Player && this.hotbarSlot != -1 && slot == EquipmentSlot.MAINHAND)
        {
            ((Player) entity).getInventory().selected = this.hotbarSlot;
        }
    }

    private EquipmentSlot getSlotByIndex(int index)
    {
        for (EquipmentSlot slot : EquipmentSlot.values())
        {
            if (slot.getFilterFlag() == index) return slot;
        }

        return null;
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);
        this.armorSlot = buf.readByte();
        this.hotbarSlot = buf.readByte();
        this.itemData = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);

        buf.writeByte(this.armorSlot);
        buf.writeByte(this.hotbarSlot);
        buf.writeNbt(this.itemData);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        this.armorSlot = tag.getByte("Slot");
        this.hotbarSlot = tag.contains("HotbarSlot") ? tag.getByte("HotbarSlot") : this.hotbarSlot;

        if (tag.contains("Data"))
        {
            this.itemData = tag.getCompound("Data");
        }
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        tag.putByte("Slot", this.armorSlot);

        if (this.hotbarSlot != -1)
        {
            tag.putByte("HotbarSlot", this.hotbarSlot);
        }

        if (this.itemData != null)
        {
            tag.put("Data", this.itemData);
        }
    }

    @Override
    public boolean isSafe()
    {
        return true;
    }
}
