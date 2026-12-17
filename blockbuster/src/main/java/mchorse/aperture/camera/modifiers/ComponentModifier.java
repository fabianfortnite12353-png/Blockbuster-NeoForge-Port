package mchorse.aperture.camera.modifiers;

import mchorse.mclib.config.values.ValueInt;

public abstract class ComponentModifier extends AbstractModifier
{
    public final ValueInt active = new ValueInt("active");

    public ComponentModifier()
    {
        super();

        this.register(this.active);
    }

    /**
     * Whether current given bit is 1
     */
    public boolean isActive(int bit)
    {
        return (this.active.get() >> bit & 1) == 1;
    }
}
