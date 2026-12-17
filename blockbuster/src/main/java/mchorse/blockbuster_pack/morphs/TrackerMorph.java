package mchorse.blockbuster_pack.morphs;

import com.google.common.base.Objects;

import mchorse.blockbuster_pack.trackers.BaseTracker;
import mchorse.blockbuster_pack.trackers.MorphTracker;
import mchorse.blockbuster_pack.trackers.TrackerRegistry;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;

public class TrackerMorph extends AbstractMorph
{
    public BaseTracker tracker = new MorphTracker();

    public boolean hidden = false;

    /** Drives the pointer's rainbow hue on the client; ticked in {@link #update}. */
    public int renderTimer = 0;

    public TrackerMorph()
    {
        this.name = "tracker";
    }

    @Override
    protected String getSubclassDisplayName()
    {
        if (this.tracker != null && !this.tracker.name.isEmpty())
        {
            return IKey.lang("blockbuster.gui.tracker_morph.type." + TrackerRegistry.CLASS_TO_ID.get(this.tracker.getClass())).get() + " (" + this.tracker.name + ")";
        }
        else
        {
            return IKey.lang("blockbuster.gui.tracker_morph.name").get();
        }
    }

    @Override
    public void update(LivingEntity target)
    {
        super.update(target);

        if (target.level().isClientSide())
        {
            this.renderTimer++;
        }
    }

    @Override
    public AbstractMorph create()
    {
        return new TrackerMorph();
    }

    @Override
    public float getWidth(LivingEntity target)
    {
        return 0;
    }

    @Override
    public float getHeight(LivingEntity target)
    {
        return 0;
    }

    @Override
    public void copy(AbstractMorph from)
    {
        super.copy(from);

        if (from instanceof TrackerMorph)
        {
            TrackerMorph morph = (TrackerMorph) from;

            this.tracker = null;

            if (morph.tracker != null)
            {
                this.tracker = morph.tracker.copy();
            }

            this.hidden = morph.hidden;
        }
    }

    @Override
    public boolean canMerge(AbstractMorph morph)
    {
        if (morph instanceof TrackerMorph)
        {
            this.mergeBasic(morph);

            TrackerMorph trackerMorph = (TrackerMorph) morph;

            this.hidden = trackerMorph.hidden;

            if (this.tracker != null)
            {
                return this.tracker.canMerge(trackerMorph.tracker);
            }
        }

        return super.canMerge(morph);
    }

    @Override
    public boolean equals(Object object)
    {
        boolean result = super.equals(object);

        if (object instanceof TrackerMorph)
        {
            TrackerMorph morph = (TrackerMorph) object;

            result = result && Objects.equal(this.tracker, morph.tracker);
            result = result && this.hidden == morph.hidden;

            return result;
        }

        return result;
    }

    @Override
    public boolean useTargetDefault()
    {
        return true;
    }

    @Override
    public void reset()
    {
        this.tracker = new MorphTracker();
        this.hidden = false;
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);

        if (tag.contains("Tracker", Tag.TAG_COMPOUND))
        {
            CompoundTag tracker = tag.getCompound("Tracker");

            Class<? extends BaseTracker> clazz = TrackerRegistry.ID_TO_CLASS.get(tracker.getString("Id"));

            /* backwards compatibility with old minema tracker that got merge to MorphTracker class */
            if (tracker.getString("Id").equals("minema"))
            {
                clazz = MorphTracker.class;
            }

            if (clazz != null)
            {
                try
                {
                    this.tracker = clazz.getDeclaredConstructor().newInstance();
                    this.tracker.fromNBT(tracker);
                }
                catch (ReflectiveOperationException e)
                {
                    e.printStackTrace();
                }
            }
        }

        if (tag.contains("Hidden", Tag.TAG_BYTE))
        {
            this.hidden = tag.getBoolean("Hidden");
        }
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        super.toNBT(tag);

        if (this.tracker != null)
        {
            CompoundTag tracker = new CompoundTag();

            tracker.putString("Id", TrackerRegistry.CLASS_TO_ID.get(this.tracker.getClass()));
            this.tracker.toNBT(tracker);
            tag.put("Tracker", tracker);
        }

        if (this.hidden)
        {
            tag.putBoolean("Hidden", this.hidden);
        }
    }
}
