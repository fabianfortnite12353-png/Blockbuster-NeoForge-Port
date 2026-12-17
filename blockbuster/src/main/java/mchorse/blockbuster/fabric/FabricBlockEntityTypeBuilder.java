package mchorse.blockbuster.fabric;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FabricBlockEntityTypeBuilder<T extends BlockEntity>
{
    private final BlockEntityType.BlockEntitySupplier<? extends T> factory;
    private final List<Block> blocks = new ArrayList<>();

    private FabricBlockEntityTypeBuilder(BlockEntityType.BlockEntitySupplier<? extends T> factory)
    {
        this.factory = factory;
    }

    public static <T extends BlockEntity> FabricBlockEntityTypeBuilder<T> create(BlockEntityType.BlockEntitySupplier<? extends T> factory, Block... blocks)
    {
        FabricBlockEntityTypeBuilder<T> builder = new FabricBlockEntityTypeBuilder<>(factory);

        builder.blocks.addAll(Arrays.asList(blocks));

        return builder;
    }

    public FabricBlockEntityTypeBuilder<T> addBlock(Block block)
    {
        this.blocks.add(block);

        return this;
    }

    public BlockEntityType<T> build()
    {
        return BlockEntityType.Builder.<T>of(this.factory, this.blocks.toArray(new Block[0])).build(null);
    }
}
