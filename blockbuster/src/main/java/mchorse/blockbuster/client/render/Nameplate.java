package mchorse.blockbuster.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Nameplate
{
    public static final float SCALE = 0.025F;

    /** Vanilla's fallback text-background opacity when there are no options. */
    public static final float DEFAULT_BACKGROUND_OPACITY = 0.25F;

    public static final int SEE_THROUGH_COLOR = 0x20FFFFFF;

    public static void draw(PoseStack matrices, MultiBufferSource consumers, String text, float verticalShift, boolean sneaking, int light)
    {
        draw(matrices, consumers, text, verticalShift, 0, sneaking, light);
    }

    public static void draw(PoseStack matrices, MultiBufferSource consumers, String text, float verticalShift, int textShift, boolean sneaking, int light)
    {
        Minecraft mc = Minecraft.getInstance();

        if (matrices == null || consumers == null || mc == null || mc.font == null
            || text == null || text.isEmpty())
        {
            return;
        }

        Font font = mc.font;

        matrices.pushPose();

        try
        {
            matrices.translate(0F, verticalShift, 0F);

            Matrix4f matrix = billboard(matrices.last().pose());
            float opacity = mc.options == null
                ? DEFAULT_BACKGROUND_OPACITY
                : mc.options.getBackgroundOpacity(DEFAULT_BACKGROUND_OPACITY);
            int background = (int) (opacity * 255F) << 24;
            float x = -font.width(text) / 2F;

            float y = textShift;

            if (!sneaking)
            {
                font.drawInBatch(text, x, y, SEE_THROUGH_COLOR, false, matrix, consumers, Font.DisplayMode.SEE_THROUGH, background, light);
            }

            font.drawInBatch(text, x, y, sneaking ? SEE_THROUGH_COLOR : 0xFFFFFFFF, false, matrix, consumers, Font.DisplayMode.NORMAL, 0, light);
        }
        finally
        {
            matrices.popPose();
        }
    }

    public static Matrix4f billboard(Matrix4f model)
    {
        return billboard(RenderSystem.getModelViewMatrix(), model);
    }

    public static Matrix4f billboard(Matrix4f view, Matrix4f model)
    {
        Matrix4f inverse = new Matrix4f(view);
        Vector3f origin = new Matrix4f(view).mul(model).transformPosition(new Vector3f());

        return inverse.invert().translate(origin).scale(SCALE, -SCALE, -SCALE);
    }

    public static float defaultShift()
    {
        Minecraft mc = Minecraft.getInstance();

        return mc == null || mc.font == null ? 0.1F : mc.font.lineHeight / 48.0F + 0.1F;
    }
}
