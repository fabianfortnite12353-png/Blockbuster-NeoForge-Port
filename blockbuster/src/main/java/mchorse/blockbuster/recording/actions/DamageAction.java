package mchorse.blockbuster.recording.actions;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;

public class DamageAction extends Action
{
    public float damage;

    public DamageAction()
    {}

    public DamageAction(float damage)
    {
        this.damage = damage;
    }

    @Override
    public void apply(LivingEntity actor)
    {
        actor.hurt(actor.damageSources().fellOutOfWorld(), this.damage);
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);
        this.damage = buf.readFloat();
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);
        buf.writeFloat(this.damage);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        this.damage = tag.getFloat("Damage");
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        tag.putFloat("Damage", this.damage);
    }
}
