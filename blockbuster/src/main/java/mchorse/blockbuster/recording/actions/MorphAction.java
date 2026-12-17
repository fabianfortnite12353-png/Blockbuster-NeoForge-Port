package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class MorphAction extends Action
{
    public AbstractMorph morph;

    public MorphAction()
    {}

    public MorphAction(AbstractMorph morph)
    {
        this.morph = morph;
    }

    @Override
    public void apply(LivingEntity actor)
    {
        AbstractMorph morph = MorphUtils.copy(this.morph);

        if (actor instanceof Player)
        {
            MorphAPI.morph((Player) actor, morph, true);
        }
        else if (actor instanceof EntityActor)
        {
            EntityActor act = (EntityActor) actor;

            act.morph(morph, false);

            if (!act.level().isClientSide())
            {
                act.notifyPlayers();
            }
        }
    }

    @Override
    public void applyWithForce(LivingEntity actor)
    {
        AbstractMorph morph = MorphUtils.copy(this.morph);

        if (actor instanceof Player)
        {
            MorphAPI.morph((Player) actor, morph, true);
        }
        else if (actor instanceof EntityActor)
        {
            EntityActor act = (EntityActor) actor;

            act.morph(morph, true);

            if (!act.level().isClientSide())
            {
                act.notifyPlayers();
            }
        }
    }

    public void applyWithOffset(LivingEntity actor, int offset, AbstractMorph previous, int previousOffset, boolean resume)
    {
        AbstractMorph morph = MorphUtils.copy(this.morph);

        /* Sorry, fake players can't be synced */
        if (actor instanceof Player)
        {
            MorphAPI.morph((Player) actor, morph, true);
        }
        else if (actor instanceof EntityActor)
        {
            EntityActor act = (EntityActor) actor;

            if (act.level().isClientSide())
            {
                act.applyPause(MorphUtils.copy(morph), offset, MorphUtils.copy(previous), previousOffset, resume);
            }
            else
            {
                act.morphPause(morph, offset, previous, previousOffset, resume);
                act.notifyPlayers();
            }
        }
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);

        this.morph = MorphUtils.morphFromBuf(buf);
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);

        MorphUtils.morphToBuf(buf, this.morph);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        this.morph = MorphManager.INSTANCE.morphFromNBT(tag.getCompound("Morph"));
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        if (this.morph != null)
        {
            tag.put("Morph", this.morph.toNBT());
        }
    }

    @Override
    public boolean isSafe()
    {
        return true;
    }
}
