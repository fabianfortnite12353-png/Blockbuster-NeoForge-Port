package mchorse.blockbuster.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.client.particles.emitter.BedrockEmitter;
import mchorse.blockbuster.client.render.IRenderLast;
import mchorse.blockbuster.client.render.RenderLastSort;
import mchorse.blockbuster.client.render.RenderLastSweep;
import mchorse.blockbuster.client.textures.GifTexture;
import mchorse.blockbuster.client.video.ChromaSky;
import mchorse.blockbuster.client.video.ShaderPackVideoCompat;
import mchorse.blockbuster.common.entity.EntityActor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class RenderingHandler
{
    /**
     * Bedrock particle emitters
     */
    private static final List<BedrockEmitter> emitters = new ArrayList<BedrockEmitter>();
    private static final List<BedrockEmitter> emittersAdd = new ArrayList<BedrockEmitter>();
    private static boolean emitterIsIterating;

    public static void addEmitter(BedrockEmitter emitter, LivingEntity target)
    {
        if (!emitter.added)
        {
            if (emitterIsIterating)
            {
                emittersAdd.add(emitter);
            }
            else
            {
                emitters.add(emitter);
            }

            emitter.added = true;
            emitter.setTarget(target);
        }
    }

    private static void addEmitters()
    {
        if (!emittersAdd.isEmpty())
        {
            emitters.addAll(emittersAdd);
            emittersAdd.clear();
        }
    }

    public static void updateEmitters()
    {
        List<BedrockEmitter> emittersRemove = new ArrayList<>();

        emitterIsIterating = true;

        for (BedrockEmitter emitter : emitters)
        {
            emitter.update();

            if (emitter.isFinished())
            {
                emittersRemove.add(emitter);

                emitter.added = false;
            }
        }

        if (!emittersRemove.isEmpty())
        {
            emitters.removeAll(emittersRemove);
        }

        addEmitters();

        emitterIsIterating = false;
    }

    public static void resetEmitters()
    {
        emitters.clear();
    }

    private static boolean wasPaused;

    public static void updateAudioPause(boolean isPaused)
    {
        if (wasPaused != isPaused)
        {
            if (ClientProxy.audio != null)
            {
                ClientProxy.audio.pause(isPaused);
            }

            wasPaused = isPaused;
        }
    }

    public static boolean isGamePaused()
    {
        return wasPaused;
    }

    public static void resetGamePauseEdge()
    {
        wasPaused = false;
    }

    public static List<BedrockEmitter> getEmitters()
    {
        return emitters;
    }

    private static final List<IRenderLast> renderLasts = new ArrayList<IRenderLast>();

    private static final List<EntityActor> renderedEntityActors = new ArrayList<EntityActor>();

    private static boolean isRenderingLast;

    public static RenderLastDrawer renderLastDrawer = InertRenderLastDrawer.INSTANCE;

    public static Supplier<List<EntityActor>> aliveActorSupplier;

    /** Set once so a broken drawer logs a single line, not one per frame. */
    private static boolean loggedRenderLastFailure;

    public static boolean addRenderLast(IRenderLast renderLast)
    {
        /* only add a render last object when the renderLasts List is not iterated */
        if (!isRenderingLast)
        {
            renderLasts.add(renderLast);

            return true;
        }

        return false;
    }

    public static boolean deferRenderLast(boolean wantsRenderLast, IRenderLast item)
    {
        return wantsRenderLast && addRenderLast(item);
    }

    public static boolean isRenderingLast()
    {
        return isRenderingLast;
    }

    public static void addRenderedEntity(EntityActor actor)
    {
        if (actor != null)
        {
            renderedEntityActors.add(actor);
        }
    }

    /** The pending tail-pass queue (tests + the sweep's overlap check). */
    public static List<IRenderLast> getRenderLasts()
    {
        return renderLasts;
    }

    /** The actors the normal pass drew this frame (tests + the sweep). */
    public static List<EntityActor> getRenderedEntityActors()
    {
        return renderedEntityActors;
    }

    public static void resetRenderLast()
    {
        renderLasts.clear();
        renderedEntityActors.clear();
        isRenderingLast = false;
        loggedRenderLastFailure = false;
    }

    public static void drawRenderLast(PoseStack matrices, MultiBufferSource consumers, double originX, double originY, double originZ, float tickDelta)
    {
        try
        {
            if (Blockbuster.actorAlwaysRender.get() && aliveActorSupplier != null)
            {
                renderLasts.addAll(RenderLastSweep.missing(aliveActorSupplier.get(), renderedEntityActors, renderLasts));
            }

            RenderLastSort.sort(renderLasts, tickDelta, originX, originY, originZ);

            isRenderingLast = true;

            for (int i = 0; i < renderLasts.size(); i++)
            {
                IRenderLast item = renderLasts.get(i);

                matrices.pushPose();

                try
                {
                    renderLastDrawer.draw(item, matrices, consumers, originX, originY, originZ, tickDelta);
                }
                catch (Exception e)
                {
                    if (!loggedRenderLastFailure)
                    {
                        loggedRenderLastFailure = true;

                        Blockbuster.LOGGER.error("Blockbuster: a render-last object failed to draw; skipping it for the rest of this session's logging", e);
                    }
                }
                finally
                {
                    matrices.popPose();
                }
            }
        }
        finally
        {
            isRenderingLast = false;

            renderLasts.clear();
            renderedEntityActors.clear();
        }
    }

    public interface RenderLastDrawer
    {
        void draw(IRenderLast item, PoseStack matrices, MultiBufferSource consumers, double originX, double originY, double originZ, float tickDelta);
    }

    /** Draws nothing, totally. The default until {@code RenderLastPass.install()}. */
    public static final class InertRenderLastDrawer implements RenderLastDrawer
    {
        public static final InertRenderLastDrawer INSTANCE = new InertRenderLastDrawer();

        private InertRenderLastDrawer()
        {}

        @Override
        public void draw(IRenderLast item, PoseStack matrices, MultiBufferSource consumers, double originX, double originY, double originZ, float tickDelta)
        {}
    }

    private static Entity lastItemHolder;

    public static ItemDisplayContext itemTransformType;

    public static void setLastItemHolder(Entity entity)
    {
        if (lastItemHolder == null)
        {
            lastItemHolder = entity;
        }
    }

    public static void resetLastItemHolder(Entity entity)
    {
        if (lastItemHolder == entity)
        {
            lastItemHolder = null;
        }
    }

    public static Entity getLastItemHolder()
    {
        return lastItemHolder;
    }

    public static void setTSRTTransform(ItemDisplayContext type)
    {
        itemTransformType = type;
    }

    public static void renderParticles(float partialTicks)
    {
        if (!emitters.isEmpty())
        {
            if (Blockbuster.snowstormDepthSorting.get())
            {
                emitters.sort((a, b) ->
                {
                    double ad = a.getDistanceSq();
                    double bd = b.getDistanceSq();

                    if (ad < bd)
                    {
                        return 1;
                    }
                    else if (ad > bd)
                    {
                        return -1;
                    }

                    return 0;
                });
            }

            emitterIsIterating = true;

            for (BedrockEmitter emitter : emitters)
            {
                emitter.render(partialTicks);
                emitter.running = emitter.sanityTicks < 2;
            }

            addEmitters();

            emitterIsIterating = false;
        }
    }

    public static void renderLitParticles(float partialTicks)
    {}

    private static final ChromaSky.Gl CHROMA_GL = new ChromaSky.Gl()
    {
        @Override
        public void clearColor(float r, float g, float b, float a)
        {
            RenderSystem.clearColor(r, g, b, a);
        }

        @Override
        public void clearColorBuffer()
        {
            RenderSystem.clear(org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX);
        }

        @Override
        public void setShaderFogColor(float r, float g, float b, float a)
        {
            RenderSystem.setShaderFogColor(r, g, b, a);
        }
    };

    public static boolean isGreenSky()
    {
        if (!Blockbuster.chromaSky.get())
        {
            return false;
        }

        return ShaderPackVideoCompat.isChromaSkyAvailable();
    }

    public static void renderGreenSky()
    {
        ChromaSky.render(CHROMA_GL, Blockbuster.chromaSkyColor.get());
    }

    public static void onPreRenderEntity(Entity entity)
    {
        GifTexture.entityTick = entity.tickCount;
    }

    public static void onPostRenderEntity()
    {
        GifTexture.entityTick = -1;
    }
}
