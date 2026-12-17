package mchorse.blockbuster.utils;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.function.Consumer;

public class StackNBT
{
    public static CompoundTag get(ItemStack stack)
    {
        if (stack == null)
        {
            return null;
        }

        CustomData data = stack.get(DataComponents.CUSTOM_DATA);

        return data == null ? null : data.getUnsafe();
    }

    /**
     * Copy of the stack's custom data tag (null if absent).
     */
    public static CompoundTag copy(ItemStack stack)
    {
        CompoundTag tag = get(stack);

        return tag == null ? null : tag.copy();
    }

    public static boolean has(ItemStack stack)
    {
        CompoundTag tag = get(stack);

        return tag != null && !tag.isEmpty();
    }

    /**
     * Replace the custom data (null removes it, like the old setTag(null)).
     */
    public static void set(ItemStack stack, CompoundTag tag)
    {
        if (tag == null)
        {
            stack.remove(DataComponents.CUSTOM_DATA);
        }
        else
        {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
    }

    public static void edit(ItemStack stack, Consumer<CompoundTag> consumer)
    {
        CompoundTag tag = copy(stack);

        if (tag == null)
        {
            tag = new CompoundTag();
        }

        consumer.accept(tag);
        set(stack, tag);
    }

    public static CompoundTag getOrCreateCopy(ItemStack stack)
    {
        CompoundTag tag = copy(stack);

        return tag == null ? new CompoundTag() : tag;
    }

    /**
     * Old getTagElement(key).
     */
    public static CompoundTag getElement(ItemStack stack, String key)
    {
        CompoundTag tag = get(stack);

        if (tag != null && tag.contains(key, Tag.TAG_COMPOUND))
        {
            return tag.getCompound(key);
        }

        return null;
    }

    /**
     * Old addTagElement(key, value).
     */
    public static void addElement(ItemStack stack, String key, Tag value)
    {
        edit(stack, (tag) -> tag.put(key, value));
    }

    public static CompoundTag saveStack(ItemStack stack, HolderLookup.Provider provider)
    {
        if (stack.isEmpty())
        {
            return new CompoundTag();
        }

        Tag saved = stack.save(provider);
        CompoundTag out = saved instanceof CompoundTag compound ? compound : new CompoundTag();

        out.putByte("Count", (byte) stack.getCount());

        CompoundTag legacy = copy(stack);

        if (legacy == null)
        {
            legacy = new CompoundTag();
        }

        if (stack.isDamageableItem() && stack.getDamageValue() > 0)
        {
            legacy.putInt("Damage", stack.getDamageValue());
        }

        if (!legacy.isEmpty())
        {
            out.put("tag", legacy);
        }

        return out;
    }

    /**
     * ItemStack.save(provider) written into an existing compound (old stack.save(tag)).
     */
    public static void saveStackInto(ItemStack stack, HolderLookup.Provider provider, CompoundTag target)
    {
        CompoundTag saved = saveStack(stack, provider);

        for (String key : saved.getAllKeys())
        {
            target.put(key, saved.get(key));
        }
    }

    public static void writeStack(net.minecraft.network.FriendlyByteBuf buf, ItemStack stack)
    {
        buf.writeNbt(saveStack(stack == null ? ItemStack.EMPTY : stack, RegistryHelper.provider()));
    }

    public static ItemStack readStack(net.minecraft.network.FriendlyByteBuf buf)
    {
        return parseStack(RegistryHelper.provider(), buf.readNbt());
    }
    /**
     * ItemStack.of(tag) replacement (returns ItemStack.EMPTY when the tag cannot be parsed).
     */
    public static ItemStack parseStack(HolderLookup.Provider provider, CompoundTag tag)
    {
        if (tag == null || tag.isEmpty())
        {
            return ItemStack.EMPTY;
        }

        if (!tag.contains("count") && tag.contains("Count"))
        {
            tag = convertLegacy(tag);
        }

        return ItemStack.parse(provider, tag).orElse(ItemStack.EMPTY);
    }

    public static CompoundTag convertLegacy(CompoundTag legacy)
    {
        CompoundTag out = new CompoundTag();

        out.putString("id", legacy.getString("id"));
        out.putInt("count", legacy.getByte("Count"));

        if (legacy.contains("tag", Tag.TAG_COMPOUND))
        {
            CompoundTag old = legacy.getCompound("tag").copy();
            CompoundTag components = new CompoundTag();

            if (old.contains("Damage", Tag.TAG_ANY_NUMERIC))
            {
                components.putInt("minecraft:damage", old.getInt("Damage"));
                old.remove("Damage");
            }

            if (!old.isEmpty())
            {
                components.put("minecraft:custom_data", old);
            }

            if (!components.isEmpty())
            {
                out.put("components", components);
            }
        }

        return out;
    }
}
