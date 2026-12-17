package mchorse.blockbuster.client.particles;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;

public enum BedrockMaterial
{
    OPAQUE("particles_opaque", 0.0F), ALPHA("particles_alpha", 0.1F), BLEND("particles_blend", 0.0F), ADDITIVE("particles_add", 0.0F);

    public final String id;

    public final float alphaCutoff;

    public static BedrockMaterial fromString(String material)
    {
        for (BedrockMaterial mat : values())
        {
            if (mat.id.equals(material))
            {
                return mat;
            }
        }

        return OPAQUE;
    }

    private BedrockMaterial(String id, float alphaCutoff)
    {
        this.id = id;
        this.alphaCutoff = alphaCutoff;
    }

    /**
     * The alpha-test cutoff this material draws with. See {@link #alphaCutoff}.
     */
    public float getAlphaCutoff()
    {
        return this.alphaCutoff;
    }

    public void beginGL()
    {
        switch (this)
        {
            case OPAQUE:
                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                RenderSystem.disableBlend();
                break;
            case ALPHA:
                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                RenderSystem.disableBlend();
                break;
            case BLEND:
                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                RenderSystem.enableBlend();
                break;
            case ADDITIVE:
                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
                RenderSystem.enableBlend();
                break;
        }
    }

    public void endGL()
    {
        switch (this)
        {
            case OPAQUE:
            case ALPHA:
            case BLEND:
            case ADDITIVE:
                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                RenderSystem.disableBlend();
                break;
        }
    }
}
