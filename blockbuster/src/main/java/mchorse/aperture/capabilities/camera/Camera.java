package mchorse.aperture.capabilities.camera;

import mchorse.aperture.capabilities.CameraAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public class Camera implements ICamera
{
    public ItemInfo camera = new ItemInfo();

    public static ICamera get(Player player)
    {
        return player instanceof CameraAccessor ? ((CameraAccessor) player).aperture$getCamera() : null;
    }

    @Override
    public String currentProfile()
    {
        return this.camera.filename;
    }

    @Override
    public long currentProfileTimestamp()
    {
        return this.camera.timestamp;
    }

    @Override
    public boolean hasProfile()
    {
        return !this.camera.filename.isEmpty();
    }

    @Override
    public void setCurrentProfile(String filename)
    {
        this.camera.filename = filename;
    }

    @Override
    public void setCurrentProfileTimestamp(long timestamp)
    {
        this.camera.timestamp = timestamp;
    }

    public CompoundTag serializeNBT()
    {
        CompoundTag tag = new CompoundTag();

        tag.putString("Profile", this.currentProfile());

        return tag;
    }

    public void deserializeNBT(CompoundTag tag)
    {
        this.setCurrentProfile(tag.getString("Profile"));
    }

    public static class ItemInfo
    {
        public String filename;
        public long timestamp;

        public ItemInfo()
        {
            this("", -1);
        }

        public ItemInfo(String filename, long timestamp)
        {
            this.filename = filename;
            this.timestamp = timestamp;
        }
    }
}
