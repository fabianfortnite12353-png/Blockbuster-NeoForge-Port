package mchorse.blockbuster_pack.client.render;

import mchorse.blockbuster.client.render.GunMorphRenderer;
import mchorse.blockbuster.client.textures.TextureSizes;
import mchorse.blockbuster_pack.morphs.CustomMorph;
import mchorse.blockbuster_pack.morphs.ImageMorph;
import mchorse.blockbuster_pack.morphs.ParticleMorph;
import mchorse.blockbuster_pack.morphs.RecordMorph;
import mchorse.blockbuster_pack.morphs.SequencerMorph;
import mchorse.blockbuster_pack.morphs.SnowstormClient;
import mchorse.blockbuster_pack.morphs.SnowstormMorph;
import mchorse.blockbuster_pack.morphs.StructureMorph;
import mchorse.blockbuster_pack.morphs.TrackerMorph;
import mchorse.metamorph.client.MorphRenderUtils;
import mchorse.metamorph.client.render.MorphRenderPipeline;
import mchorse.metamorph.client.render.MorphRendererRegistry;
import net.minecraft.client.Minecraft;

public final class BlockbusterMorphRenderers
{
    private BlockbusterMorphRenderers()
    {}

    public static void register()
    {
        MorphRendererRegistry.register(CustomMorph.class, new CustomMorphRenderer());
        MorphRendererRegistry.register(SequencerMorph.class, new SequencerMorphRenderer());
        MorphRendererRegistry.register(RecordMorph.class, new RecordMorphRenderer());
        MorphRendererRegistry.register(TrackerMorph.class, new TrackerMorphRenderer());
        MorphRendererRegistry.register(ImageMorph.class, new ImageMorphRenderer());
        MorphRendererRegistry.register(StructureMorph.class, new StructureMorphRenderer());
        MorphRendererRegistry.register(ParticleMorph.class, new ParticleMorphRenderer());
        MorphRendererRegistry.register(SnowstormMorph.class, new SnowstormMorphRenderer());

        SnowstormClient.install();

        TextureSizes.install();

        GunMorphRenderer.drawer = MorphRenderPipeline::drawEntity;
        GunMorphRenderer.screenDrawer = (morph, x, y, scale, alpha) ->
            MorphRenderUtils.renderOnScreen(morph, Minecraft.getInstance().player, x, y, scale, alpha);
    }
}
