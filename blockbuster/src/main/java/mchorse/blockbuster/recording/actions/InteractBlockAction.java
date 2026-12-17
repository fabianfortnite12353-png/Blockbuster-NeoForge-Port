package mchorse.blockbuster.recording.actions;

import com.google.common.collect.ImmutableSet;

import mchorse.blockbuster.common.block.BlockDirector;
import mchorse.blockbuster.recording.LTHelper;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.utils.EntityUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import java.util.Set;

public class InteractBlockAction extends Action
{
    public static final Set<ResourceLocation> BLACKLIST = ImmutableSet.of(
        ResourceLocation.fromNamespaceAndPath("littletiles", "blocklittletiles")
    );

    public BlockPos pos = BlockPos.ZERO;

    public InteractBlockAction()
    {}

    public InteractBlockAction(BlockPos pos)
    {
        this.pos = pos;
    }

    @Override
    public void apply(LivingEntity actor)
    {
        RecordPlayer record = EntityUtils.getRecordPlayer(actor);

        if (record == null)
        {
            return;
        }

        Level world = actor.level();
        BlockState state = world.getBlockState(this.pos);

        /* Black listed block */
        if (state.getBlock() instanceof BlockDirector)
        {
            return;
        }

        Frame frame = record.getCurrentFrame();
        Player player = Action.resolvePlayer(actor);

        if (frame == null || player == null)
        {
            return;
        }

        if (player != actor)
        {
            this.copyActor(actor, player, frame);
        }

        if (!LTHelper.playerRightClickServer(player, frame))
        {
            if (BLACKLIST.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock())))
            {
                return;
            }

            /* 1.21 split Block.use into item-aware and item-less phases (as ServerPlayerGameMode does) */
            BlockHitResult hit = this.hitResult();
            net.minecraft.world.ItemInteractionResult result = state.useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND), world, player, InteractionHand.MAIN_HAND, hit);

            if (result == net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION)
            {
                state.useWithoutItem(world, player, hit);
            }
        }
    }

    public BlockHitResult hitResult()
    {
        return new BlockHitResult(new Vec3(this.pos.getX(), this.pos.getY(), this.pos.getZ()), Direction.UP, this.pos, false);
    }

    @Override
    public void changeOrigin(double rotation, double newX, double newY, double newZ, double firstX, double firstY, double firstZ)
    {
        /* I don't like wasting variables */
        firstX = this.pos.getX() - firstX;
        firstY = this.pos.getY() - firstY;
        firstZ = this.pos.getZ() - firstZ;

        if (rotation != 0)
        {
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

            this.pos = BlockPos.containing(coordinate + diff, this.pos.getY(), this.pos.getZ());
        }
        else
        {
            double diff = coordinate - this.pos.getZ();

            this.pos = BlockPos.containing(this.pos.getX(), this.pos.getY(), coordinate + diff);
        }
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);
        this.pos = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);
        buf.writeInt(this.pos.getX());
        buf.writeInt(this.pos.getY());
        buf.writeInt(this.pos.getZ());
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        this.pos = new BlockPos(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z"));
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        tag.putInt("X", this.pos.getX());
        tag.putInt("Y", this.pos.getY());
        tag.putInt("Z", this.pos.getZ());
    }
}
