package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.mclib.utils.RayTracing;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class AttackAction extends DamageAction
{
    public AttackAction()
    {
        this.damage = 2F;
    }

    public AttackAction(float damage)
    {
        super(damage);
    }

    @Override
    public void apply(LivingEntity actor)
    {
        RecordPlayer player = EntityUtils.getRecordPlayer(actor);

        if (player == null)
        {
            return;
        }

        Frame frame = player.getCurrentFrame();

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

        if (target != null)
        {
            target.hurt(actor.damageSources().mobAttack(actor), this.damage);

            AbstractMorph morph = mchorse.metamorph.api.EntityUtils.getMorph(actor);

            if (morph != null)
            {
                morph.attack(target, actor);
            }
        }
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        if (tag.contains("Damage"))
        {
            this.damage = tag.getFloat("Damage");
        }
    }
}
