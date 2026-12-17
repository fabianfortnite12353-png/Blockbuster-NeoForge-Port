package mchorse.aperture.camera;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import mchorse.aperture.Aperture;
import mchorse.aperture.camera.data.Position;
import mchorse.mclib.utils.Interpolations;
import mchorse.mclib.utils.MatrixUtils;

import javax.vecmath.Matrix4d;
import javax.vecmath.Vector3d;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class CameraExporter
{
    public static final int REQUIRED_IMPORT_VERSION = 160;

    /* --------------------------------------------------------------------- */
    /* Seams                                                                 */
    /* --------------------------------------------------------------------- */

    public interface PositionSource
    {
        Position getPosition();
    }

    /** Per-frame entity snapshot for one tracked entity (see {@link EntitySource}). */
    public static final class TrackedEntity
    {
        public final String uuid;
        public final String name;
        public final double lastTickX;
        public final double lastTickY;
        public final double lastTickZ;
        public final double x;
        public final double y;
        public final double z;
        public final boolean living;
        public final double prevBodyYaw;
        public final double bodyYaw;

        public TrackedEntity(String uuid, String name, double lastTickX, double lastTickY, double lastTickZ,
            double x, double y, double z, boolean living, double prevBodyYaw, double bodyYaw)
        {
            this.uuid = uuid;
            this.name = name;
            this.lastTickX = lastTickX;
            this.lastTickY = lastTickY;
            this.lastTickZ = lastTickZ;
            this.x = x;
            this.y = y;
            this.z = z;
            this.living = living;
            this.prevBodyYaw = prevBodyYaw;
            this.bodyYaw = bodyYaw;
        }

        /** Convenience for a still, non-living entity (tests/fixtures). */
        public TrackedEntity(String uuid, String name, double x, double y, double z)
        {
            this(uuid, name, x, y, z, x, y, z, false, 0, 0);
        }
    }

    public interface EntitySource
    {
        Collection<TrackedEntity> find(String token) throws Exception;
    }

    public static final class CaptureInfo
    {
        public static final CaptureInfo DEFAULT = new CaptureInfo(60, 1920, 1080, 1, 1);

        public final int fps;
        public final int width;
        public final int height;
        public final int heldFrames;
        public final int motionBlurFrames;

        public CaptureInfo(int fps, int width, int height, int heldFrames, int motionBlurFrames)
        {
            this.fps = fps;
            this.width = width;
            this.height = height;
            this.heldFrames = Math.max(1, heldFrames);
            this.motionBlurFrames = Math.max(1, motionBlurFrames);
        }
    }

    /** Recorder capture settings, sampled once at {@link #start(PositionSource)}. */
    public static Supplier<CaptureInfo> captureInfo = () -> CaptureInfo.DEFAULT;

    public static Supplier<Vector3d> cameraPosition = () -> null;

    /** Render partial ticks ({@code MinecraftClient#getTickDelta}). */
    public static Supplier<Float> partialTicks = () -> 0F;

    public static EntitySource entitySource = (token) -> Collections.emptyList();

    public static MatrixUtils.Transformation currentTransformation;

    public static Supplier<Path> exportDir = () -> null;

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    private JsonObject wrapper = new JsonObject();
    private JsonArray cameraData = new JsonArray();
    private JsonObject entityData = new JsonObject();
    private JsonObject morphData = new JsonObject();

    private Map<String, TrackingPacket> registeredTrackingPackets = new HashMap<String, TrackingPacket>();

    private BiMap<String, String> entityNameRemaps = HashBiMap.create();

    private double[] trackingInitialPos = {0, 0, 0};

    private Set<TrackedEntity> entities = new LinkedHashSet<TrackedEntity>();

    private PositionSource runner;

    /* run variables */
    private int frame;
    /** held-frame counter, cycles {@code 1..heldFrames} (Minema's held frames) */
    private int heldframes;
    private double motionblurFrames;
    private boolean building = false;
    private boolean trackedCamera = false;

    private CaptureInfo info = CaptureInfo.DEFAULT;

    /* user defined variables */
    private boolean relativeOrigin = false;
    private String selector; //for entities

    public void setOriginX(double x)
    {
        this.trackingInitialPos[0] = x;
    }

    public void setOriginY(double y)
    {
        this.trackingInitialPos[1] = y;
    }

    public void setOriginZ(double z)
    {
        this.trackingInitialPos[2] = z;
    }

    public double getOriginX()
    {
        return this.trackingInitialPos[0];
    }

    public double getOriginY()
    {
        return this.trackingInitialPos[1];
    }

    public double getOriginZ()
    {
        return this.trackingInitialPos[2];
    }

    /**
     * Sets the entity selector String and then tries to find these entities.
     */
    public void setEntitiesSelector(String selector)
    {
        this.selector = selector;
    }

    public String getEntitiesSelector()
    {
        return this.selector;
    }

    public int getFrame()
    {
        return (int) Math.floor(this.frame / this.motionblurFrames);
    }

    public boolean isTracking()
    {
        return this.building;
    }

    public boolean isRelativeOrigin()
    {
        return this.relativeOrigin;
    }

    public void setRelativeOrigin(boolean relativeOrigin)
    {
        this.relativeOrigin = relativeOrigin;
    }

    public String toJson()
    {
        return this.wrapper.toString();
    }

    /** Camera frames captured so far (test/inspection helper). */
    public int getCameraFrameCount()
    {
        return this.cameraData.size();
    }

    /**
     * reset the class variables to default values - standby for next export process
     */
    public void reset()
    {
        this.wrapper = new JsonObject();
        this.cameraData = new JsonArray();
        this.entityData = new JsonObject();
        this.morphData = new JsonObject();

        this.registeredTrackingPackets.forEach((key, value) ->
        {
            value.reset(); //let the morph know, to delete this tracker
        });

        this.registeredTrackingPackets.clear(); //avoid memory leak
        this.entityNameRemaps.clear();
        this.entities.clear();

        if (!this.relativeOrigin)
        {
            this.trackingInitialPos[0] = 0;
            this.trackingInitialPos[1] = 0;
            this.trackingInitialPos[2] = 0;
        }

        this.building = false;
        this.frame = 0;
        this.motionblurFrames = 0;
        this.heldframes = 0;
        this.runner = null;
        this.trackedCamera = false;
    }

    public boolean addTracker(TrackingPacket tracker)
    {
        if (!tracker.combiningMorphs)
        {
            this.registerTracker(tracker);
        }
        else
        {
            /* Sentinel: a never-tracked name can never satisfy the contiguity
             * check below (getFrame() - 1 == getFrame() - 100). */
            int endFrame = this.getFrame() - 100;

            /* if the tracker has been tracked already, check the end frame */
            if (this.registeredTrackingPackets.containsKey(tracker.name))
            {
                JsonArray frames = this.morphData.getAsJsonArray(tracker.name);

                if (frames.size() > 0)
                {
                    int startFrame = frames.get(0).getAsJsonObject().get("frame").getAsInt();

                    endFrame = startFrame + frames.size() - 1;
                }
            }

            if (this.getFrame() - 1 == endFrame)
            {
                tracker.trackingData = this.morphData.getAsJsonArray(tracker.name);
            }
            else
            {
                /* if it cant append the tracking data or if it was not yet tracked */
                this.registerTracker(tracker);
            }
        }

        return true;
    }

    private void registerTracker(TrackingPacket tracker)
    {
        tracker.name = this.checkDuplicateName(tracker.name, this.registeredTrackingPackets);

        this.morphData.add(tracker.name, tracker.trackingData);
        this.registeredTrackingPackets.put(tracker.name, tracker);
    }

    private String checkDuplicateName(String name, Map<String, ?> map)
    {
        int counter = 0;

        while (map.containsKey(name + ((counter == 0) ? "" : "." + counter)))
        {
            counter++;
        }

        return name + ((counter == 0) ? "" : "." + counter);
    }

    public void start(PositionSource runner)
    {
        if (this.building)
        {
            return;
        }

        CaptureInfo captured = captureInfo == null ? null : captureInfo.get();

        this.info = captured == null ? CaptureInfo.DEFAULT : captured;

        this.wrapper.add("information", this.getHeaderInformation());

        this.wrapper.add("camera_tracking", this.cameraData);

        this.wrapper.add("entity_tracking", this.entityData);

        this.wrapper.add("morph_tracking", this.morphData);

        this.runner = runner;
        this.building = true;
        this.motionblurFrames = this.info.motionBlurFrames;
    }

    public boolean skipFrame()
    {
        int motionblur = (int) this.motionblurFrames;

        boolean ignoreMotionblurFrame = motionblur <= 0 || this.frame % motionblur != 0;

        return !this.building || this.heldframes < this.info.heldFrames || ignoreMotionblurFrame;
    }

    public void frameEnd()
    {
        if (!this.building)
        {
            return;
        }

        this.addEntitiesData(partialTicks.get());

        this.frame = (this.heldframes >= this.info.heldFrames) ? this.frame + 1 : this.frame;
    }

    private void updateHeldFrames()
    {
        int minemaHF = this.info.heldFrames;

        this.heldframes = (this.heldframes < minemaHF) ? this.heldframes + 1 : 1;
    }

    public JsonObject getHeaderInformation()
    {
        JsonObject information = new JsonObject();
        JsonArray resolution = new JsonArray();

        resolution.add(this.info.width);
        resolution.add(this.info.height);

        information.add("fps", new JsonPrimitive(this.info.fps));

        information.add("motionblur_fps", new JsonPrimitive(this.info.fps));

        information.add("dynamic_fov", new JsonPrimitive(false));
        information.add("resolution", resolution);
        information.add("held_frames", new JsonPrimitive(this.info.heldFrames));
        information.add("required_import_version", new JsonPrimitive(REQUIRED_IMPORT_VERSION));

        return information;
    }

    public void track(TrackingPacket tracker)
    {
        if (tracker == null || this.skipFrame())
        {
            return;
        }

        /* only track morph if the camera was tracked first */
        if (!this.trackedCamera)
        {
            return;
        }

        MatrixUtils.Transformation transformation = currentTransformation;

        if (transformation == null)
        {
            return;
        }

        Vector3d pos = new Vector3d();
        Vector3d scale = new Vector3d();

        pos.x = transformation.translation.m03;
        pos.y = transformation.translation.m13;
        pos.z = transformation.translation.m23;

        scale.x = transformation.scale.m00;
        scale.y = transformation.scale.m11;
        scale.z = transformation.scale.m22;

        JsonObject frame = new JsonObject();
        JsonArray positionData = new JsonArray();
        JsonArray rotationData = new JsonArray();
        JsonArray scaleData = new JsonArray();

        /* position data */
        positionData.add(pos.x - this.trackingInitialPos[0]);
        positionData.add(pos.y - this.trackingInitialPos[1]);
        positionData.add(pos.z - this.trackingInitialPos[2]);

        /* rotation matrix data */
        JsonArray jsonRotX = new JsonArray();
        jsonRotX.add((double) transformation.rotation.m00);
        jsonRotX.add((double) transformation.rotation.m01);
        jsonRotX.add((double) transformation.rotation.m02);

        JsonArray jsonRotY = new JsonArray();
        jsonRotY.add((double) transformation.rotation.m10);
        jsonRotY.add((double) transformation.rotation.m11);
        jsonRotY.add((double) transformation.rotation.m12);

        JsonArray jsonRotZ = new JsonArray();
        jsonRotZ.add((double) transformation.rotation.m20);
        jsonRotZ.add((double) transformation.rotation.m21);
        jsonRotZ.add((double) transformation.rotation.m22);

        rotationData.add(jsonRotX);
        rotationData.add(jsonRotY);
        rotationData.add(jsonRotZ);

        /* scale data */
        scaleData.add(scale.x);
        scaleData.add(scale.y);
        scaleData.add(scale.z);

        if (tracker.trackingData.size() == 0)
        {
            frame.addProperty("frame", this.getFrame());
        }

        frame.add("position", positionData);
        frame.add("rotation", rotationData);
        frame.add("scale", scaleData);

        tracker.trackingData.add(frame);
    }

    private void addEntitiesData(float partialTick)
    {
        if (this.skipFrame())
        {
            return;
        }

        /* update entities */
        this.tryFindingEntity();

        for (TrackedEntity entity : this.entities)
        {
            JsonArray frameArray = this.addEntityTracker(entity);

            double x = Interpolations.lerp(entity.lastTickX, entity.x, partialTick);
            double y = Interpolations.lerp(entity.lastTickY, entity.y, partialTick);
            double z = Interpolations.lerp(entity.lastTickZ, entity.z, partialTick);

            JsonObject frame = new JsonObject();
            JsonArray positionData = new JsonArray();
            JsonArray angleData = new JsonArray();

            positionData.add(x - this.trackingInitialPos[0]);
            positionData.add(y - this.trackingInitialPos[1]);
            positionData.add(z - this.trackingInitialPos[2]);

            if (frameArray.size() == 0)
            {
                frame.addProperty("frame", this.getFrame());
            }

            frame.add("position", positionData);

            if (entity.living)
            {
                double bodyYaw = entity.prevBodyYaw + (entity.bodyYaw - entity.prevBodyYaw) * partialTick;

                angleData.add(0);
                angleData.add(bodyYaw);
                angleData.add(0);
                frame.add("body_rotation", angleData);
            }

            frameArray.add(frame);
        }
    }

    private JsonArray addEntityTracker(TrackedEntity entity)
    {
        String name = this.entityNameRemaps.inverse().get(entity.uuid);
        JsonArray frameArray;

        if (name != null)
        {
            frameArray = this.entityData.getAsJsonArray(name);
        }
        else
        {
            /* The entity has not been tracked yet */

            name = this.checkDuplicateName(entity.name, this.entityNameRemaps);
            frameArray = new JsonArray();

            /* add the entity to the json structure and to the name remaps */
            this.entityData.add(name, frameArray);
            this.entityNameRemaps.put(name, entity.uuid);
        }

        return frameArray;
    }

    public void addCameraFrame()
    {
        if (!this.building)
        {
            return;
        }

        this.updateHeldFrames();

        if (this.skipFrame())
        {
            return;
        }

        Vector3d pos = cameraPosition == null ? null : cameraPosition.get();

        if (pos == null || this.runner == null)
        {
            return;
        }

        this.trackedCamera = true;

        if (this.frame == 0)
        {
            if (!this.relativeOrigin)
            {
                this.trackingInitialPos[0] = pos.x;
                this.trackingInitialPos[1] = pos.y;
                this.trackingInitialPos[2] = pos.z;
            }
        }

        JsonObject frame = new JsonObject();
        JsonArray positionData = new JsonArray();
        JsonArray angleData = new JsonArray();

        positionData.add(pos.x - this.trackingInitialPos[0]);
        positionData.add(pos.y - this.trackingInitialPos[1]);
        positionData.add(pos.z - this.trackingInitialPos[2]);

        Position position = this.runner.getPosition();

        angleData.add(position.angle.fov);
        angleData.add(position.angle.roll);
        angleData.add(position.angle.yaw);
        angleData.add(position.angle.pitch);

        frame.add("position", positionData);
        frame.add("angle", angleData);

        this.cameraData.add(frame);
    }

    public void exportTrackingData(String filename)
    {
        Path dir = exportDir == null ? null : exportDir.get();

        if (dir == null)
        {
            Aperture.LOGGER.warn("No tracking export directory configured; dropping " + filename);

            return;
        }

        try
        {
            Files.createDirectories(dir);

            BufferedWriter file = Files.newBufferedWriter(dir.resolve(filename), StandardCharsets.UTF_8);

            file.write(this.wrapper.toString());
            file.close();

            Aperture.LOGGER.info("Successfully created the tracking data file.");
        }
        catch (IOException e)
        {
            Aperture.LOGGER.error("An error occurred during writing the tracking data file.", e);
        }
    }

    public void tryFindingEntity()
    {
        this.entities.clear();

        if (this.selector == null || this.selector.isEmpty())
        {
            return;
        }

        /* Dedupe by UUID across tokens, insertion-ordered. */
        Map<String, TrackedEntity> found = new LinkedHashMap<String, TrackedEntity>();

        for (String token : parseSelectors(this.selector))
        {
            try
            {
                Collection<TrackedEntity> matched = entitySource.find(token);

                if (matched != null)
                {
                    for (TrackedEntity entity : matched)
                    {
                        if (entity != null)
                        {
                            found.putIfAbsent(entity.uuid, entity);
                        }
                    }
                }
            }
            catch (Exception e)
            {
            }
        }

        this.entities.addAll(found.values());
    }

    public static List<String> parseSelectors(String selector)
    {
        List<String> tokens = new ArrayList<String>();

        if (selector == null || selector.isEmpty())
        {
            return tokens;
        }

        for (String token : selector.split(" - "))
        {
            tokens.add(token.contains("@") ? token : "@e[name=" + token + "]");
        }

        return tokens;
    }

    public static Vector3d legacyCameraPosition(Matrix4d modelview, double renderX, double renderY, double renderZ)
    {
        Matrix4d translation = new Matrix4d();
        Matrix4d work = new Matrix4d(modelview);

        translation.setIdentity();
        translation.setTranslation(new Vector3d(-renderX, -renderY, -renderZ));

        work.mul(translation);
        work.invert();

        return new Vector3d(work.m03, work.m13, work.m23);
    }

    public static class TrackingPacket
    {
        private String name;
        private JsonArray trackingData = new JsonArray();
        private boolean reset = false;
        private boolean combiningMorphs;

        public TrackingPacket(String name, boolean combiningMorphs)
        {
            this.name = name;
            this.combiningMorphs = combiningMorphs;
        }

        public boolean isReset()
        {
            return this.reset;
        }

        public String getName()
        {
            return this.name;
        }

        public boolean isCombiningMorphs()
        {
            return this.combiningMorphs;
        }

        /** Frames captured so far (test/inspection helper). */
        public int size()
        {
            return this.trackingData.size();
        }

        private void reset()
        {
            this.trackingData = new JsonArray();
            this.reset = true; //morph should check for this value to delete the packet
        }
    }
}
