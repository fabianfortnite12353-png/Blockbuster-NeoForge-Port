package mchorse.blockbuster.client.render;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.gui.dashboard.panels.recording_editor.RecordTimelineColors;
import mchorse.blockbuster.common.OrientedBB;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.recording.data.Record;
import mchorse.mclib.client.render.RenderingUtilsClient;
import mchorse.mclib.utils.Color;
import mchorse.blockbuster.fabric.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import mchorse.blockbuster.fabric.WorldRenderContext;
import javax.vecmath.Vector3d;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class WorldDebugRenderer
{
    private static final Set<Record> recordsToRender = new LinkedHashSet<Record>();

    private static final Set<OrientedBB> obbsToRender = Collections.synchronizedSet(new LinkedHashSet<OrientedBB>());

    public static final int PATH_DELTA = 2;

    public static final double PATH_LINE_WIDTH = 2D;

    public static final double OBB_LINE_WIDTH = 3D;

    public static final double OBB_AXIS_LINE_WIDTH = 2D;

    public static final double OBB_AXIS_LENGTH = 4D;

    private static boolean installed;

    private WorldDebugRenderer()
    {}

    public static void install()
    {
        if (installed)
        {
            return;
        }

        installed = true;

        OrientedBB.debugSink = WorldDebugRenderer::addObb;

        WorldRenderEvents.AFTER_TRANSLUCENT.register(WorldDebugRenderer::onWorldRender);
    }

    /** Whether {@link #install()} has already run. */
    public static boolean isInstalled()
    {
        return installed;
    }

    public static void addRecord(Record record)
    {
        if (record != null)
        {
            recordsToRender.add(record);
        }
    }

    public static Set<Record> pendingRecords()
    {
        return Collections.unmodifiableSet(recordsToRender);
    }

    /** Drop the pending set without drawing (world unload, tests). */
    public static void clearRecords()
    {
        recordsToRender.clear();
    }

    public static void addObb(OrientedBB obb)
    {
        if (obb != null)
        {
            obbsToRender.add(obb);
        }
    }

    public static Set<OrientedBB> pendingObbs()
    {
        return Collections.unmodifiableSet(obbsToRender);
    }

    /** Drop the pending OBBs without drawing (world unload, tests). */
    public static void clearObbs()
    {
        obbsToRender.clear();
    }

    public static boolean shouldRenderObbs(boolean showDebugInfo, boolean obbsNonEmpty)
    {
        return showDebugInfo && obbsNonEmpty;
    }

    public static boolean shouldRenderPaths(boolean showDebugInfo, boolean recordsNonEmpty, boolean configOn)
    {
        return showDebugInfo && recordsNonEmpty && configOn;
    }

    public static boolean debugPathsEnabled()
    {
        return Blockbuster.recordRenderDebugPaths.get();
    }

    public static int pathColor(String filename)
    {
        Random random = new Random();

        random.setSeed(filename == null ? 0 : filename.hashCode());
        random.setSeed(random.nextLong());

        return RecordTimelineColors.hsvToRgb(random.nextFloat(), 1F, 1F);
    }

    public static List<Vector3d> buildPathVertices(Record record, int delta)
    {
        List<Vector3d> vertices = new ArrayList<Vector3d>();

        if (record == null || record.frames == null || delta < 1)
        {
            return vertices;
        }

        int length = record.frames.size();

        if (length < delta + 1)
        {
            return vertices;
        }

        for (int i = delta; i < length; i += delta)
        {
            Frame prev = record.frames.get(i - delta);
            Frame current = record.frames.get(i);

            if (prev == null || current == null)
            {
                continue;
            }

            vertices.add(new Vector3d(prev.x, prev.y + 1F, prev.z));
            vertices.add(new Vector3d(current.x, current.y + 1F, current.z));
        }

        return vertices;
    }

    public static void onWorldRender(WorldRenderContext context)
    {
        try
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc == null || context == null || context.camera() == null || context.matrixStack() == null)
            {
                return;
            }

            boolean showDebugInfo = mc.getDebugOverlay() != null && mc.getDebugOverlay().showDebugScreen();

            if (shouldRenderPaths(showDebugInfo, !recordsToRender.isEmpty(), debugPathsEnabled()))
            {
                renderPaths(mc, context);
            }

            if (shouldRenderObbs(showDebugInfo, !obbsToRender.isEmpty()))
            {
                renderObbs(mc, context);
            }
        }
        finally
        {
            recordsToRender.clear();
            obbsToRender.clear();
        }
    }

    private static void renderPaths(Minecraft mc, WorldRenderContext context)
    {
        MultiBufferSource consumers = context.consumers();

        if (consumers == null)
        {
            consumers = mc.renderBuffers().bufferSource();
        }

        PoseStack matrices = context.matrixStack();
        Vec3 camera = context.camera().getPosition();
        Color color = new Color();

        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);

        for (Record record : recordsToRender)
        {
            List<Vector3d> vertices = buildPathVertices(record, PATH_DELTA);

            if (vertices.isEmpty())
            {
                continue;
            }

            color.set(pathColor(record.filename), false);

            RenderingUtilsClient.renderLines(matrices, consumers, vertices, color, PATH_LINE_WIDTH, true);
        }

        matrices.popPose();

        if (consumers instanceof MultiBufferSource.BufferSource immediate)
        {
            immediate.endBatch();
        }
    }

    private static void renderObbs(Minecraft mc, WorldRenderContext context)
    {
        MultiBufferSource consumers = context.consumers();

        if (consumers == null)
        {
            consumers = mc.renderBuffers().bufferSource();
        }

        PoseStack matrices = context.matrixStack();
        Vec3 camera = context.camera().getPosition();
        Color color = new Color(1F, 1F, 1F, 1F);
        List<OrientedBB> pending;

        synchronized (obbsToRender)
        {
            pending = new ArrayList<OrientedBB>(obbsToRender);
        }

        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);

        for (OrientedBB obb : pending)
        {
            RenderingUtilsClient.renderLines(matrices, consumers, obb.wireframeVertices(), color, OBB_LINE_WIDTH, true);
            RenderingUtilsClient.renderLines(matrices, consumers, obb.axesVertices(OBB_AXIS_LENGTH), color, OBB_AXIS_LINE_WIDTH, false);
        }

        matrices.popPose();

        if (consumers instanceof MultiBufferSource.BufferSource immediate)
        {
            immediate.endBatch();
        }
    }
}
