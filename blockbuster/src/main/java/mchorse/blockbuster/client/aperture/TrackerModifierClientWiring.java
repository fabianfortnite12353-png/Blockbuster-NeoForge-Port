package mchorse.blockbuster.client.aperture;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import org.joml.Matrix4f;

import mchorse.aperture.camera.ModifierRegistry;
import mchorse.aperture.client.gui.GuiModifiersManager;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.BlockbusterClient;
import mchorse.blockbuster.aperture.CameraHandler;
import mchorse.blockbuster.aperture.TrackerModifierWiring;
import mchorse.blockbuster.aperture.camera.modifiers.TrackerModifier;
import mchorse.blockbuster.aperture.gui.panels.modifiers.GuiTrackerModifierPanel;
import mchorse.blockbuster.client.gui.dashboard.GuiBlockbusterPanels;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.scene.Replay;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.blockbuster_pack.client.render.TrackerMorphRenderer;
import mchorse.blockbuster_pack.trackers.ApertureCamera;
import mchorse.mclib.client.render.RenderingUtilsClient;
import mchorse.mclib.utils.Color;
import mchorse.metamorph.bodypart.BodyPartRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class TrackerModifierClientWiring
{
    public static final Color TRACKER_COLOR = new Color(0.5F, 0.5F, 0.5F);

    public static final String TRACKER_TITLE = "blockbuster.gui.aperture.modifiers.tracker";

    private TrackerModifierClientWiring()
    {}

    public static void install()
    {
        /* The modifier must exist before its client info can be attached, and
         * the two must never be observable apart (see class javadoc). */
        TrackerModifierWiring.install();

        ModifierRegistry.registerClient(TrackerModifier.class, TRACKER_TITLE, TRACKER_COLOR);
        GuiModifiersManager.PANELS.put(TrackerModifier.class, GuiTrackerModifierPanel.class);

        TrackerModifier.actorQuery = TrackerModifierClientWiring::queryActor;
        TrackerModifier.capturePass = TrackerModifierClientWiring::capturePass;
        ApertureCamera.captureHook = TrackerModifierClientWiring::capture;
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static List<Entity> queryActor(String selector)
    {
        if (CameraHandler.get() == null)
        {
            return null;
        }

        Minecraft mc = Minecraft.getInstance();
        GuiBlockbusterPanels panels = BlockbusterClient.panels;

        if (mc == null || mc.level == null || panels == null || panels.scenePanel == null)
        {
            return null;
        }

        List<Replay> sceneReplays = panels.scenePanel.getReplays();

        if (sceneReplays == null)
        {
            return null;
        }

        List<String> replays = new ArrayList<String>();

        for (Replay replay : sceneReplays)
        {
            replays.add(replay.id);
        }

        List<Entity> entities = new ArrayList<Entity>();

        for (Entity entity : mc.level.entitiesForRendering())
        {
            if (!(entity instanceof LivingEntity actor) || !actor.isAlive())
            {
                continue;
            }

            RecordPlayer player = EntityUtils.getRecordPlayer(actor);

            if (player == null || player.record == null || !replays.contains(player.record.filename))
            {
                continue;
            }

            if (TrackerModifier.checkTracker(mchorse.metamorph.api.EntityUtils.getMorph(actor), selector))
            {
                entities.add(actor);
            }
        }

        return entities.isEmpty() ? null : entities;
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    /** One-shot latch so a capture pass that throws cannot spam the log. */
    private static boolean reportedCaptureFailure;

    public static void capturePass(Entity entity, float partialTick)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || entity == null || ApertureCamera.capturing)
        {
            return;
        }

        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        @SuppressWarnings("rawtypes")
        EntityRenderer renderer = dispatcher == null ? null : dispatcher.getRenderer(entity);

        if (renderer == null)
        {
            return;
        }

        Vec3 offset = renderer.getRenderOffset(entity, partialTick);
        double x = Mth.lerp((double) partialTick, entity.xOld, entity.getX()) + offset.x;
        double y = Mth.lerp((double) partialTick, entity.yOld, entity.getY()) + offset.y;
        double z = Mth.lerp((double) partialTick, entity.zOld, entity.getZ()) + offset.z;
        float yaw = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());

        PoseStack matrices = new PoseStack();

        matrices.translate(x, y, z);

        ApertureCamera.capturing = true;

        try
        {
            renderer.render(entity, yaw, partialTick, matrices, BodyPartRenderer.DISCARD, MorphRenderContext.FULL_BRIGHT);
        }
        catch (Exception e)
        {
            if (!reportedCaptureFailure)
            {
                reportedCaptureFailure = true;

                Blockbuster.LOGGER.error("Tracker capture pass failed for " + entity, e);
            }
        }
        finally
        {
            ApertureCamera.capturing = false;
        }
    }

    public static void capture(javax.vecmath.Matrix4f buffer)
    {
        PoseStack matrices = TrackerMorphRenderer.currentMatrices();

        if (matrices == null || !ApertureCamera.capturing)
        {
            buffer.setIdentity();

            return;
        }

        buffer.set(RenderingUtilsClient.toVecmath(worldMatrix(matrices.last().pose())));
    }

    public static Matrix4f worldMatrix(Matrix4f modelView)
    {
        Matrix4f world = new Matrix4f(modelView);

        world.translate(ApertureCamera.offsetPos.x, ApertureCamera.offsetPos.y, ApertureCamera.offsetPos.z);
        world.rotateY((float) Math.toRadians(-ApertureCamera.offsetRot.y));
        world.rotateX((float) Math.toRadians(ApertureCamera.offsetRot.x));
        world.rotateZ((float) Math.toRadians(ApertureCamera.offsetRot.z));

        return world;
    }
}
