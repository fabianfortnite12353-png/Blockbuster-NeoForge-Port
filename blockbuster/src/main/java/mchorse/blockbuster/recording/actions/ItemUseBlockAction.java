package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.utils.EntityUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class ItemUseBlockAction extends ItemUseAction
{
    public BlockPos pos = BlockPos.ZERO;
    public Direction facing = Direction.UP;
    public float hitX;
    public float hitY;
    public float hitZ;

    public ItemUseBlockAction()
    {}

    public ItemUseBlockAction(BlockPos pos, InteractionHand hand, Direction facing)
    {
        super(hand);
        this.pos = pos;
        this.facing = facing;
    }

    public ItemUseBlockAction(BlockPos pos, InteractionHand hand, Direction facing, float hitX, float hitY, float hitZ)
    {
        this(pos, hand, facing);
        this.hitX = hitX;
        this.hitY = hitY;
        this.hitZ = hitZ;
    }

    @Override
    public void apply(LivingEntity actor)
    {
        ItemStack item = actor.getItemInHand(this.hand);

        if (item == null || item.isEmpty())
        {
            return;
        }

        RecordPlayer record = EntityUtils.getRecordPlayer(actor);

        if (record == null)
        {
            return;
        }

        Frame frame = record.getCurrentFrame();
        Player player = Action.resolvePlayer(actor);

        if (frame == null || player == null)
        {
            return;
        }

        this.copyActor(actor, player, frame);

        ItemStack stack = actor.getItemInHand(this.hand);

        int meta = stack.getDamageValue();
        int size = stack.getCount();

        item.getItem().useOn(new UseOnContext(player, this.hand, this.hitResult()));

        stack.setDamageValue(meta);
        stack.setCount(size);
    }

    public BlockHitResult hitResult()
    {
        return new BlockHitResult(new Vec3(this.pos.getX() + this.hitX, this.pos.getY() + this.hitY, this.pos.getZ() + this.hitZ), this.facing, this.pos, false);
    }

    @Override
    public void changeOrigin(double rotation, double newX, double newY, double newZ, double firstX, double firstY, double firstZ)
    {
        firstX = this.pos.getX() - firstX;
        firstX = this.pos.getY() - firstY;
        firstX = this.pos.getZ() - firstZ;

        if (rotation != 0)
        {
            Vec3 vec = new Vec3(this.hitX, this.hitY, this.hitZ);

            vec = vec.yRot((float) (rotation / 180 * Math.PI));

            this.hitX = (float) vec.x;
            this.hitY = (float) vec.y;
            this.hitZ = (float) vec.z;

            float cos = (float) Math.cos(rotation / 180 * Math.PI);
            float sin = (float) Math.sin(rotation / 180 * Math.PI);

            double xx = firstX * cos - firstZ * sin;
            double zz = firstX * sin + firstZ * cos;

            firstX = xx;
            firstZ = zz;
        }

        newX += firstX;
        newY += firstY;
        newZ += firstZ;

        this.pos = BlockPos.containing(newX, newY, newZ);
    }

    @Override
    public void flip(String axis, double coordinate)
    {
        if (axis.equals("x"))
        {
            double diff = coordinate - this.pos.getX();

            this.hitX = 1 - this.hitX;
            this.pos = BlockPos.containing(coordinate + diff, this.pos.getY(), this.pos.getZ());
        }
        else
        {
            double diff = coordinate - this.pos.getZ();

            this.hitZ = 1 - this.hitZ;
            this.pos = BlockPos.containing(this.pos.getX(), this.pos.getY(), coordinate + diff);
        }
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);

        this.pos = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
        this.facing = Direction.values()[buf.readByte()];
        this.hitX = buf.readFloat();
        this.hitY = buf.readFloat();
        this.hitZ = buf.readFloat();
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);

        buf.writeInt(this.pos.getX());
        buf.writeInt(this.pos.getY());
        buf.writeInt(this.pos.getZ());
        buf.writeByte((byte) this.facing.ordinal());
        buf.writeFloat(this.hitX);
        buf.writeFloat(this.hitY);
        buf.writeFloat(this.hitZ);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);

        this.pos = new BlockPos(tag.getInt("PosX"), tag.getInt("PosY"), tag.getInt("PosZ"));
        this.facing = Direction.values()[tag.getByte("Facing")];
        this.hitX = tag.getFloat("HitX");
        this.hitY = tag.getFloat("HitY");
        this.hitZ = tag.getFloat("HitZ");
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        super.toNBT(tag);

        tag.putInt("PosX", this.pos.getX());
        tag.putInt("PosY", this.pos.getY());
        tag.putInt("PosZ", this.pos.getZ());
        tag.putByte("Facing", (byte) this.facing.ordinal());
        tag.putFloat("HitX", this.hitX);
        tag.putFloat("HitY", this.hitX);
        tag.putFloat("HitZ", this.hitX);
    }
}
