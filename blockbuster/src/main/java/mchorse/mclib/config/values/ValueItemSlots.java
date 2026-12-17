package mchorse.mclib.config.values;

import com.google.gson.JsonElement;
import io.netty.buffer.ByteBuf;
import mchorse.mclib.utils.Interpolation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import mchorse.mclib.utils.ItemStackIO;
import net.minecraft.world.item.ItemStack;
import java.util.Arrays;

public class ValueItemSlots extends GenericValue<ItemStack[]>
{
    private int size;

    private static ItemStack readItemStack(ByteBuf buffer)
    {
        return ItemStackIO.read(buffer);
    }

    private static void writeItemStack(ByteBuf buffer, ItemStack stack)
    {
        ItemStackIO.write(buffer, stack);
    }

    public ValueItemSlots(String id, int size)
    {
        super(id);

        this.size = size;
        this.defaultValue = this.getNullValue();

        this.reset();
    }

    public ValueItemSlots(String id, ItemStack[] defaultValue)
    {
        super(id);

        this.size = defaultValue.length;
        this.defaultValue = new ItemStack[defaultValue.length];

        for (int i = 0; i < this.defaultValue.length; i++)
        {
            this.defaultValue[i] = (defaultValue[i] == null) ? this.getNullElementValue() : defaultValue[i].copy();
        }

        this.reset();
    }

    @Override
    public void set(ItemStack[] value)
    {
        if (value == null) return;

        for (int i = 0; i < value.length && i < this.value.length; i++)
        {
            this.value[i] = (value[i] == null) ? this.getNullElementValue() : value[i].copy();
        }

        this.saveLater();
    }

    public void set(ItemStack itemStack, int index)
    {
        if (index < this.value.length)
        {
            this.value[index] = (itemStack == null) ? this.getNullElementValue() : itemStack.copy();

            this.saveLater();
        }
    }

    @Override
    public void reset()
    {
        this.value = new ItemStack[this.defaultValue.length];

        for (int i = 0; i < this.value.length; i++)
        {
            this.set(this.defaultValue[i], i);
        }
    }

    /**
     * @return a deep copy of the array
     */
    @Override
    public ItemStack[] get()
    {
        ItemStack[] copy = new ItemStack[this.value.length];

        for (int i = 0; i < this.value.length; i++)
        {
            copy[i] = this.value[i].copy();
        }

        return copy;
    }

    public ItemStack get(int index) throws IndexOutOfBoundsException
    {
        return this.value[index].copy();
    }

    public int size()
    {
        return this.size;
    }

    /**
     * @return {@link ItemStack#EMPTY}, the default value that the type of the array should produce instead of null.
     */
    protected ItemStack getNullElementValue()
    {
        return ItemStack.EMPTY;
    }

    /**
     * @return an ItemStack array with the {@link #size} of this object filled with {@link ItemStack#EMPTY}
     */
    @Override
    protected ItemStack[] getNullValue()
    {
        ItemStack[] nullValue = new ItemStack[this.size];

        Arrays.fill(nullValue, this.getNullElementValue());

        return nullValue;
    }

    @Override
    public boolean equals(Object obj)
    {
        if (!(obj instanceof ValueItemSlots))
        {
            return false;
        }

        ValueItemSlots valueObj = (ValueItemSlots) obj;

        if (this.value.length != valueObj.value.length)
        {
            return false;
        }

        for (int i = 0; i < this.value.length; i++)
        {
            if (!ItemStack.matches(this.value[i], this.defaultValue[i]))
            {
                return false;
            }
        }

        return true;
    }

    /**
     * @return true if any ItemStack in {@link #value} differs from {@link #defaultValue}.
     */
    @Override
    public boolean hasChanged()
    {
        for (int i = 0; i < this.value.length; i++)
        {
            if (!ItemStack.matches(this.value[i], this.defaultValue[i]))
            {
                return true;
            }
        }

        return false;
    }

    @Override
    public ValueItemSlots copy()
    {
        ValueItemSlots copy = new ValueItemSlots(this.id, this.defaultValue);

        copy.set(this.value);

        return copy;
    }

    @Override
    public void copy(Value origin)
    {
        superCopy(origin);

        if (origin instanceof ValueItemSlots)
        {
            ValueItemSlots valueItemSlots = (ValueItemSlots) origin;

            for (int i = 0; i < valueItemSlots.value.length && i < this.value.length; i++)
            {
                this.value[i] = valueItemSlots.value[i].copy();
            }
        }
    }

    @Override
    public void fromBytes(ByteBuf buffer)
    {
        this.size = buffer.readInt();

        this.value = new ItemStack[this.size];
        this.defaultValue = new ItemStack[this.size];

        for (int i = 0; i < this.value.length; i++)
        {
            this.value[i] = buffer.readBoolean() ? readItemStack(buffer) : this.getNullElementValue();
        }

        for (int i = 0; i < this.defaultValue.length; i++)
        {
            this.defaultValue[i] = buffer.readBoolean() ? readItemStack(buffer) : this.getNullElementValue();
        }
    }

    @Override
    public void toBytes(ByteBuf buffer)
    {
        buffer.writeInt(this.size);

        for (int i = 0; i < this.value.length; i++)
        {
            buffer.writeBoolean(this.value[i] != null);

            if (this.value[i] != null)
            {
                writeItemStack(buffer, this.value[i]);
            }
        }

        for (int i = 0; i < this.defaultValue.length; i++)
        {
            buffer.writeBoolean(this.defaultValue[i] != null);

            if (this.defaultValue[i] != null)
            {
                writeItemStack(buffer, this.defaultValue[i]);
            }
        }
    }

    @Override
    public void valueFromBytes(ByteBuf buffer)
    {
        this.size = buffer.readInt();

        this.value = new ItemStack[this.size];

        for (int i = 0; i < this.value.length; i++)
        {
            this.value[i] = buffer.readBoolean() ? readItemStack(buffer) : this.getNullElementValue();
        }
    }

    @Override
    public void valueToBytes(ByteBuf buffer)
    {
        buffer.writeInt(this.size);

        for (int i = 0; i < this.value.length; i++)
        {
            buffer.writeBoolean(this.value[i] != null);

            if (this.value[i] != null)
            {
                writeItemStack(buffer, this.value[i]);
            }
        }
    }

    /*TODO*/
    @Override
    public void valueFromJSON(JsonElement element)
    {
    }

    /*TODO*/
    @Override
    public JsonElement valueToJSON()
    {
        return null;
    }

    @Override
    public void valueFromNBT(Tag tag)
    {
        if (tag instanceof ListTag)
        {
            ListTag items = (ListTag) tag;

            for (int i = 0; i < items.size() && i < this.value.length; i++)
            {
                this.value[i] = ItemStackIO.fromTag(items.getCompound(i));
            }
        }
    }

    @Override
    public Tag valueToNBT()
    {
        ListTag list = new ListTag();

        for (int i = 0; i < this.value.length; i++)
        {
            ItemStack stack = this.value[i];

            list.add(ItemStackIO.toTag(stack));
        }

        return list;
    }

    @Override
    public String toString()
    {
        String str = "";

        for (int i = 0; i < this.value.length; i++)
        {
            str += this.value[i].toString() + ((i + 1 == this.value.length) ? "" : ", ");
        }

        return str;
    }

    public ItemStack[] interpolate(Interpolation interpolation, GenericBaseValue<?> to, float factor)
    {
        if (!(to.value instanceof ItemStack[])) return this.copy().value;

        return factor == 1F ? (ItemStack[]) to.copy().value : this.copy().value;
    }
}
