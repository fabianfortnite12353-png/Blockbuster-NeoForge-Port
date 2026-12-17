package mchorse.blockbuster_pack.trackers;

import java.util.Objects;

import mchorse.mclib.network.INBTSerializable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

public abstract class BaseTracker implements INBTSerializable
{
    public String name = "";

    public BaseTracker()
    {
        this.init();
    }

    public void init()
    {}

    public void track(LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks)
    {}

    public BaseTracker copy()
    {
        BaseTracker tracker = null;

        try
        {
            tracker = this.getClass().getDeclaredConstructor().newInstance();
            tracker.copy(this);
        }
        catch (ReflectiveOperationException e)
        {
            e.printStackTrace();
        }

        return tracker;
    }

    public void copy(BaseTracker tracker)
    {
        if (tracker != null)
        {
            this.name = tracker.name;
        }
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof BaseTracker)
        {
            return Objects.equals(this.name, ((BaseTracker) obj).name);
        }

        return super.equals(obj);
    }

    public boolean canMerge(BaseTracker morph)
    {
        if (morph != null)
        {
            return this.name.equals(morph.name);
        }

        return false;
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        this.name = tag.getString("Name");
    }

    @Override
    public CompoundTag toNBT(CompoundTag tag)
    {
        tag.putString("Name", this.name);

        return tag;
    }
}
