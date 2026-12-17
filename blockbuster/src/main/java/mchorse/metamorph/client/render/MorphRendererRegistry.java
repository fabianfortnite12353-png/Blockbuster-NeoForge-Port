package mchorse.metamorph.client.render;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

public final class MorphRendererRegistry
{
    /** Explicit registrations, keyed by the exact morph class. */
    private static final Map<Class<? extends AbstractMorph>, IMorphRenderer<?>> RENDERERS =
        new HashMap<Class<? extends AbstractMorph>, IMorphRenderer<?>>();

    /** Resolved (walked) answers per concrete morph class; may hold nulls. */
    private static final Map<Class<?>, IMorphRenderer<?>> RESOLVED = new HashMap<Class<?>, IMorphRenderer<?>>();

    private MorphRendererRegistry()
    {}

    public static <T extends AbstractMorph> void register(Class<T> morphClass, IMorphRenderer<? super T> renderer)
    {
        RENDERERS.put(morphClass, renderer);

        /* A later registration for a superclass must invalidate answers that
         * were walked past it. */
        RESOLVED.clear();
    }

    @SuppressWarnings("unchecked")
    public static <T extends AbstractMorph> IMorphRenderer<T> get(T morph)
    {
        if (morph == null)
        {
            return null;
        }

        Class<?> key = morph.getClass();

        if (RESOLVED.containsKey(key))
        {
            return (IMorphRenderer<T>) RESOLVED.get(key);
        }

        IMorphRenderer<?> renderer = null;

        for (Class<?> c = key; c != null && AbstractMorph.class.isAssignableFrom(c); c = c.getSuperclass())
        {
            renderer = RENDERERS.get(c);

            if (renderer != null)
            {
                break;
            }
        }

        RESOLVED.put(key, renderer);

        return (IMorphRenderer<T>) renderer;
    }

    /** Test/reload hook: forget every registration. */
    public static void clear()
    {
        RENDERERS.clear();
        RESOLVED.clear();
    }

    public static void install()
    {
        AbstractMorph.renderDispatcher = new Dispatcher();
    }

    /** Routes {@code AbstractMorph}'s two render methods into the registry. */
    public static class Dispatcher implements AbstractMorph.IRenderDispatcher
    {
        @Override
        public void render(AbstractMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks)
        {
            IMorphRenderer<AbstractMorph> renderer = get(morph);
            MorphRenderContext context = MorphRenderContext.current();

            if (renderer != null && context != null)
            {
                renderer.render(morph, entity, x, y, z, entityYaw, partialTicks, context);
            }
        }

        @Override
        public void renderOnScreen(AbstractMorph morph, Player player, int x, int y, float scale, float alpha)
        {
            IMorphRenderer<AbstractMorph> renderer = get(morph);

            if (renderer == null)
            {
                return;
            }

            Lighting.setupForFlatItems();

            try
            {
                renderer.renderOnScreen(morph, player, x, y, scale, alpha);
            }
            finally
            {
                /* Back to the ambient GUI state GameRenderer armed, so the rest
                 * of the screen's item/icon draws are untouched. */
                Lighting.setupFor3DItems();

                resetGuiDepth();
            }
        }

        private static void resetGuiDepth()
        {
            GuiGraphics context = GuiDraw.getDrawContext();

            if (context == null)
            {
                return;
            }

            /* The preview has to be rasterized before its depth is discarded;
             * geometry still sitting in the buffer would flush afterwards and
             * write the depth straight back. */
            context.flush();

            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        }

        @Override
        public boolean renderHand(AbstractMorph morph, Player player, InteractionHand hand)
        {
            IMorphRenderer<AbstractMorph> renderer = get(morph);

            if (renderer == null || MorphRenderContext.current() == null)
            {
                return morph.claimsHandByDefault();
            }

            return renderer.renderHand(morph, player, hand);
        }
    }
}
