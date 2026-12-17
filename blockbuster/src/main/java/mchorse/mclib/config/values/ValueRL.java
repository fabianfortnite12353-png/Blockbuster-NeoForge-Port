package mchorse.mclib.config.values;

import com.google.gson.JsonElement;
import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.utils.Interpolation;
import mchorse.mclib.utils.resources.RLUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

public class ValueRL extends GenericValue<ResourceLocation> implements IServerValue
{
    private boolean useServer;

    public ValueRL(String id)
    {
        super(id);
    }

    public ValueRL(String id, ResourceLocation defaultValue)
    {
        super(id);

        this.defaultValue = defaultValue;
    }

    /**
     * @return the reference to {@link #value} or {@link #serverValue}.
     */
    @Override
    public ResourceLocation get()
    {
        return !this.useServer ? this.value : this.serverValue;
    }

    @Override
    public void set(ResourceLocation value)
    {
        this.value = value;

        this.saveLater();
    }

    public void set(String value)
    {
        this.set(RLUtils.create(value));
    }

    @Override
    public void resetServer()
    {
        this.useServer = false;
        this.serverValue = null;
    }

    @Override
    public void reset()
    {
        this.set(RLUtils.clone(this.defaultValue));
    }

    @Override
    public void valueFromJSON(JsonElement element)
    {
        this.value = RLUtils.create(element);
    }

    @Override
    public JsonElement valueToJSON()
    {
        return RLUtils.writeJson(this.value);
    }

    @Override
    public void valueFromNBT(Tag tag)
    {
        this.set(RLUtils.create(tag));
    }

    @Override
    public Tag valueToNBT()
    {
        return RLUtils.writeNbt(this.value);
    }

    @Override
    public boolean parseFromCommand(String value)
    {
        this.set(RLUtils.create(value));

        return true;
    }

    @Override
    public void copy(Value value)
    {
        if (value instanceof ValueRL)
        {
            this.value = RLUtils.clone(((ValueRL) value).value);
        }
    }

    @Override
    public void copyServer(Value value)
    {
        if (value instanceof ValueRL)
        {
            this.useServer = true;
            this.serverValue = RLUtils.clone(((ValueRL) value).value);
        }
    }

    @Override
    public void fromBytes(ByteBuf buffer)
    {
        superFromBytes(buffer);

        this.value = this.readRL(buffer);
        this.defaultValue = this.readRL(buffer);
    }

    private ResourceLocation readRL(ByteBuf buffer)
    {
        if (buffer.readBoolean())
        {
            CompoundTag tag = ForgeByteBufUtils.readTag(buffer);

            return RLUtils.create(tag.get("RL"));
        }

        return null;
    }

    @Override
    public void toBytes(ByteBuf buffer)
    {
        superToBytes(buffer);

        this.writeRL(buffer, this.value);
        this.writeRL(buffer, this.defaultValue);
    }

    @Override
    public void valueFromBytes(ByteBuf buffer)
    {
        this.value = this.readRL(buffer);
    }

    @Override
    public void valueToBytes(ByteBuf buffer)
    {
        this.writeRL(buffer, this.value);
    }

    private void writeRL(ByteBuf buffer, ResourceLocation rl)
    {
        buffer.writeBoolean(rl != null);

        if (rl != null)
        {
            CompoundTag tag = new CompoundTag();

            tag.put("RL", RLUtils.writeNbt(rl));
            ForgeByteBufUtils.writeTag(buffer, tag);
        }
    }

    @Override
    public String toString()
    {
        return this.value == null ? "" : this.value.toString();
    }

    @Override
    public ValueRL copy()
    {
        ValueRL clone = new ValueRL(this.id);
        clone.value = RLUtils.clone(this.value);
        clone.defaultValue = RLUtils.clone(this.defaultValue);
        clone.serverValue = RLUtils.clone(this.serverValue);
        clone.useServer = this.useServer;

        return clone;
    }

    @Override
    public ResourceLocation interpolate(Interpolation interpolation, GenericBaseValue<?> to, float factor)
    {
        if (!(to.value instanceof ResourceLocation)) return RLUtils.clone(this.value);

        return factor == 1F ? RLUtils.clone((ResourceLocation) to.value) : RLUtils.clone(this.value);
    }
}
