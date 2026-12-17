package mchorse.vanilla_pack.morphs;

import java.util.Objects;

import mchorse.blockbuster.legacy.LegacyIdMap;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class BlockMorph extends ItemStackMorph
{
    /**
     * Block state to render; meaningless on the server, used for rendering.
     */
    public BlockState block = Blocks.STONE.defaultBlockState();

    /**
     * Block position to lock the target in.
     */
    public BlockPos blockPos;

    protected String loadedBlockId;
    protected byte loadedMeta;
    protected boolean loadedFromLegacy;

    public BlockMorph()
    {
        this.name = "block";
    }

    @Override
    public void setStack(ItemStack stack)
    {
        if (stack.getItem() instanceof BlockItem)
        {
            this.block = ((BlockItem) stack.getItem()).getBlock().defaultBlockState();
            this.loadedFromLegacy = false;
            this.loadedBlockId = null;
        }
    }

    @Override
    public ItemStack getStack()
    {
        return new ItemStack(this.block.getBlock());
    }

    @Override
    public void update(LivingEntity target)
    {
        super.update(target);

        if (this.blockPos != null)
        {
            target.setDeltaMovement(0, 0, 0);
            target.setPos(this.blockPos.getX() + 0.5, this.blockPos.getY(), this.blockPos.getZ() + 0.5);
        }

        this.updateSize(target, getWidth(target), getHeight(target));
    }

    @Override
    public AbstractMorph create()
    {
        return new BlockMorph();
    }

    @Override
    public void copy(AbstractMorph from)
    {
        super.copy(from);

        if (from instanceof BlockMorph)
        {
            BlockMorph morph = (BlockMorph) from;

            this.block = morph.block;
            this.blockPos = morph.blockPos;
            this.loadedBlockId = morph.loadedBlockId;
            this.loadedMeta = morph.loadedMeta;
            this.loadedFromLegacy = morph.loadedFromLegacy;
        }
    }

    @Override
    public boolean equals(Object obj)
    {
        boolean result = super.equals(obj);

        if (obj instanceof BlockMorph)
        {
            BlockMorph morph = (BlockMorph) obj;

            result = result && Objects.equals(morph.block, this.block);
            result = result && Objects.equals(morph.blockPos, this.blockPos);
        }

        return result;
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);

        if (tag.contains("Block"))
        {
            this.loadedBlockId = tag.getString("Block");
            this.loadedFromLegacy = true;
            this.loadedMeta = tag.contains("Meta") ? tag.getByte("Meta") : 0;

            this.block = LegacyIdMap.blockState(this.loadedBlockId, this.loadedMeta);
        }

        if (tag.contains("Pos"))
        {
            int[] pos = tag.getIntArray("Pos");

            if (pos.length == 3)
            {
                this.blockPos = new BlockPos(pos[0], pos[1], pos[2]);
            }
        }
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        super.toNBT(tag);

        if (this.block != null)
        {
            if (this.loadedFromLegacy && this.loadedBlockId != null)
            {
                tag.putString("Block", this.loadedBlockId);
                tag.putByte("Meta", this.loadedMeta);
            }
            else
            {
                tag.putString("Block", BuiltInRegistries.BLOCK.getKey(this.block.getBlock()).toString());

                tag.putByte("Meta", (byte) 0);
            }
        }

        if (this.blockPos != null)
        {
            tag.putIntArray("Pos", new int[] {this.blockPos.getX(), this.blockPos.getY(), this.blockPos.getZ()});
        }
    }

    @Override
    public float getWidth(LivingEntity target)
    {
        return 0.99F;
    }

    @Override
    public float getHeight(LivingEntity target)
    {
        return 0.99F;
    }
}
