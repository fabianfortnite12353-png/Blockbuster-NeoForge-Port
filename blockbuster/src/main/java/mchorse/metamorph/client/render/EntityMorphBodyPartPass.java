package mchorse.metamorph.client.render;

import mchorse.metamorph.api.morphs.EntityMorph;
import mchorse.metamorph.mixin.client.LivingEntityRendererFeaturesAccessor;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class EntityMorphBodyPartPass implements IEntityMorphBodyPartPass
{
    private final Map<LivingEntityRenderer<?, ?>, LayerBodyPartFeature> features = new IdentityHashMap<LivingEntityRenderer<?, ?>, LayerBodyPartFeature>();

    private final Map<LivingEntityRenderer<?, ?>, Boolean> pending = new IdentityHashMap<LivingEntityRenderer<?, ?>, Boolean>();

    static boolean inPass;

    /**
     * Install the real pass into {@link EntityMorphRenderer}. Idempotent.
     */
    public static void install()
    {
        EntityMorphRenderer.bodyPartPass = new EntityMorphBodyPartPass();
    }

    @Override
    public Object arm(EntityRenderDispatcher dispatcher, LivingEntity dummy, EntityMorph morph)
    {
        if (!inPass && !this.pending.isEmpty())
        {
            this.drainPending();
        }

        if (dispatcher == null || dummy == null || morph == null || morph.parts.parts.isEmpty())
        {
            return null;
        }

        morph.parts.initBodyParts();

        EntityRenderer<?> renderer = dispatcher.getRenderer(dummy);

        if (!(renderer instanceof LivingEntityRenderer))
        {
            return null;
        }

        LayerBodyPartFeature feature = this.feature((LivingEntityRenderer<?, ?>) renderer);

        if (feature == null)
        {
            return null;
        }

        Armed armed = new Armed(feature, feature.morph);

        feature.morph = morph;

        return armed;
    }

    @Override
    public void disarm(Object armed)
    {
        if (armed instanceof Armed)
        {
            Armed state = (Armed) armed;

            state.feature.morph = state.previous;
        }
    }

    public LayerBodyPartFeature feature(LivingEntityRenderer<?, ?> renderer)
    {
        LayerBodyPartFeature feature = this.features.get(renderer);

        if (feature != null)
        {
            return feature;
        }

        if (inPass)
        {
            this.pending.put(renderer, Boolean.TRUE);

            return null;
        }

        return this.attach(renderer);
    }

    /** Attach the queued renderers, now that no feature list is being walked. */
    private void drainPending()
    {
        for (LivingEntityRenderer<?, ?> renderer : new ArrayList<LivingEntityRenderer<?, ?>>(this.pending.keySet()))
        {
            this.attach(renderer);
        }

        this.pending.clear();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private LayerBodyPartFeature attach(LivingEntityRenderer<?, ?> renderer)
    {
        List<RenderLayer<?, ?>> list = features(renderer);

        if (list == null)
        {
            return null;
        }

        LayerBodyPartFeature feature = new LayerBodyPartFeature((RenderLayerParent<LivingEntity, EntityModel<LivingEntity>>) (RenderLayerParent) renderer);

        ((List) list).add(feature);
        this.features.put(renderer, feature);

        return feature;
    }

    private static List<RenderLayer<?, ?>> features(LivingEntityRenderer<?, ?> renderer)
    {
        if (renderer instanceof LivingEntityRendererFeaturesAccessor)
        {
            return ((LivingEntityRendererFeaturesAccessor) renderer).metamorph$getFeatures();
        }

        return null;
    }

    /** What {@link #arm} hands to {@link #disarm}: the feature and what it held. */
    public static final class Armed
    {
        public final LayerBodyPartFeature feature;
        public final EntityMorph previous;

        public Armed(LayerBodyPartFeature feature, EntityMorph previous)
        {
            this.feature = feature;
            this.previous = previous;
        }
    }
}
