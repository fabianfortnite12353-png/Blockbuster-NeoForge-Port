package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.recording.data.Frame;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public abstract class Action
{
    public void apply(LivingEntity actor)
    {}

    public void applyWithForce(LivingEntity actor)
    {
        this.apply(actor);
    }

    public void changeOrigin(double rotation, double newX, double newY, double newZ, double firstX, double firstY, double firstZ)
    {}

    public void flip(String axis, double coordinate)
    {}

    public static Player resolvePlayer(LivingEntity actor)
    {
        if (actor instanceof Player player)
        {
            return player;
        }

        if (actor instanceof EntityActor entityActor)
        {
            return entityActor.fakePlayer;
        }

        return null;
    }

    public void copyActor(LivingEntity actor, Player player, Frame frame)
    {
        player.refreshDimensions();
        player.setPos(actor.getX(), actor.getY(), actor.getZ());
        player.setBoundingBox(actor.getBoundingBox());
        player.setYRot(frame.yaw);
        player.setXRot(frame.pitch);
        player.setItemSlot(EquipmentSlot.MAINHAND, actor.getMainHandItem());
        player.setItemSlot(EquipmentSlot.OFFHAND, actor.getOffhandItem());
    }

    public void fromBuf(FriendlyByteBuf buf)
    {}

    public void toBuf(FriendlyByteBuf buf)
    {}

    /**
     * Persist action from NBT tag. Used for loading from the disk.
     */
    public void fromNBT(CompoundTag tag)
    {}

    /**
     * Persist action to NBT tag. Used for saving to the disk.
     */
    public void toNBT(CompoundTag tag)
    {}

    public boolean isSafe()
    {
        return false;
    }
}
