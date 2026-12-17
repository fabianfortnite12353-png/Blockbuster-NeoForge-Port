package mchorse.blockbuster.fabric;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.ArrayList;
import java.util.List;

public final class EntityRendererRegistry
{
    record Entry(EntityType<? extends Entity> type, EntityRendererProvider<? extends Entity> provider)
    {}

    static final List<Entry> QUEUE = new ArrayList<>();

    private EntityRendererRegistry()
    {}

    public static <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider)
    {
        QUEUE.add(new Entry(type, provider));
    }
}
