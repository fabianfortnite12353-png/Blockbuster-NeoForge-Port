package mchorse.metamorph.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.utils.OptifineHelper;
import mchorse.metamorph.api.MorphSettings;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class MorphRenderUtils
{
    public static boolean isRenderingOnScreen = false;

    private MorphRenderUtils()
    {}

    public static boolean renderOnScreen(AbstractMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        if (morph == null || morph.errorRendering)
        {
            return false;
        }

        try
        {
            isRenderingOnScreen = true;
            morph.renderOnScreen(player, x, y, scale, alpha);

            return true;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            morph.errorRendering = true;
        }
        finally
        {
            isRenderingOnScreen = false;
            recoverSharedBuffer(morph);
        }

        return false;
    }

    public static boolean render(AbstractMorph morph, LivingEntity entity, double x, double y, double z, float yaw, float partialTicks)
    {
        if (morph == null || morph.errorRendering)
        {
            return false;
        }

        if (isFilteredByShadowPass(morph))
        {
            return false;
        }

        return renderDirect(morph, entity, x, y, z, yaw, partialTicks);
    }

    public static boolean renderDirect(AbstractMorph morph, LivingEntity entity, double x, double y, double z, float yaw, float partialTicks)
    {
        if (morph == null || morph.errorRendering)
        {
            return false;
        }

        try
        {
            morph.render(entity, x, y, z, yaw, partialTicks);

            return true;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            morph.errorRendering = true;
        }
        finally
        {
            recoverSharedBuffer(morph);
        }

        return false;
    }

    public static boolean isFilteredByShadowPass(AbstractMorph morph)
    {
        boolean optifineShadowPass = OptifineHelper.isOptifineShadowPass();
        boolean normalPass = !optifineShadowPass;

        MorphSettings settings = morph.getSettings();

        boolean drawsOnNormalPass = settings.shadowOption == 0 || settings.shadowOption == 1;
        boolean drawsOnOptifineShadows = settings.shadowOption == 0 || settings.shadowOption == 2;

        return !GuiModelRenderer.isRendering()
            && ((normalPass && !drawsOnNormalPass)
            || (optifineShadowPass && !drawsOnOptifineShadows));
    }

    public static void recoverSharedBuffer(AbstractMorph morph)
    {
        try
        {
            /* 1.21: BufferBuilders are per-begin() and the Tesselator no longer exposes
             * a "building" flag; clear() discards whatever an aborted pass left in the
             * shared byte buffer so the next begin() starts clean. */
            Tesselator.getInstance().clear();

            System.err.println("Unfinished builder (if any) comes from class: " + (morph == null ? "null" : morph.getClass().getName()));
        }
        catch (Throwable t)
        {
        }
    }
}
