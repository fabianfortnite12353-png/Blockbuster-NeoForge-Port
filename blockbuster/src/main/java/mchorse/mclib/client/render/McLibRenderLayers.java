package mchorse.mclib.client.render;

import java.util.OptionalDouble;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.lwjgl.opengl.GL14;

public final class McLibRenderLayers extends RenderType
{
    public static final RenderStateShard.TransparencyStateShard KEYING_TRANSPARENCY = new RenderStateShard.TransparencyStateShard("blockbuster_keying_transparency", () ->
    {
        RenderSystem.enableBlend();
        RenderSystem.blendEquation(GL14.GL_FUNC_REVERSE_SUBTRACT);
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ZERO);
    }, () ->
    {
        RenderSystem.blendEquation(GL14.GL_FUNC_ADD);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    });

    private static final Function<ResourceLocation, RenderType> PICTURE = Util.memoize((ResourceLocation texture) ->
        RenderType.create("blockbuster_picture", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, true, true,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                .setCullState(RenderStateShard.CULL)
                .setLightmapState(RenderStateShard.LIGHTMAP)
                .setOverlayState(RenderStateShard.OVERLAY)
                .createCompositeState(true)));

    private static final Function<ResourceLocation, RenderType> PICTURE_KEYING = Util.memoize((ResourceLocation texture) ->
        RenderType.create("blockbuster_picture_keying", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, true, true,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(KEYING_TRANSPARENCY)
                .setCullState(RenderStateShard.CULL)
                .setLightmapState(RenderStateShard.LIGHTMAP)
                .setOverlayState(RenderStateShard.OVERLAY)
                .createCompositeState(true)));

    private static final Function<ResourceLocation, RenderType> PICTURE_NO_DEPTH = Util.memoize((ResourceLocation texture) ->
        RenderType.create("blockbuster_picture_no_depth", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, true, true,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
                .setCullState(RenderStateShard.CULL)
                .setLightmapState(RenderStateShard.LIGHTMAP)
                .setOverlayState(RenderStateShard.OVERLAY)
                .createCompositeState(true)));

    private static final Function<ResourceLocation, RenderType> EXTRUSION = Util.memoize((ResourceLocation texture) ->
        RenderType.create("blockbuster_extrusion", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, true, true,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                .setCullState(RenderStateShard.NO_CULL)
                .setLightmapState(RenderStateShard.LIGHTMAP)
                .setOverlayState(RenderStateShard.OVERLAY)
                .createCompositeState(true)));

    /** {@link #EXTRUSION} under {@code ImageMorph}'s subtractive keying blend. */
    private static final Function<ResourceLocation, RenderType> EXTRUSION_KEYING = Util.memoize((ResourceLocation texture) ->
        RenderType.create("blockbuster_extrusion_keying", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, true, true,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(KEYING_TRANSPARENCY)
                .setCullState(RenderStateShard.NO_CULL)
                .setLightmapState(RenderStateShard.LIGHTMAP)
                .setOverlayState(RenderStateShard.OVERLAY)
                .createCompositeState(true)));

    private static final Function<ResourceLocation, RenderType> MODEL_KEYING = Util.memoize((ResourceLocation texture) ->
        RenderType.create("blockbuster_model_keying", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, true,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(KEYING_TRANSPARENCY)
                .setCullState(RenderStateShard.NO_CULL)
                .setLightmapState(RenderStateShard.LIGHTMAP)
                .setOverlayState(RenderStateShard.OVERLAY)
                .createCompositeState(true)));

    private record LineKey(double width, boolean depth)
    {}

    private static final Function<LineKey, RenderType> LINES = Util.memoize((LineKey key) ->
        RenderType.create("blockbuster_lines", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.DEBUG_LINES, 256,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
                .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of(key.width())))
                .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                .setDepthTestState(key.depth() ? RenderStateShard.LEQUAL_DEPTH_TEST : RenderStateShard.NO_DEPTH_TEST)
                .setCullState(RenderStateShard.NO_CULL)
                .createCompositeState(false)));

    /** {@link #LINES} in {@code GL_LINE_STRIP} mode (the cone's edge fan). */
    private static final Function<LineKey, RenderType> LINE_STRIP = Util.memoize((LineKey key) ->
        RenderType.create("blockbuster_line_strip", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.DEBUG_LINE_STRIP, 256,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
                .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of(key.width())))
                .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                .setDepthTestState(key.depth() ? RenderStateShard.LEQUAL_DEPTH_TEST : RenderStateShard.NO_DEPTH_TEST)
                .setCullState(RenderStateShard.NO_CULL)
                .createCompositeState(false)));

    private McLibRenderLayers(String name, VertexFormat format, VertexFormat.Mode drawMode, int expectedBufferSize, boolean hasCrumbling, boolean translucent, Runnable startAction, Runnable endAction)
    {
        super(name, format, drawMode, expectedBufferSize, hasCrumbling, translucent, startAction, endAction);
    }

    public static RenderType lines(double width, boolean depth)
    {
        return LINES.apply(new LineKey(width, depth));
    }

    /** {@link #lines} in {@code GL_LINE_STRIP} mode. */
    public static RenderType lineStrip(double width, boolean depth)
    {
        return LINE_STRIP.apply(new LineKey(width, depth));
    }

    public static RenderType picture(ResourceLocation texture, boolean keying)
    {
        return keying ? PICTURE_KEYING.apply(texture) : PICTURE.apply(texture);
    }

    public static RenderType picture(ResourceLocation texture, boolean keying, boolean depth)
    {
        if (depth)
        {
            return picture(texture, keying);
        }

        return PICTURE_NO_DEPTH.apply(texture);
    }

    public static RenderType extrusion(ResourceLocation texture, boolean keying)
    {
        return keying ? EXTRUSION_KEYING.apply(texture) : EXTRUSION.apply(texture);
    }

    public static RenderType model(ResourceLocation texture, boolean keying)
    {
        return keying ? MODEL_KEYING.apply(texture) : RenderType.entityTranslucent(texture);
    }
}
