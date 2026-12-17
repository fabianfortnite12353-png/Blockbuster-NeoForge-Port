package mchorse.aperture.camera.fixtures;

import mchorse.aperture.camera.CameraProfile;
import mchorse.aperture.camera.FixtureRegistry;
import mchorse.aperture.camera.data.Position;
import mchorse.aperture.camera.data.StructureBase;
import mchorse.aperture.camera.values.ValueModifiers;
import mchorse.mclib.config.values.ValueInt;
import mchorse.mclib.config.values.ValueLong;
import mchorse.mclib.config.values.ValueString;
import mchorse.mclib.network.IByteBufSerializable;
import net.minecraft.world.entity.player.Player;

public abstract class AbstractFixture extends StructureBase implements IByteBufSerializable
{
    public final ValueString name = new ValueString("name", "");

    /**
     * Custom color tint for fixtures.
     */
    public final ValueInt color = new ValueInt("color", 0);

    public final ValueLong duration = new ValueLong("duration", 1, 1, Long.MAX_VALUE);

    /**
     * List of camera modifiers.
     */
    public final ValueModifiers modifiers = new ValueModifiers("modifiers");

    public AbstractFixture(long duration)
    {
        this.setDuration(duration);

        this.register(this.name);
        this.register(this.color);
        this.register(this.duration);
        this.register(this.modifiers);
    }

    public void initiate()
    {}

    /* Duration management */

    /**
     * Set duration (duration is in milliseconds)
     */
    public void setDuration(long duration)
    {
        this.duration.set(duration);
    }

    /**
     * Get duration
     */
    public long getDuration()
    {
        return this.duration.get();
    }

    /**
     * Get some properties from player upon creation
     */
    public void fromPlayer(Player player)
    {}

    /* Abstract methods */

    public void applyFixture(long ticks, float partialTick, CameraProfile profile, Position pos)
    {
        this.applyFixture(ticks, partialTick, partialTick, profile, pos);
    }

    public abstract void applyFixture(long ticks, float partialTick, float previewPartialTick, CameraProfile profile, Position pos);

    public void applyFixture(double range, float partialTick, CameraProfile profile, Position pos)
    {
        long ticks = (long) (range * this.getDuration());

        this.applyFixture(ticks, partialTick, profile, pos);
    }

    public void applyLast(CameraProfile profile, Position pos)
    {
        this.applyFixture(this.getDuration(), 0, profile, pos);
    }

    public final AbstractFixture copy()
    {
        AbstractFixture fixture = this.create(this.getDuration());

        fixture.copy(this);

        return fixture;
    }

    public abstract AbstractFixture create(long duration);

    public void copyByReplacing(AbstractFixture from)
    {
        this.copy(from);
        this.setDuration(from.getDuration());
    }

    public AbstractFixture breakDown(long offset)
    {
        long duration = this.getDuration();

        if (offset <= 0 || offset >= duration)
        {
            return null;
        }

        AbstractFixture fixture = this.copy();

        fixture.setDuration(duration - offset);

        for (int i = 0; i < fixture.modifiers.size(); i++)
        {
            fixture.modifiers.get(i).breakDown(this.modifiers.get(i), offset, duration);
        }

        fixture.breakDownFixture(this, offset);

        return fixture;
    }

    protected void breakDownFixture(AbstractFixture original, long offset)
    {}
}
