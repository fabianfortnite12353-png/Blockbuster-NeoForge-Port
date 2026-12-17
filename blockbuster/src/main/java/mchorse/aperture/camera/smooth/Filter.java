package mchorse.aperture.camera.smooth;

import mchorse.mclib.config.values.ValueFloat;
import mchorse.mclib.utils.Interpolations;

public class Filter
{
    /**
     * Acceleration factor
     */
    public float acc;

    /**
     * Current value
     */
    public float value;

    /**
     * Previous value
     */
    public float prevValue;

    public ValueFloat friction;

    /**
     * Factor for acceleration (should be used externally)
     */
    public ValueFloat factor;

    /**
     * Set the value for the filter
     */
    public void set(float value)
    {
        this.value = this.prevValue = value;
    }

    public void reset(float value)
    {
        this.acc = 0.0F;
        this.value = this.prevValue = value;
    }

    /**
     * Accelerate the acceleration
     */
    public void accelerate(float value)
    {
        this.acc += value;
        this.acc *= this.friction.get();

        if (Math.abs(this.acc) < 0.005F)
        {
            this.acc = 0.0F;
        }
    }

    public float interpolate(float ticks)
    {
        float result;

        this.value += this.acc;
        result = Interpolations.lerp(this.prevValue, this.value, ticks);
        this.prevValue = this.value;

        return result;
    }
}
