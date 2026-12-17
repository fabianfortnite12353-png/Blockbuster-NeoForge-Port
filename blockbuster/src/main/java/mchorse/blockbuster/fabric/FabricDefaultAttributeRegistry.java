package mchorse.blockbuster.fabric;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FabricDefaultAttributeRegistry
{
    static final Map<EntityType<? extends LivingEntity>, AttributeSupplier> QUEUE = new LinkedHashMap<>();

    private FabricDefaultAttributeRegistry()
    {}

    public static void register(EntityType<? extends LivingEntity> type, AttributeSupplier.Builder builder)
    {
        QUEUE.put(type, builder.build());
    }

    public static void register(EntityType<? extends LivingEntity> type, AttributeSupplier supplier)
    {
        QUEUE.put(type, supplier);
    }
}
