package mchorse.blockbuster.recording.actions;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.legacy.LegacyIdMap;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

public class PlaceBlockAction extends InteractBlockAction
{
    public byte metadata;
    public String block = "";

    public String state = "";

    /** Distinct unparseable state strings already warned about (warn-once). */
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    public PlaceBlockAction()
    {}

    public PlaceBlockAction(BlockPos pos, byte metadata, String block)
    {
        this(pos, metadata, block, "");
    }

    public PlaceBlockAction(BlockPos pos, byte metadata, String block, String state)
    {
        super(pos);
        this.metadata = metadata;
        this.block = block;
        this.state = state == null ? "" : state;
    }

    public static String stringify(BlockState state)
    {
        return state == null ? "" : BlockStateParser.serialize(state);
    }

    public BlockState resolveState()
    {
        if (!this.state.isEmpty())
        {
            try
            {
                return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), this.state, false).blockState();
            }
            catch (Exception e)
            {
                if (WARNED.add(this.state))
                {
                    Blockbuster.LOGGER.warn("recorded block state \"{}\" could not be parsed - falling back to ({}, {})", this.state, this.block, this.metadata);
                }
            }
        }

        return LegacyIdMap.blockState(this.block, this.metadata);
    }

    @Override
    public void apply(LivingEntity actor)
    {
        Level world = actor.level();
        BlockState existing = world.getBlockState(this.pos);

        /* Blacklist is checked against the block being replaced, not placed. */
        if (BLACKLIST.contains(BuiltInRegistries.BLOCK.getKey(existing.getBlock())))
        {
            return;
        }

        world.setBlockAndUpdate(this.pos, this.resolveState());

        SoundType sound = world.getBlockState(this.pos).getSoundType();

        world.playSound(null, this.pos, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);
        this.metadata = buf.readByte();
        this.block = buf.readUtf();
        this.state = buf.readUtf();
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);
        buf.writeByte(this.metadata);
        buf.writeUtf(this.block);
        buf.writeUtf(this.state);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);
        this.metadata = tag.getByte("Meta");
        this.block = tag.getString("Block");

        this.state = tag.getString("State");
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        super.toNBT(tag);
        tag.putByte("Meta", this.metadata);
        tag.putString("Block", this.block);

        if (!this.state.isEmpty())
        {
            tag.putString("State", this.state);
        }
    }
}
