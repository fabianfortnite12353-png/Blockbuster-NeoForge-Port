package mchorse.metamorph.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.renderer.MultiBufferSource;

public final class MorphRenderContext
{
    public static final int FULL_BRIGHT = 0xf000f0;

    private static final Deque<MorphRenderContext> STACK = new ArrayDeque<MorphRenderContext>();

    public final PoseStack matrices;
    public final MultiBufferSource consumers;
    public final int light;
    public final int overlay;
    public final float partialTicks;

    public MorphRenderContext(PoseStack matrices, MultiBufferSource consumers, int light, int overlay, float partialTicks)
    {
        this.matrices = matrices;
        this.consumers = consumers;
        this.light = light;
        this.overlay = overlay;
        this.partialTicks = partialTicks;
    }

    /** The frame currently being drawn into, or null outside a render frame. */
    public static MorphRenderContext current()
    {
        return STACK.peek();
    }

    public static MorphRenderContext push(PoseStack matrices, MultiBufferSource consumers, int light, int overlay, float partialTicks)
    {
        MorphRenderContext context = new MorphRenderContext(matrices, consumers, light, overlay, partialTicks);

        STACK.push(context);

        return context;
    }

    public static void pop()
    {
        STACK.poll();
    }

    /** Current nesting depth (0 outside any frame). Test/diagnostic hook. */
    public static int depth()
    {
        return STACK.size();
    }

    public static void clear()
    {
        STACK.clear();
    }
}
