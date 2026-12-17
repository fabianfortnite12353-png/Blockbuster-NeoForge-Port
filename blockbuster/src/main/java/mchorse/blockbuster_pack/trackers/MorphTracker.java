package mchorse.blockbuster_pack.trackers;

import java.util.function.BooleanSupplier;

import mchorse.aperture.camera.CameraExporter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

public class MorphTracker extends BaseTracker
{
    public interface ITrackerHook
    {
        void track(MorphTracker tracker);
    }

    public static ITrackerHook minemaHook;

    public static ITrackerHook apertureHook;

    public static BooleanSupplier shadowPass;

    private CameraExporter.TrackingPacket trackingPacket = null;

    /* for aperture tracking */
    private boolean combineTracking;

    public CameraExporter.TrackingPacket getTrackingPacket()
    {
        return this.trackingPacket;
    }

    public void setTrackingPacket(CameraExporter.TrackingPacket trackingPacket)
    {
        this.trackingPacket = trackingPacket;
    }

    public void setCombineTracking(boolean combineTracking)
    {
        this.combineTracking = combineTracking;
    }

    public boolean getCombineTracking()
    {
        return this.combineTracking;
    }

    @Override
    public void track(LivingEntity target, double x, double y, double z, float entityYaw, float partialTicks)
    {
        /* minema tracking */
        if (minemaHook != null)
        {
            minemaHook.track(this);
        }

        /* aperture tracking */
        if (this.trackingPacket != null && this.trackingPacket.isReset())
        {
            this.trackingPacket = null;

            return;
        }

        /* (skipped during the OptiFine shadow pass) */
        if (apertureHook != null && (shadowPass == null || !shadowPass.getAsBoolean()))
        {
            apertureHook.track(this);
        }
    }

    @Override
    public boolean canMerge(BaseTracker tracker)
    {
        if (tracker instanceof MorphTracker)
        {
            MorphTracker apTracker = (MorphTracker) tracker;
            this.combineTracking = apTracker.combineTracking;

            return super.canMerge(tracker);
        }

        return false;
    }

    @Override
    public void copy(BaseTracker tracker)
    {
        if (tracker instanceof MorphTracker)
        {
            MorphTracker trackerAperture = (MorphTracker) tracker;

            this.combineTracking = trackerAperture.combineTracking;
        }

        super.copy(tracker);
    }

    @Override
    public boolean equals(Object obj)
    {
        boolean result = false;

        if (obj instanceof MorphTracker)
        {
            MorphTracker morph = (MorphTracker) obj;

            result = super.equals(obj) && this.combineTracking == morph.combineTracking;
        }

        return result;
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);

        this.combineTracking = tag.getBoolean("CombineTracking");
    }

    @Override
    public CompoundTag toNBT(CompoundTag tag)
    {
        super.toNBT(tag);

        tag.putBoolean("CombineTracking", this.combineTracking);

        return tag;
    }
}
