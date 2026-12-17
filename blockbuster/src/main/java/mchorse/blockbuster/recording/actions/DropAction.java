package mchorse.blockbuster.recording.actions;

import java.util.Random;

import mchorse.blockbuster.legacy.LegacyIdMap;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public class DropAction extends Action
{
    public CompoundTag itemData;

    public DropAction()
    {
        this.itemData = new CompoundTag();
    }

    public DropAction(ItemStack item)
    {
        this();

        mchorse.blockbuster.utils.StackNBT.saveStackInto(item, mchorse.blockbuster.utils.RegistryHelper.provider(), this.itemData);
    }

    @Override
    public void apply(LivingEntity actor)
    {
        if (this.itemData == null)
        {
            return;
        }

        RecordPlayer player = EntityUtils.getRecordPlayer(actor);

        if (player == null)
        {
            return;
        }

        Frame frame = player.getCurrentFrame();

        ItemStack items = LegacyIdMap.itemStack(this.itemData);

        if (frame == null)
        {
            return;
        }

        ItemEntity item = new ItemEntity(actor.level(), actor.getX(), actor.getEyeY() - 0.3D, actor.getZ(), items);

        item.setPickUpDelay(40);

        double[] motion = computeMotion(frame.yaw, frame.pitch, new Random());

        item.setDeltaMovement(motion[0], motion[1], motion[2]);

        actor.level().addFreshEntity(item);
    }

    public static double[] computeMotion(float yaw, float pitch, Random rand)
    {
        final float PI = 3.1415927F;

        float f = 0.3F;

        double motionX = -Mth.sin(yaw / 180.0F * PI) * Mth.cos(pitch / 180.0F * PI) * f;
        double motionZ = Mth.cos(yaw / 180.0F * PI) * Mth.cos(pitch / 180.0F * PI) * f;
        double motionY = -Mth.sin(pitch / 180.0F * PI) * f + 0.1F;

        f = 0.02F;
        float f1 = rand.nextFloat() * PI * 2.0F * rand.nextFloat();

        motionX += Math.cos(f1) * f;
        motionY += (rand.nextFloat() - rand.nextFloat()) * 0.1F;
        motionZ += Math.sin(f1) * f;

        return new double[] {motionX, motionY, motionZ};
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);
        this.itemData = NBTUtils.readInfiniteTag(buf);
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);
        buf.writeNbt(this.itemData);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        this.itemData = tag.getCompound("Data");
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        tag.put("Data", this.itemData);
    }
}
