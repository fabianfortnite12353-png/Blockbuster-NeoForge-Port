package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.mclib.utils.RayTracing;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class InteractEntityAction extends ItemUseAction
{
    public InteractEntityAction()
    {}

    public InteractEntityAction(InteractionHand hand)
    {
        super(hand);
    }

    @Override
    public void apply(LivingEntity actor)
    {
        RecordPlayer record = EntityUtils.getRecordPlayer(actor);

        if (record == null)
        {
            return;
        }

        Player player = resolvePlayer(actor);
        Frame frame = record.getCurrentFrame();

        if (frame == null)
        {
            return;
        }

        /* Temporarily swap the actor's rotation to the recorded frame's so the
         * raytrace aims where the recording looked, then restore. */
        float yaw = actor.getYRot();
        float pitch = actor.getXRot();
        float yawHead = actor.getYHeadRot();

        actor.setYRot(frame.yaw);
        actor.setXRot(frame.pitch);
        actor.setYHeadRot(frame.yawHead);

        Entity target = RayTracing.getTargetEntity(actor, 5.0);

        actor.setYRot(yaw);
        actor.setXRot(pitch);
        actor.setYHeadRot(yawHead);

        if (player == null)
        {
            return;
        }

        if (player != actor)
        {
            this.copyActor(actor, player, frame);
        }

        if (target != null)
        {
            player.interactOn(target, this.hand);
        }
    }
}
