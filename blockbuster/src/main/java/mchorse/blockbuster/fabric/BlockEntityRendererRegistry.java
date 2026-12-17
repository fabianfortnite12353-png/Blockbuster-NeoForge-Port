package mchorse.blockbuster.fabric;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.ArrayList;
import java.util.List;

public final class BlockEntityRendererRegistry
{
    record Entry(BlockEntityType<? extends BlockEntity> type, BlockEntityRendererProvider<? extends BlockEntity> provider)
    {}

    static final List<Entry> QUEUE = new ArrayList<>();

    private BlockEntityRendererRegistry()
    {}

    public static <E extends BlockEntity> void register(BlockEntityType<? extends E> type, BlockEntityRendererProvider<E> provider)
    {
        QUEUE.add(new Entry(type, provider));
    }
}
