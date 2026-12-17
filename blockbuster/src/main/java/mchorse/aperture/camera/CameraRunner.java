package mchorse.aperture.camera;

import mchorse.aperture.Aperture;
import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.data.Angle;
import mchorse.aperture.camera.data.Point;
import mchorse.aperture.camera.data.Position;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import java.util.function.Supplier;

public class CameraRunner implements CameraExporter.PositionSource
{
    public interface CurveApplier
    {
        void applyCurves(CameraProfile profile, long progress, float partialTick);
    }

    public static CurveApplier curveApplier;

    /**
     * Is camera runner running?
     */
    private boolean isRunning = false;

    /**
     * Camera profile which is getting currently played
     */
    private CameraProfile profile;

    /**
     * Position used to apply fixtures and modifiers upon
     */
    private Position position = new Position(0, 0, 0, 0, 0);

    /**
     * How many ticks passed since the beginning
     */
    public long ticks;

    /**
     * This field is responsible for handling the outside mode
     */
    public CameraOutside outside = new CameraOutside();

    /* Used by camera renderer */
    public float yaw = 0.0F;
    public float pitch = 0.0F;
    public Supplier<Long> duration;

    /* Skip first tick update after scrub */
    public boolean skipUpdate = false;

    /* Profile access methods */

    public boolean isRunning()
    {
        return this.isRunning;
    }

    public Position getPosition()
    {
        return this.position;
    }

    public CameraProfile getProfile()
    {
        return this.profile;
    }

    /* Playback methods (start/stop) */

    public void toggle(CameraProfile profile, long ticks)
    {
        this.toggle(profile, ticks, null);
    }

    public void toggle(CameraProfile profile, long ticks, Supplier<Long> duration)
    {
        if (this.isRunning)
        {
            this.stop();
        }
        else
        {
            this.start(profile, ticks, duration);
        }
    }

    /**
     * Start the profile runner from the first tick
     */
    public void start(CameraProfile profile)
    {
        this.start(profile, 0);
    }

    /**
     * Start the profile runner from the first tick
     */
    public void start(CameraProfile profile, long ticks)
    {
        this.start(profile, ticks, null);
    }

    public void start(CameraProfile profile, long start, Supplier<Long> duration)
    {
        if (profile == null)
        {
            return;
        }

        this.profile = profile;

        LocalPlayer player = player();

        if (!this.isRunning)
        {
            ClientProxy.control.cache();

            if (player != null)
            {
                this.position.set(player);

                if (Aperture.spectator.get() && !Aperture.outside.get() && CameraControl.getGameMode() != GameType.SPECTATOR)
                {
                    player.connection.sendCommand("gamemode spectator");
                }
            }

            this.attachOutside();
        }

        if (player != null)
        {
            this.position.set(player);
        }

        this.isRunning = true;
        this.ticks = start;
        this.duration = duration;
        this.skipUpdate = true;
    }

    /**
     * Stop playback of camera profile
     */
    public void stop()
    {
        if (this.isRunning)
        {
            ClientProxy.control.restore();

            this.detachOutside();
        }

        this.isRunning = false;
        this.profile = null;
        this.duration = null;
        this.skipUpdate = false;

        ClientProxy.control.resetRoll();
    }

    /**
     * Attach outside mode handler
     */
    public void attachOutside()
    {
        if (!this.outside.active && Aperture.outside.get())
        {
            this.outside.start();
        }
    }

    /**
     * Detach outside mode handler
     */
    public void detachOutside()
    {
        if (this.outside.active)
        {
            this.outside.stop();
        }
    }

    public void setTick(long ticks)
    {
        this.ticks = ticks;
        this.skipUpdate = this.isRunning ? true : false;
    }

    public void onRenderTick(float partialTick)
    {
        if (!this.isRunning)
        {
            return;
        }

        Minecraft mc = Minecraft.getInstance();

        if (this.profile == null || (mc != null && mc.player == null))
        {
            this.stop();

            return;
        }

        long profileDuration = this.profile.getDuration();
        long duration = this.duration == null ? profileDuration : this.duration.get();
        long progress = this.ticks;

        if (progress >= duration)
        {
            this.stop();
        }
        else
        {
            if (Aperture.debugTicks.get())
            {
                Aperture.LOGGER.info("Camera render frame: " + partialTick + " " + this.ticks);
            }

            double prevX = this.position.point.x;
            double prevY = this.position.point.y;
            double prevZ = this.position.point.z;

            if (curveApplier != null)
            {
                curveApplier.applyCurves(this.profile, progress, partialTick);
            }

            if (progress < profileDuration)
            {
                this.profile.applyProfile(progress, partialTick, this.position);
            }

            Point point = this.position.point;
            Angle angle = this.position.angle;

            ClientProxy.control.roll = angle.roll;

            /* Fighting with Optifine disappearing entities bug */
            double y = point.y + Math.sin(progress) * 0.000000001 + 0.000000001;

            LocalPlayer player = player();

            if (player != null)
            {
                /* Velocity simulation (useful for recording the player) */
                this.setCameraPosition(player, point.x, y, point.z, angle);

                if (!this.outside.active)
                {
                    player.setDeltaMovement(Vec3.ZERO);
                }

                if (mc != null && !mc.hasSingleplayerServer() && !this.outside.active)
                {
                    double dx = point.x - prevX;
                    double dy = point.y - prevY;
                    double dz = point.z - prevZ;

                    if (dx * dx + dy * dy + dz * dz >= 10 * 10)
                    {
                        /* Make it compatible with Essentials plugin, which replaced the native /tp command */
                        if (Aperture.essentialsTeleport.get())
                        {
                            player.connection.sendCommand("minecraft:tp " + point.x + " " + point.y + " " + point.z + " " + angle.yaw + " " + angle.pitch);
                        }
                        else
                        {
                            player.connection.sendCommand("tp " + point.x + " " + point.y + " " + point.z + " " + angle.yaw + " " + angle.pitch);
                        }
                    }
                }

                if (player.isShiftKeyDown())
                {
                    player.setShiftKeyDown(false);
                }
            }

            this.yaw = angle.yaw;
            this.pitch = angle.pitch;
        }
    }

    public void setCameraPosition(LocalPlayer player, double x, double y, double z, Angle angle)
    {
        LivingEntity camera = this.outside.active ? this.outside.camera : player;

        camera.moveTo(x, Math.max(y - camera.getEyeHeight(), -64.0), z, angle.yaw % 360, angle.pitch);
        camera.absMoveTo(x, Math.max(y - camera.getEyeHeight(), -64.0), z, angle.yaw % 360, angle.pitch);
        camera.setYHeadRot(angle.yaw);
        camera.yHeadRotO = angle.yaw;
    }

    public void onPlayerTick()
    {
        if (!this.isRunning)
        {
            return;
        }

        if (Aperture.debugTicks.get())
        {
            Aperture.LOGGER.info("Camera frame: " + this.ticks);
        }

        if (this.skipUpdate)
        {
            this.skipUpdate = false;
        }
        else
        {
            this.ticks++;
        }
    }

    private static LocalPlayer player()
    {
        Minecraft mc = Minecraft.getInstance();

        return mc == null ? null : mc.player;
    }
}
