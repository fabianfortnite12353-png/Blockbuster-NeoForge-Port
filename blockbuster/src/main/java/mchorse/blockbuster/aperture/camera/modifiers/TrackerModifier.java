package mchorse.blockbuster.aperture.camera.modifiers;

import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

import mchorse.aperture.camera.CameraProfile;
import mchorse.aperture.camera.data.Angle;
import mchorse.aperture.camera.data.Position;
import mchorse.aperture.camera.fixtures.AbstractFixture;
import mchorse.aperture.camera.modifiers.AbstractModifier;
import mchorse.aperture.camera.modifiers.EntityModifier;
import mchorse.blockbuster_pack.morphs.TrackerMorph;
import mchorse.blockbuster_pack.trackers.ApertureCamera;
import mchorse.mclib.config.values.ValueBoolean;
import mchorse.mclib.config.values.ValueFloat;
import mchorse.metamorph.api.EntityUtils;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class TrackerModifier extends EntityModifier
{
    public static Function<String, List<Entity>> actorQuery;

    public interface ICapturePass
    {
        void capture(Entity entity, float partialTick);
    }

    public static ICapturePass capturePass;

    public final ValueFloat yaw = new ValueFloat("yaw");
    public final ValueFloat pitch = new ValueFloat("pitch");
    public final ValueFloat roll = new ValueFloat("roll");
    public final ValueBoolean relative = new ValueBoolean("relative", true);
    public final ValueBoolean mainCam = new ValueBoolean("main_cam", true);
    public final ValueBoolean lookAt = new ValueBoolean("look_at");

    public TrackerModifier()
    {
        super();

        this.register(this.yaw);
        this.register(this.pitch);
        this.register(this.roll);
        this.register(this.relative);
        this.register(this.mainCam);
        this.register(this.lookAt);
    }

    @Override
    public AbstractModifier create()
    {
        return new TrackerModifier();
    }

    @Override
    public void modify(long ticks, long offset, AbstractFixture fixture, float partialTick, float previewPartialTick, CameraProfile profile, Position pos)
    {
        if (this.checkForDead())
        {
            this.tryFindingEntity();
        }

        if (this.entities == null)
        {
            return;
        }

        if (!this.lookAt.get())
        {
            this.position.copy(pos);
        }

        if (fixture != null && this.relative.get())
        {
            fixture.applyFixture(0, 0, 0, profile, this.position);
        }

        if (!this.lookAt.get())
        {
            this.position.point.x = pos.point.x - this.position.point.x;
            this.position.point.y = pos.point.y - this.position.point.y;
            this.position.point.z = pos.point.z - this.position.point.z;

            this.position.angle.yaw = pos.angle.yaw - this.position.angle.yaw;
            this.position.angle.pitch = pos.angle.pitch - this.position.angle.pitch;
            this.position.angle.roll = pos.angle.roll - this.position.angle.roll;

            ApertureCamera.tracking = this.selector.get();

            ApertureCamera.offsetPos.x = (float) this.offset.get().x;
            ApertureCamera.offsetPos.y = (float) this.offset.get().y;
            ApertureCamera.offsetPos.z = (float) this.offset.get().z;

            ApertureCamera.offsetRot.x = this.pitch.get();
            ApertureCamera.offsetRot.y = this.yaw.get();
            ApertureCamera.offsetRot.z = this.roll.get();

            if (this.mainCam.get())
            {
                ApertureCamera.offsetPos.x += this.position.point.x;
                ApertureCamera.offsetPos.y += this.position.point.y;
                ApertureCamera.offsetPos.z += this.position.point.z;

                ApertureCamera.offsetRot.x += this.position.angle.pitch;
                ApertureCamera.offsetRot.y += this.position.angle.yaw;
                ApertureCamera.offsetRot.z += this.position.angle.roll;
            }
        }

        Entity tracked = this.entities.get(0);

        ApertureCamera.enable = true;

        try
        {
            if (capturePass != null)
            {
                capturePass.capture(tracked, partialTick);
            }
        }
        finally
        {
            ApertureCamera.enable = false;
        }

        if (this.lookAt.get())
        {
            double dX = ApertureCamera.pos.x - pos.point.x + this.offset.get().x;
            double dY = ApertureCamera.pos.y - pos.point.y + this.offset.get().y;
            double dZ = ApertureCamera.pos.z - pos.point.z + this.offset.get().z;

            Angle angle = Angle.angle(dX, dY, dZ);

            if (this.relative.get())
            {
                angle.yaw += pos.angle.yaw + this.yaw.get() - this.position.angle.yaw;
                angle.pitch += pos.angle.pitch + this.pitch.get() - this.position.angle.pitch;
            }

            pos.angle.set(angle.yaw, angle.pitch);
        }
        else
        {
            pos.point.set(ApertureCamera.pos.x, ApertureCamera.pos.y, ApertureCamera.pos.z);

            if (this.mainCam.get())
            {
                pos.angle.set(ApertureCamera.rot.y, ApertureCamera.rot.x, ApertureCamera.rot.z, pos.angle.fov);
            }
            else
            {
                pos.point.x += this.position.point.x;
                pos.point.y += this.position.point.y;
                pos.point.z += this.position.point.z;
            }
        }
    }

    @Override
    public void tryFindingEntity()
    {
        String selector = this.selector.get();

        this.entities = null;

        if (selector == null || selector.isEmpty() || actorQuery == null)
        {
            return;
        }

        List<Entity> entities = actorQuery.apply(selector);

        if (entities != null && !entities.isEmpty())
        {
            this.entities = entities;
        }
    }

    @Override
    protected boolean checkForDead()
    {
        if (!super.checkForDead())
        {
            Iterator<Entity> it = this.entities.iterator();

            while (it.hasNext())
            {
                Entity entity = it.next();
                AbstractMorph morph = entity instanceof LivingEntity living
                    ? EntityUtils.getMorph(living)
                    : null;

                if (!checkTracker(morph, this.selector.get()))
                {
                    it.remove();
                }
            }

            if (this.entities.isEmpty())
            {
                this.entities = null;
            }
        }

        return this.entities == null;
    }

    public static boolean checkTracker(AbstractMorph morph, String selector)
    {
        if (morph == null || selector == null)
        {
            return false;
        }

        return MorphUtils.anyMatch(morph, (element) -> element instanceof TrackerMorph
            && ((TrackerMorph) element).tracker instanceof ApertureCamera
            && selector.equals(((TrackerMorph) element).tracker.name));
    }
}
