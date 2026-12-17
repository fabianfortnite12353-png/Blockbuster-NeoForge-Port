package mchorse.mclib.config.values;

import com.google.gson.JsonElement;
import io.netty.buffer.ByteBuf;
import mchorse.mclib.utils.ICopy;
import mchorse.mclib.utils.Interpolation;
import net.minecraft.nbt.Tag;

public abstract class GenericBaseValue<T> extends Value
{
    protected T value;
    protected T serverValue;

    public GenericBaseValue(String id)
    {
        super(id);
    }

    public GenericBaseValue(String id, T value)
    {
        super(id);

        this.value = value;
    }

    @SuppressWarnings("unchecked")
    public T get()
    {
        if (this.serverValue == null)
        {
            if (this.value instanceof ICopy)
            {
                return ((ICopy<T>) this.value).copy();
            }
            else
            {
                return this.value;
            }
        }
        else
        {
            if (this.serverValue instanceof ICopy)
            {
                return ((ICopy<T>) this.serverValue).copy();
            }
            else
            {
                return this.serverValue;
            }
        }
    }

    @SuppressWarnings("unchecked")
    public void set(T value)
    {
        if (value == null)
        {
            this.value = this.getNullValue();
        }
        else
        {
            if (value instanceof ICopy)
            {
                this.value = ((ICopy<T>) value).copy();
            }
            else
            {
                this.value = value;
            }
        }

        this.saveLater();
    }

    protected T getNullValue()
    {
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void setValue(Object value)
    {
        if (value == null)
        {
            return;
        }

        try
        {
            this.set((T) value);
        }
        catch (ClassCastException e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public Object getValue()
    {
        return this.get();
    }

    /**
     * @return a deep copy of this object
     */
    @Override
    public abstract GenericBaseValue<T> copy();

    @Override
    public abstract void copy(Value origin);

    @Override
    @SuppressWarnings("rawtypes")
    public boolean equals(Object obj)
    {
        if (!(obj instanceof GenericBaseValue))
        {
            /*
             * if this.value == null and obj is null return true because both values are null
             */
            return (obj == null && this.value == null);
        }

        GenericBaseValue valueObj = (GenericBaseValue) obj;

        if (valueObj.value == null && this.value == null)
        {
            return true;
        }
        else if (valueObj.value == null)
        {
            return false;
        }
        else if (valueObj.value.equals(this.value))
        {
            return true;
        }

        return this == obj;
    }

    @Override
    public abstract void fromBytes(ByteBuf buffer);

    @Override
    public abstract void toBytes(ByteBuf buffer);

    public abstract void valueFromBytes(ByteBuf buffer);

    public abstract void valueToBytes(ByteBuf buffer);

    @Override
    public abstract void valueFromJSON(JsonElement element);

    @Override
    public abstract JsonElement valueToJSON();

    public abstract void valueFromNBT(Tag tag);

    public abstract Tag valueToNBT();

    public abstract T interpolate(Interpolation interpolation, GenericBaseValue<?> to, float factor);
}
