package mchorse.mclib.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.netty.buffer.ByteBuf;
import mchorse.mclib.config.values.GenericBaseValue;
import mchorse.mclib.config.values.GenericValue;
import mchorse.mclib.network.IByteBufSerializable;
import mchorse.mclib.network.INBTSerializable;
import net.minecraft.nbt.CompoundTag;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ValueSerializer implements IByteBufSerializable, INBTSerializable, ICopy<ValueSerializer>
{
    private final Map<String, Value<?>> pool = new LinkedHashMap<>();

    private final Map<String, String> nbtMap = new HashMap<>();
    private final Map<String, String> jsonMap = new HashMap<>();

    public <T> Value<T> registerValue(GenericBaseValue<T> value)
    {
        return this.poolValue(value);
    }

    public Optional<GenericBaseValue<?>> getValue(String path)
    {
        return this.pool.containsKey(path) ? Optional.of(this.pool.get(path).value) : Optional.empty();
    }

    /**
     * @return a list of all the registered values.
     */
    public List<GenericBaseValue<?>> getValues()
    {
        List<GenericBaseValue<?>> values = new ArrayList<>();

        for (Value<?> value : this.pool.values())
        {
            values.add(value.value);
        }

        return values;
    }

    @Deprecated
    public void registerNBTValue(String nbt, GenericBaseValue<?> value)
    {
        this.registerValue(nbt, "", value, false, false);
    }

    @Deprecated
    public void registerNBTValue(String nbt, GenericBaseValue<?> value, boolean alwaysWrite)
    {
        this.registerValue(nbt, "", value, alwaysWrite, false);
    }

    @Deprecated
    public void registerJSONValue(String json, GenericBaseValue<?> value)
    {
        this.registerValue("", json, value, false, false);
    }

    @Deprecated
    public void registerJSONValue(String json, GenericBaseValue<?> value, boolean alwaysWrite)
    {
        this.registerValue("", json, value, false, alwaysWrite);
    }

    @Deprecated
    public void registerValue(String nbt, String json, GenericBaseValue<?> value)
    {
        this.registerValue(nbt, json, value, false, false);
    }

    @Deprecated
    public void registerValue(String nbt, String json, GenericBaseValue<?> value, boolean alwaysWriteNBT, boolean alwaysWriteJSON)
    {
        if (!nbt.isEmpty() && !this.nbtMap.containsKey(nbt))
        {
            Value<?> packet = this.poolValue(value);
            packet.serializeNBT(nbt, alwaysWriteNBT);
        }

        if (!json.isEmpty() && !this.jsonMap.containsKey(json))
        {
            Value<?> packet = this.poolValue(value);
            packet.serializeJSON(json, alwaysWriteJSON);
        }
    }

    /**
     * @throws IllegalArgumentException when the path of the value is already registered.
     */
    @SuppressWarnings("unchecked")
    protected <T> Value<T> poolValue(GenericBaseValue<T> value)
    {
        String key = value.getPath();

        if (this.pool.containsKey(key) && this.pool.get(key).value != value)
        {
            throw new IllegalArgumentException("The provided value's path is already registered with a different value reference.");
        }

        Value<T> packet;

        if (this.pool.containsKey(key))
        {
            packet = (Value<T>) this.pool.get(key);
        }
        else
        {
            packet = new Value<>(value, this);
            this.pool.put(key, packet);
        }

        return packet;
    }

    protected void putNBTValue(String name, Value<?> value)
    {
        String key = value.value.getPath();

        if (this.nbtMap.containsKey(name) && !this.nbtMap.get(name).equals(key))
        {
            throw new IllegalArgumentException("The provided nbt name is already registered with a different value reference.");
        }

        if (this.pool.containsKey(key) && this.pool.get(key).value != value.value)
        {
            throw new IllegalArgumentException("The provided value's path is already registered with a different value reference.");
        }

        this.pool.put(key, value);
        this.nbtMap.put(name, key);
    }

    /**
     * @throws IllegalArgumentException when the name is already registered with a different value reference.
     */
    protected void putJSONValue(String name, Value<?> value)
    {
        String key = value.value.getPath();

        if (this.jsonMap.containsKey(name) && !this.jsonMap.get(name).equals(key))
        {
            throw new IllegalArgumentException("The provided json name is already registered with a different value reference.");
        }

        if (this.pool.containsKey(key) && this.pool.get(key).value != value.value)
        {
            throw new IllegalArgumentException("The provided value's path is already registered with a different value reference.");
        }

        this.pool.put(key, value);
        this.jsonMap.put(name, key);
    }

    /**
     * Calls {@link GenericBaseValue#valueFromBytes(ByteBuf)}
     */
    @Override
    public void fromBytes(ByteBuf buffer)
    {
        for (Value<?> value : this.pool.values())
        {
            value.value.valueFromBytes(buffer);
        }
    }

    /**
     * Calls {@link GenericBaseValue#valueToBytes(ByteBuf)}
     */
    @Override
    public void toBytes(ByteBuf buffer)
    {
        for (Value<?> value : this.pool.values())
        {
            value.value.valueToBytes(buffer);
        }
    }

    /**
     * Calls {@link GenericBaseValue#valueFromNBT}
     */
    @Override
    public void fromNBT(CompoundTag tag)
    {
        for (Map.Entry<String, String> entry : this.nbtMap.entrySet())
        {
            Value<?> packet = this.pool.get(entry.getValue());
            GenericBaseValue<?> value = packet.value;
            String key = entry.getKey();

            if (tag.contains(key))
            {
                value.valueFromNBT(tag.get(key));
            }
        }
    }

    @Override
    @SuppressWarnings("rawtypes")
    public CompoundTag toNBT(CompoundTag tag)
    {
        for (Map.Entry<String, String> entry : this.nbtMap.entrySet())
        {
            Value<?> packet = this.pool.get(entry.getValue());
            GenericBaseValue<?> value = packet.value;

            if (!packet.nbtAlwaysWrite && value instanceof GenericValue && !((GenericValue) value).hasChanged())
            {
                continue;
            }

            tag.put(entry.getKey(), value.valueToNBT());
        }

        return tag;
    }

    @SuppressWarnings("rawtypes")
    public JsonElement toJSON()
    {
        JsonObject jsonRoot = new JsonObject();

        for (Map.Entry<String, String> entry : this.jsonMap.entrySet())
        {
            Value<?> packet = this.pool.get(entry.getValue());
            GenericBaseValue<?> value = packet.value;

            if (!packet.jsonAlwaysWrite && value instanceof GenericValue && !((GenericValue) value).hasChanged())
            {
                continue;
            }

            jsonRoot.add(entry.getKey(), value.valueToJSON());
        }

        return jsonRoot;
    }

    public void fromJSON(JsonElement element)
    {
        if (!element.isJsonObject())
        {
            return;
        }

        JsonObject jsonObject = element.getAsJsonObject();

        for (Map.Entry<String, String> entry : this.jsonMap.entrySet())
        {
            Value<?> packet = this.pool.get(entry.getValue());
            GenericBaseValue<?> value = packet.value;
            String key = entry.getKey();

            if (jsonObject.has(key))
            {
                value.valueFromJSON(jsonObject.get(key));
            }
        }
    }

    public void copyValues(ValueSerializer origin)
    {
        for (Map.Entry<String, Value<?>> originEntry : origin.pool.entrySet())
        {
            if (!originEntry.getValue().copyable) continue;

            this.pool.get(originEntry.getKey()).value.copy(originEntry.getValue().value);
        }
    }

    public boolean equalsValues(ValueSerializer serializer)
    {
        for (Map.Entry<String, Value<?>> entryOrigin : serializer.pool.entrySet())
        {
            String path = entryOrigin.getKey();
            GenericBaseValue<?> originValue = entryOrigin.getValue().value;

            if (this.pool.containsKey(path) && !this.pool.get(path).value.equals(originValue)) return false;
        }

        return true;
    }

    public void interpolateFrom(Interpolation interpolation, ValueSerializer from, float factor)
    {
        for (Map.Entry<String, Value<?>> entryOrigin : from.pool.entrySet())
        {
            String path = entryOrigin.getKey();
            GenericBaseValue<?> originValue = entryOrigin.getValue().value;

            if (this.pool.containsKey(path))
            {
                this.pool.get(path).value.setValue(originValue.interpolate(interpolation, this.pool.get(path).value, factor));
            }
        }
    }

    /**
     * @return deep copy of this valueSerializer
     */
    @Override
    public ValueSerializer copy()
    {
        ValueSerializer copy = new ValueSerializer();

        copy.copy(this);

        return copy;
    }

    @Override
    public void copy(ValueSerializer origin)
    {
        this.jsonMap.clear();
        this.jsonMap.putAll(origin.jsonMap);

        this.nbtMap.clear();
        this.nbtMap.putAll(origin.nbtMap);

        for (Map.Entry<String, Value<?>> entryOrigin : origin.pool.entrySet())
        {
            this.pool.put(entryOrigin.getKey(), entryOrigin.getValue().copy(this));
        }
    }

    public static class Value<T>
    {
        private String nbt;
        private boolean nbtAlwaysWrite;
        private String json;
        private boolean jsonAlwaysWrite;
        private boolean copyable = true;
        private GenericBaseValue<T> value;
        private ValueSerializer serializer;

        public Value(GenericBaseValue<T> value, ValueSerializer serializer)
        {
            this.value = value;
            this.serializer = serializer;
        }

        /**
         * @throws IllegalArgumentException when the name is already registered with a different value reference.
         */
        public Value<T> serializeNBT(String nbt)
        {
            return this.serializeNBT(nbt, false);
        }

        /**
         * @throws IllegalArgumentException when the name is already registered with a different value reference.
         */
        public Value<T> serializeNBT(String nbt, boolean alwaysWrite)
        {
            this.nbt = nbt;
            this.nbtAlwaysWrite = alwaysWrite;
            this.serializer.putNBTValue(nbt, this);

            return this;
        }

        /**
         * @throws IllegalArgumentException when the name is already registered with a different value reference.
         */
        public Value<T> serializeJSON(String json)
        {
            return this.serializeJSON(json, false);
        }

        /**
         * @throws IllegalArgumentException when the name is already registered with a different value reference.
         */
        public Value<T> serializeJSON(String json, boolean alwaysWrite)
        {
            this.json = json;
            this.jsonAlwaysWrite = alwaysWrite;
            this.serializer.putJSONValue(json, this);

            return this;
        }

        public Value<T> copyable()
        {
            this.copyable = true;

            return this;
        }

        public Value<T> nonCopyable()
        {
            this.copyable = false;

            return this;
        }

        public Value<T> copy(ValueSerializer destinationSerializer)
        {
            Value<T> copy = new Value<>((GenericBaseValue<T>) this.value.copy(), destinationSerializer);

            copy.json = this.json;
            copy.jsonAlwaysWrite = this.jsonAlwaysWrite;
            copy.nbt = this.nbt;
            copy.nbtAlwaysWrite = this.nbtAlwaysWrite;
            copy.copyable = this.copyable;

            return copy;
        }
    }
}
