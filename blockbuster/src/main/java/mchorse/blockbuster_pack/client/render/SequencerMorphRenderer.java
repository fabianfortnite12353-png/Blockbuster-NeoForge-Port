package mchorse.blockbuster_pack.client.render;

import mchorse.blockbuster.utils.mclib.BBIcons;
import mchorse.blockbuster_pack.morphs.SequencerMorph;
import mchorse.blockbuster_pack.morphs.SequencerMorph.FoundMorph;
import mchorse.mclib.utils.Interpolations;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.utils.Animation;
import mchorse.metamorph.api.morphs.utils.IAnimationProvider;
import mchorse.metamorph.client.MorphRenderUtils;
import mchorse.metamorph.client.render.IMorphRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class SequencerMorphRenderer implements IMorphRenderer<SequencerMorph>
{
    /* --------------------------------------------------------------------- */
    /* In-world                                                              */
    /* --------------------------------------------------------------------- */

    @Override
    public void render(SequencerMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context)
    {
        float progress = morph.timer + partialTicks;

        if (!morph.isPaused())
        {
            morph.updateClient(entity, progress);

            partialTicks = progress - morph.lastDuration;
            partialTicks -= (int) partialTicks;
        }
        else
        {
            partialTicks = 0;
            progress = morph.timer;
        }

        AbstractMorph current = morph.currentMorph.get();

        if (current == null)
        {
            return;
        }

        if (morph.offsetCount > -1)
        {
            int times = morph.loopCount % (morph.offsetCount + 1);
            double baseMul = 0.0625 * (morph.reverse ? -1 : 1);
            double offsetMul = baseMul * times;
            Vec3 offset = new Vec3(morph.offset[0] * offsetMul, morph.offset[1] * offsetMul, morph.offset[2] * offsetMul);

            if (morph.isFirstMorph && !morph.currentMorph.isEmpty())
            {
                if (morph.currentMorph.get() instanceof IAnimationProvider)
                {
                    Animation anim = ((IAnimationProvider) morph.currentMorph.get()).getAnimation();

                    if (anim.isInProgress())
                    {
                        double lastMul = baseMul * (times - 1);

                        double lerpX = anim.interp.interpolate(morph.offset[0] * lastMul, morph.offset[0] * offsetMul, anim.getFactor(partialTicks));
                        double lerpY = anim.interp.interpolate(morph.offset[1] * lastMul, morph.offset[1] * offsetMul, anim.getFactor(partialTicks));
                        double lerpZ = anim.interp.interpolate(morph.offset[2] * lastMul, morph.offset[2] * offsetMul, anim.getFactor(partialTicks));

                        offset = new Vec3(lerpX, lerpY, lerpZ);
                    }
                }
            }

            float yaw = Interpolations.lerpYaw(entity.yBodyRotO, entity.yBodyRot, partialTicks);
            offset = offset.yRot((float) Math.toRadians(-yaw));

            x += offset.x;
            y += offset.y;
            z += offset.z;
        }

        float duration = morph.duration - morph.lastDuration;

        if (morph.morphSetDuration)
        {
            if (duration > 0)
            {
                float setDuration = (float) Math.ceil(duration);
                float ticks = (progress - morph.lastDuration) * setDuration / duration;
                int tick = (int) ticks;

                if (morph.updateSetDuration(current, tick, (int) setDuration))
                {
                    partialTicks = ticks - tick;
                }
            }
            else
            {
                morph.updateSetDuration(current, 1, 1);
            }
        }

        MorphRenderUtils.render(current, entity, x, y, z, entityYaw, partialTicks);
    }

    /* --------------------------------------------------------------------- */
    /* On screen (GUI)                                                       */
    /* --------------------------------------------------------------------- */

    @Override
    public void renderOnScreen(SequencerMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        if (morph.morphs.isEmpty())
        {
            BBIcons.CHICKEN.render(x - 8, y - 20);

            return;
        }

        morph.screenTimer++;
        morph.screenTimer %= 2000;

        FoundMorph found = morph.getMorphAt(morph.screenTimer);
        AbstractMorph current = MorphUtils.copy(found.getCurrentMorph());
        AbstractMorph previous = MorphUtils.copy(found.getPreviousMorph());

        MorphUtils.pause(current, previous, (int) (morph.screenTimer - found.lastDuration));

        if (current != null)
        {
            MorphRenderUtils.renderOnScreen(current, player, x, y, scale, alpha);
        }
    }
}
