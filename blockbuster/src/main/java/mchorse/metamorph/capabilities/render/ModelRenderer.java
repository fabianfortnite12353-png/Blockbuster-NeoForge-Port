package mchorse.metamorph.capabilities.render;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.EntityModelHandler;
import mchorse.metamorph.client.render.MorphRenderPipeline;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;

public class ModelRenderer
{
    public static long selectorsUpdate = System.currentTimeMillis();

    public EntitySelector selector;
    public AbstractMorph morph;
    public long lastUpdate = -1;

    private int timer;
    private float lastW = -1;
    private float lastH = -1;

    public void update(LivingEntity target)
    {
        if (this.lastUpdate < selectorsUpdate || this.isNotMatchedAnymore(target))
        {
            this.lastUpdate = selectorsUpdate;

            this.updateSelector(target);
        }

        if (this.selector != null && this.morph != null)
        {
            this.morph.update(target);
        }
    }

    private boolean isNotMatchedAnymore(LivingEntity target)
    {
        this.timer += 1;

        if (this.timer > 10)
        {
            this.timer = 0;

            if (this.selector == null)
            {
                return true;
            }

            return !this.selector.matches(target);
        }

        return false;
    }

    public void updateSelector(LivingEntity target)
    {
        this.selector = null;
        this.morph = null;

        for (EntitySelector selector : EntityModelHandler.selectors)
        {
            if (selector.matches(target))
            {
                this.selector = selector;
                this.morph = MorphManager.INSTANCE.morphFromNBT(this.selector.morph);

                if (this.lastW < 0)
                {
                    this.lastW = target.getBbWidth();
                    this.lastH = target.getBbHeight();
                }

                return;
            }
        }

        if (this.selector == null && this.lastW > 0 && this.lastH > 0)
        {
            this.lastW = -1;
            this.lastH = -1;
        }
    }

    public boolean canRender()
    {
        return this.selector != null;
    }

    public boolean render(LivingEntity entity, double x, double y, double z,
        PoseStack matrices, MultiBufferSource consumers, int light, float partialTicks)
    {
        if (this.selector == null || this.morph == null)
        {
            return false;
        }

        return MorphRenderPipeline.drawEntity(this.morph, entity, matrices, consumers, light, partialTicks);
    }
}
