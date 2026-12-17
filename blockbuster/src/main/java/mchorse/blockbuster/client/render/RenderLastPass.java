package mchorse.blockbuster.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;

import mchorse.blockbuster.client.RenderingHandler;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.mclib.utils.OptifineHelper;
import mchorse.blockbuster.fabric.WorldRenderContext;
import mchorse.blockbuster.fabric.WorldRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class RenderLastPass
{
    private static boolean installed;

    private RenderLastPass()
    {}

    public static synchronized void install()
    {
        RenderingHandler.renderLastDrawer = RenderLastPass::draw;
        RenderingHandler.aliveActorSupplier = RenderLastPass::aliveActors;

        if (installed)
        {
            return;
        }

        installed = true;

        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(RenderLastPass::onBeforeDebugRender);
    }

    /** Whether {@link #install()} has run (registration pin). */
    public static boolean isInstalled()
    {
        return installed;
    }

    public static void onBeforeDebugRender(WorldRenderContext context)
    {
        Camera camera = context.camera();
        Vec3 origin = camera == null ? Vec3.ZERO : camera.getPosition();

        RenderingHandler.drawRenderLast(context.matrixStack(), context.consumers(),
            origin.x, origin.y, origin.z, context.tickDelta());
    }

    public static void draw(IRenderLast item, PoseStack matrices, MultiBufferSource consumers, double originX, double originY, double originZ, float tickDelta)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || consumers == null || matrices == null)
        {
            return;
        }

        if (item instanceof EntityActor actor)
        {
            OptifineHelper.nextEntity(actor);

            drawEntity(mc, actor, matrices, consumers, originX, originY, originZ, tickDelta);
        }
        else if (item instanceof TileEntityModel te)
        {
            OptifineHelper.nextBlockEntity(te);

            drawBlockEntity(mc, te, matrices, consumers, originX, originY, originZ, tickDelta);
        }
    }

    private static void drawEntity(Minecraft mc, EntityActor actor, PoseStack matrices, MultiBufferSource consumers, double originX, double originY, double originZ, float tickDelta)
    {
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();

        double x = Mth.lerp((double) tickDelta, actor.xOld, actor.getX());
        double y = Mth.lerp((double) tickDelta, actor.yOld, actor.getY());
        double z = Mth.lerp((double) tickDelta, actor.zOld, actor.getZ());
        float yaw = Mth.lerp(tickDelta, actor.yRotO, actor.getYRot());

        dispatcher.render(actor, x - originX, y - originY, z - originZ, yaw, tickDelta,
            matrices, consumers, dispatcher.getPackedLightCoords(actor, tickDelta));
    }

    private static void drawBlockEntity(Minecraft mc, TileEntityModel te, PoseStack matrices, MultiBufferSource consumers, double originX, double originY, double originZ, float tickDelta)
    {
        BlockPos pos = te.getBlockPos();

        matrices.translate(pos.getX() - originX, pos.getY() - originY, pos.getZ() - originZ);

        mc.getBlockEntityRenderDispatcher().render(te, tickDelta, matrices, consumers);
    }

    private static List<EntityActor> aliveActors()
    {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel world = mc == null ? null : mc.level;

        List<EntityActor> actors = new ArrayList<EntityActor>();

        if (world == null)
        {
            return actors;
        }

        for (Entity entity : world.entitiesForRendering())
        {
            if (entity instanceof EntityActor actor && actor.isAlive())
            {
                actors.add(actor);
            }
        }

        return actors;
    }
}
