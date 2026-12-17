package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.entity.LivingEntity;

public class MorphActionAction extends Action
{
    public MorphActionAction()
    {}

    @Override
    public void apply(LivingEntity actor)
    {
        AbstractMorph morph = mchorse.metamorph.api.EntityUtils.getMorph(actor);

        if (morph == null)
        {
            return;
        }

        Frame frame = EntityUtils.getRecordPlayer(actor).getCurrentFrame();

        if (frame == null)
        {
            return;
        }

        float yaw = actor.getYRot();
        float yawHead = actor.getYRot();
        float pitch = actor.getXRot();

        float prevYaw = actor.yRotO;
        float prevYawHead = actor.yHeadRotO;
        float prevPitch = actor.xRotO;

        actor.setYRot(frame.yaw);
        actor.yRotO = frame.yaw;
        actor.yHeadRot = actor.yHeadRotO = frame.yawHead;
        actor.setXRot(frame.pitch);
        actor.xRotO = frame.pitch;

        morph.action(actor);

        actor.setYRot(yaw);
        actor.yHeadRot = yawHead;
        actor.setXRot(pitch);

        actor.yRotO = prevYaw;
        actor.yHeadRotO = prevYawHead;
        actor.xRotO = prevPitch;
    }
}
