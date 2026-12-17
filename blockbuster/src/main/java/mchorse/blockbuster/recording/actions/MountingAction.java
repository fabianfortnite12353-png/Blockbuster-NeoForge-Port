package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.mclib.utils.RayTracing;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import java.util.UUID;

public class MountingAction extends Action
{
    /**
     * Default UUID
     */
    public static final UUID DEFAULT = new UUID(0, 0);

    public UUID target = DEFAULT;
    public boolean isMounting;

    public MountingAction()
    {}

    public MountingAction(UUID target, boolean isMounting)
    {
        this.target = target;
        this.isMounting = isMounting;
    }

    @Override
    public void apply(LivingEntity actor)
    {
        Entity mount = EntityUtils.entityByUUID(actor.level(), this.target);

        if (mount == null)
        {
            RecordPlayer record = EntityUtils.getRecordPlayer(actor);

            if (record == null)
            {
                return;
            }

            Frame frame = record.getCurrentFrame();

            if (frame == null)
            {
                return;
            }

            float yaw = actor.getYRot();
            float pitch = actor.getXRot();
            float yawHead = actor.getYHeadRot();

            actor.setYRot(frame.yaw);
            actor.setXRot(frame.pitch);
            actor.setYHeadRot(frame.yawHead);

            mount = RayTracing.getTargetEntity(actor, 5.0);

            actor.setYRot(yaw);
            actor.setXRot(pitch);
            actor.setYHeadRot(yawHead);
        }

        if (skipsWithoutTarget(mount, this.isMounting))
        {
            return;
        }

        if (this.isMounting)
        {
            actor.startRiding(mount);
        }
        else
        {
            actor.stopRiding();
        }
    }

    static boolean skipsWithoutTarget(Entity mount, boolean isMounting)
    {
        return mount == null && isMounting;
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);
        this.target = new UUID(buf.readLong(), buf.readLong());
        this.isMounting = buf.readBoolean();
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);
        buf.writeLong(this.target.getMostSignificantBits());
        buf.writeLong(this.target.getLeastSignificantBits());
        buf.writeBoolean(this.isMounting);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        this.target = new UUID(tag.getLong("Most"), tag.getLong("Least"));
        this.isMounting = tag.getBoolean("Mounting");
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        tag.putLong("Most", this.target.getMostSignificantBits());
        tag.putLong("Least", this.target.getLeastSignificantBits());
        tag.putBoolean("Mounting", this.isMounting);
    }
}
