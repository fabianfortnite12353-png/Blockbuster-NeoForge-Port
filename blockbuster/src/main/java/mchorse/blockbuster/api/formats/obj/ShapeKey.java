package mchorse.blockbuster.api.formats.obj;

import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

public class ShapeKey
{
    public String name;
    public float value;
    public boolean relative = true;

    public ShapeKey()
    {}

    public ShapeKey(String name, float value)
    {
        this.name = name;
        this.value = value;
    }

    public ShapeKey(String name, float value, boolean relative)
    {
        this(name, value);
        this.relative = relative;
    }

    public ShapeKey setValue(float value)
    {
        this.value = value;

        return this;
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof ShapeKey)
        {
            ShapeKey shape = (ShapeKey) obj;

            return this.value == shape.value && Objects.equals(this.name, shape.name) && this.relative == shape.relative;
        }

        return super.equals(obj);
    }

    public ShapeKey copy()
    {
        return new ShapeKey(this.name, this.value, this.relative);
    }

    public Tag toNBT()
    {
        CompoundTag tag = new CompoundTag();

        tag.putString("Name", this.name);
        tag.putFloat("Value", this.value);
        tag.putBoolean("Relative", this.relative);

        return tag;
    }

    public void fromNBT(CompoundTag key)
    {
        this.name = key.getString("Name");
        this.value = key.getFloat("Value");
        this.relative = key.getBoolean("Relative");
    }
}
