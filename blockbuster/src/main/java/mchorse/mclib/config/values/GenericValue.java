package mchorse.mclib.config.values;

import mchorse.mclib.utils.ICopy;

public abstract class GenericValue<T> extends GenericBaseValue<T>
{
    protected T defaultValue;

    public GenericValue(String id)
    {
        super(id);
    }

    public GenericValue(String id, T defaultValue)
    {
        super(id);

        this.defaultValue = (defaultValue == null) ? this.getNullValue() : defaultValue;

        this.reset();
    }

    /**
     * Reset this value to defaultValue. Calls {@link #set(Object)}
     */
    @Override
    public void reset()
    {
        this.set(this.defaultValue);
    }

    public boolean hasChanged()
    {
        if (this.value == null && this.defaultValue == null)
        {
            return false;
        }
        else if (this.value == null)
        {
            return true;
        }

        return !this.value.equals(this.defaultValue);
    }
}
