package mchorse.blockbuster.client.video;

import mchorse.aperture.camera.CameraExporter;
import mchorse.aperture.client.gui.GuiMinemaPanel;
import mchorse.aperture.utils.EntitySelector;
import mchorse.blockbuster_pack.trackers.MorphTracker;
import mchorse.blockbuster.fabric.WorldRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import javax.vecmath.Vector3d;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public final class TrackingHooks
{
    private TrackingHooks()
    {}

    /** Installed once from {@code ApertureClient}, after the recorder backend. */
    public static void install()
    {
        CameraExporter.cameraPosition = TrackingHooks::cameraPosition;
        CameraExporter.partialTicks = TrackingHooks::partialTicks;
        CameraExporter.entitySource = TrackingHooks::findEntities;
        CameraExporter.captureInfo = TrackingHooks::captureInfo;
        CameraExporter.exportDir = () -> MinemaBackend.moviesDir().toPath();

        MorphTracker.apertureHook = TrackingHooks::trackMorph;

        WorldRenderEvents.AFTER_SETUP.register(context -> GuiMinemaPanel.trackingExporter.addCameraFrame());
        WorldRenderEvents.END.register(context -> GuiMinemaPanel.trackingExporter.frameEnd());
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    private static Vector3d cameraPosition()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.gameRenderer == null)
        {
            return null;
        }

        Camera camera = mc.gameRenderer.getMainCamera();

        if (camera == null)
        {
            return null;
        }

        Vec3 pos = camera.getPosition();

        return new Vector3d(pos.x, pos.y, pos.z);
    }

    private static float partialTicks()
    {
        Minecraft mc = Minecraft.getInstance();

        return mc == null ? 0F : mc.getTimer().getGameTimeDeltaPartialTick(false);
    }

    private static CameraExporter.CaptureInfo captureInfo()
    {
        Minecraft mc = Minecraft.getInstance();

        int width = mc == null || mc.getWindow() == null ? 0 : mc.getWindow().getWidth();
        int height = mc == null || mc.getWindow() == null ? 0 : mc.getWindow().getHeight();

        VideoParams params = MinemaBackend.buildParams("tracking", null, width, height);

        return new CameraExporter.CaptureInfo(
            params.fps(),
            params.width(),
            params.height(),
            params.heldFrames(),
            1 << params.motionBlur()
        );
    }

    private static Collection<CameraExporter.TrackedEntity> findEntities(String token) throws Exception
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.player == null)
        {
            return Collections.emptyList();
        }

        List<Entity> matched = EntitySelector.matchEntities(mc.player, token, Entity.class);
        List<CameraExporter.TrackedEntity> snapshots = new ArrayList<CameraExporter.TrackedEntity>();

        for (Entity entity : matched)
        {
            snapshots.add(snapshot(entity));
        }

        return snapshots;
    }

    /** Package-visible for the snapshot test. */
    static CameraExporter.TrackedEntity snapshot(Entity entity)
    {
        boolean living = entity instanceof LivingEntity;

        return new CameraExporter.TrackedEntity(
            entity.getStringUUID(),
            entity.getName().getString(),
            entity.xOld, entity.yOld, entity.zOld,
            entity.getX(), entity.getY(), entity.getZ(),
            living,
            living ? ((LivingEntity) entity).yBodyRotO : 0,
            living ? ((LivingEntity) entity).yBodyRot : 0
        );
    }

    static void trackMorph(MorphTracker tracker)
    {
        if (GuiMinemaPanel.trackingExporter.isTracking())
        {
            if (tracker.getTrackingPacket() == null)
            {
                CameraExporter.TrackingPacket packet = new CameraExporter.TrackingPacket(
                    tracker.name.isEmpty() ? "Unnamed" : tracker.name, tracker.getCombineTracking());

                if (GuiMinemaPanel.trackingExporter.addTracker(packet))
                {
                    tracker.setTrackingPacket(packet);
                }
            }

            GuiMinemaPanel.trackingExporter.track(tracker.getTrackingPacket());
        }
    }
}
