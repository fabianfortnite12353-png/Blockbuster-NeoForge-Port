package mchorse.blockbuster.recording.capturing;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class DamageControl
{
    public List<BlockEntry> blocks = new ArrayList<BlockEntry>();
    public List<Entity> entities = new ArrayList<Entity>();
    public LivingEntity target;

    public int maxDistance;

    public DamageControl(LivingEntity target, int maxDistance)
    {
        this.target = target;
        this.maxDistance = maxDistance;
    }

    public void addBlock(BlockPos pos, BlockState state, Level world)
    {
        double x = Math.abs(this.target.getX() - pos.getX());
        double y = Math.abs(this.target.getY() - pos.getY());
        double z = Math.abs(this.target.getZ() - pos.getZ());

        if (x > this.maxDistance || y > this.maxDistance || z > this.maxDistance)
        {
            return;
        }

        for (BlockEntry entry : this.blocks)
        {
            if (entry.pos.getX() == pos.getX() && entry.pos.getY() == pos.getY() && entry.pos.getZ() == pos.getZ())
            {
                return;
            }
        }

        this.blocks.add(new BlockEntry(pos, state, ActionHandler.lastTE));
    }

    /**
     * Apply recorded damaged blocks back in the world
     */
    public void apply(Level world)
    {
        for (BlockEntry entry : this.blocks)
        {
            world.setBlockAndUpdate(entry.pos, entry.state);

            if (entry.te != null)
            {
                BlockEntity be = BlockEntity.loadStatic(entry.pos, entry.state, entry.te, world.registryAccess());

                if (be != null)
                {
                    world.setBlockEntity(be);
                }
            }
        }

        for (Entity entity : this.entities)
        {
            entity.discard();
        }

        this.blocks.clear();
        this.entities.clear();
    }

    public static class BlockEntry
    {
        public BlockPos pos;
        public BlockState state;
        public CompoundTag te;

        public BlockEntry(BlockPos pos, BlockState state, BlockEntity te)
        {
            this.pos = pos;
            this.state = state;

            if (te != null)
            {
                this.te = te.saveWithFullMetadata(te.getLevel() == null ? net.minecraft.core.RegistryAccess.EMPTY : te.getLevel().registryAccess());
            }
        }
    }
}
