package mchorse.vanilla_pack.morphs;

import java.util.Objects;

import mchorse.blockbuster.legacy.LegacyIdMap;
import mchorse.mclib.utils.NBTUtils;
import mchorse.mclib.utils.resources.RLUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ItemMorph extends ItemStackMorph
{
    public ItemStack stack = new ItemStack(Items.DIAMOND_HOE, 1);
    public String transform = "";
    public ResourceLocation texture;
    public boolean animation;
    public boolean itemFromEquipment;
    public EquipmentSlot equipmentSlot = EquipmentSlot.MAINHAND;

    protected CompoundTag loadedStack;

    public ItemMorph()
    {
        this.name = "item";
    }

    @Override
    public void setStack(ItemStack stack)
    {
        this.stack = stack;
        this.loadedStack = null;
    }

    @Override
    public ItemStack getStack()
    {
        return this.stack;
    }

    @Override
    public boolean equals(Object obj)
    {
        boolean result = super.equals(obj);

        if (obj instanceof ItemMorph)
        {
            ItemMorph item = (ItemMorph) obj;

            result = result && ItemStack.matches(this.stack, item.stack);
            result = result && Objects.equals(this.transform, item.transform);
            result = result && Objects.equals(this.texture, item.texture);
            result = result && this.animation == item.animation;
            result = result && this.itemFromEquipment == item.itemFromEquipment;
            result = result && this.equipmentSlot == item.equipmentSlot;
        }

        return result;
    }

    @Override
    public AbstractMorph create()
    {
        return new ItemMorph();
    }

    @Override
    public void copy(AbstractMorph from)
    {
        super.copy(from);

        if (from instanceof ItemMorph)
        {
            ItemMorph item = (ItemMorph) from;

            this.stack = item.stack.copy();
            this.transform = item.transform;
            this.texture = item.texture;
            this.animation = item.animation;
            this.itemFromEquipment = item.itemFromEquipment;
            this.equipmentSlot = item.equipmentSlot;
            this.loadedStack = item.loadedStack == null ? null : NBTUtils.legacyCopy(item.loadedStack);
        }
    }

    @Override
    public float getWidth(LivingEntity target)
    {
        return target.getBbWidth();
    }

    @Override
    public float getHeight(LivingEntity target)
    {
        return target.getBbHeight();
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        super.toNBT(tag);

        if (this.loadedStack != null)
        {
            tag.put("Stack", NBTUtils.legacyCopy(this.loadedStack));
        }
        else if (!this.stack.isEmpty())
        {
            tag.put("Stack", this.stack.save(net.minecraft.core.RegistryAccess.EMPTY, new CompoundTag()));
        }

        tag.putString("Transform", this.transform);

        if (this.texture != null)
        {
            tag.putString("Texture", this.texture.toString());
        }

        if (this.animation)
        {
            tag.putBoolean("Animation", this.animation);
        }

        if (this.itemFromEquipment)
        {
            tag.putBoolean("ItemFromEquipment", this.itemFromEquipment);
        }

        if (this.equipmentSlot != EquipmentSlot.MAINHAND)
        {
            tag.putString("EquipmentSlot", this.equipmentSlot.getName());
        }
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);

        if (tag.contains("Stack"))
        {
            CompoundTag stackTag = tag.getCompound("Stack");

            this.loadedStack = NBTUtils.legacyCopy(stackTag);
            this.stack = LegacyIdMap.itemStack(stackTag);
        }

        this.transform = tag.getString("Transform");

        if (tag.contains("Texture"))
        {
            this.texture = RLUtils.create(tag.getString("Texture"));
        }

        if (tag.contains("Animation"))
        {
            this.animation = tag.getBoolean("Animation");
        }

        if (tag.contains("ItemFromEquipment"))
        {
            this.itemFromEquipment = tag.getBoolean("ItemFromEquipment");
        }

        if (tag.contains("EquipmentSlot"))
        {
            try
            {
                this.equipmentSlot = EquipmentSlot.byName(tag.getString("EquipmentSlot"));
            }
            catch (Exception e)
            {
                this.equipmentSlot = EquipmentSlot.MAINHAND;
            }
        }
    }
}
