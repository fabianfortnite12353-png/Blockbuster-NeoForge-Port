package mchorse.blockbuster_pack.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster_pack.morphs.RecordMorph;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiInventoryElement;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.MorphRenderUtils;
import mchorse.metamorph.client.render.IMorphRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class RecordMorphRenderer implements IMorphRenderer<RecordMorph>
{
    public static final ItemStack ICON = new ItemStack(Items.MUSIC_DISC_13);

    /* --------------------------------------------------------------------- */
    /* In-world                                                              */
    /* --------------------------------------------------------------------- */

    @Override
    public void render(RecordMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context)
    {
        morph.initiateActor(entity.level());

        AbstractMorph actorMorph = morph.getActorMorph();

        if (actorMorph == null)
        {
            return;
        }

        if (morph.actor.playback.record != null)
        {
            Frame first = morph.actor.playback.record.getFrame(0);

            if (first != null)
            {
                if (!morph.isInitiated())
                {
                    morph.actor.setPos(first.x, first.y, first.z);
                    morph.actor.xo = first.x;
                    morph.actor.yo = first.y;
                    morph.actor.zo = first.z;
                    morph.setInitiated(true);
                }

                x += RecordMorph.renderOffset(morph.actor.xo, morph.actor.getX(), partialTicks, first.x);
                y += RecordMorph.renderOffset(morph.actor.yo, morph.actor.getY(), partialTicks, first.y);
                z += RecordMorph.renderOffset(morph.actor.zo, morph.actor.getZ(), partialTicks, first.z);
            }
        }

        /* The actor, not the rendered entity, is the draw's entity: the inner
         * morph poses against the recorded body, not against whoever wears the
         * record morph. */
        MorphRenderUtils.render(actorMorph, morph.actor, x, y, z, entityYaw, partialTicks);
    }

    /* --------------------------------------------------------------------- */
    /* On screen (GUI)                                                       */
    /* --------------------------------------------------------------------- */

    @Override
    public void renderOnScreen(RecordMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        if (player != null)
        {
            morph.initiateActor(player.level());
        }

        this.drawDisc(x, y, scale);

        if (morph.initial != null)
        {
            MorphRenderUtils.renderOnScreen(morph.initial, player, x, y, scale, alpha);
        }
    }

    public static float discScale(float scale)
    {
        return (float) Math.ceil(scale / 16F);
    }

    private void drawDisc(int x, int y, float scale)
    {
        GuiGraphics dc = GuiDraw.getDrawContext();

        if (dc == null)
        {
            return;
        }

        float disc = discScale(scale);
        PoseStack matrices = dc.pose();

        matrices.pushPose();

        try
        {
            matrices.translate(x + 1, y - 9, 0);
            matrices.scale(disc, disc, 1F);

            GuiInventoryElement.drawItemStack(ICON, -8, -8, 0, null);
        }
        finally
        {
            matrices.popPose();
        }
    }
}
