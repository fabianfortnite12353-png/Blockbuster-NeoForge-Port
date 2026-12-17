package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.network.server.gun.ServerHandlerGunInteract;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ShootGunAction extends Action
{
    private CompoundTag stack;

    public ShootGunAction()
    {
        this.stack = new CompoundTag();
    }

    public ShootGunAction(CompoundTag stack)
    {
        this.stack = stack == null ? new CompoundTag() : stack;
    }

    public ShootGunAction(ItemStack stack)
    {
        this.stack = new CompoundTag();

        if (stack != null)
        {
            mchorse.blockbuster.utils.StackNBT.saveStackInto(stack, mchorse.blockbuster.utils.RegistryHelper.provider(), this.stack);
        }
    }

    public CompoundTag getStack()
    {
        return this.stack;
    }

    @Override
    public void apply(LivingEntity actor)
    {
        RecordPlayer record = EntityUtils.getRecordPlayer(actor);

        if (record == null)
        {
            return;
        }

        Frame frame = record.getCurrentFrame();

        if (frame == null)
        {
            return;
        }

        Player player = Action.resolvePlayer(actor);

        if (player == null)
        {
            return;
        }

        ItemStack stack = mchorse.blockbuster.legacy.LegacyIdMap.itemStack(this.stack);
        GunProps props = mchorse.blockbuster.utils.NBTUtils.getGunProps(stack);

        if (props == null)
        {
            Blockbuster.LOGGER.error("Null gun props");

            return;
        }

        this.copyActor(actor, player, frame);

        ServerHandlerGunInteract.interactWithGun(null, actor, stack);
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);

        this.stack = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);

        buf.writeNbt(this.stack);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        this.stack = tag.getCompound("Stack");
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        tag.put("Stack", this.stack == null ? new CompoundTag() : this.stack);
    }
}
