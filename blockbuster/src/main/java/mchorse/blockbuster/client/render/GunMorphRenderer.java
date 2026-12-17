package mchorse.blockbuster.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;

public final class GunMorphRenderer
{
    public static Drawer drawer;

    private GunMorphRenderer()
    {}

    @FunctionalInterface
    public interface Drawer
    {
        void draw(AbstractMorph morph, LivingEntity entity, PoseStack matrices, MultiBufferSource vertexConsumers, int light, float partialTicks);
    }

    public static void draw(AbstractMorph morph, LivingEntity entity, PoseStack matrices, MultiBufferSource vertexConsumers, int light, float partialTicks)
    {
        if (drawer != null && morph != null && entity != null)
        {
            drawer.draw(morph, entity, matrices, vertexConsumers, light, partialTicks);
        }
    }

    public static ScreenDrawer screenDrawer;

    @FunctionalInterface
    public interface ScreenDrawer
    {
        void draw(AbstractMorph morph, int x, int y, float scale, float alpha);
    }

    public static void drawOnScreen(AbstractMorph morph, int x, int y, float scale, float alpha)
    {
        if (screenDrawer != null && morph != null)
        {
            screenDrawer.draw(morph, x, y, scale, alpha);
        }
    }
}
