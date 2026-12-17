package mchorse.mclib.config.values;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import mchorse.mclib.utils.MathUtils;

public abstract class GenericNumberValue<T extends Number & Comparable<T>> extends GenericValue<T>
{
    protected T min;
    protected T max;

    public GenericNumberValue(String id, T defaultValue, T min, T max)
    {
        super(id);

        this.min = (min == null) ? this.getNullValue() : min;
        this.max = (max == null) ? this.getNullValue() : max;

        this.defaultValue = (defaultValue == null) ? this.getNullValue() : defaultValue;

        this.reset();
    }

    @Override
    public void setValue(Object value)
    {
        if (value == null)
        {
            return;
        }

        if (value instanceof Number)
        {
            this.set(this.numberToValue((Number) value));
        }
    }

    protected abstract T numberToValue(Number number);

    @Override
    public void set(T value)
    {
        this.value = MathUtils.clamp((value == null) ? this.getNullValue() : value, this.min, this.max);

        this.saveLater();
    }

    public T getMin()
    {
        return this.min;
    }

    public T getMax()
    {
        return this.max;
    }

    @Override
    protected abstract T getNullValue();

    /**
     * @return true when the Value is a whole number, like integer, byte or long.
     */
    public abstract boolean isInteger();

    @Override
    public JsonElement valueToJSON()
    {
        return new JsonPrimitive(this.value);
    }
}
