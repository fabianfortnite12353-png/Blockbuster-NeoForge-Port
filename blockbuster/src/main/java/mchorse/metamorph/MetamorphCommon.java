package mchorse.metamorph;

import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.capabilities.render.MorphDimensionHandler;
import mchorse.metamorph.entity.EntityMorph;
import mchorse.metamorph.entity.SoundHandlerWiring;
import mchorse.vanilla_pack.MetamorphFactory;
import mchorse.blockbuster.fabric.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;

public final class MetamorphCommon
{
    public static EntityType<EntityMorph> MORPH;

    private MetamorphCommon()
    {}

    public static synchronized void registerContent()
    {
        if (MORPH != null)
        {
            return;
        }

        MORPH = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Metamorph.MOD_ID, "morph"),
            EntityType.Builder.<EntityMorph>of(
                    (type, world) -> new EntityMorph(type, world), MobCategory.MISC)
                .sized(EntityMorph.DEFAULT_SIZE.width(),
                    EntityMorph.DEFAULT_SIZE.height())
                .clientTrackingRange(4)
                .updateInterval(3)
                .build("metamorph:morph"));

        FabricDefaultAttributeRegistry.register(MORPH, LivingEntity.createLivingAttributes());
    }

    public static synchronized void init()
    {
        MorphDimensionHandler.install();

        SoundHandlerWiring.install();

        boolean present = MorphManager.INSTANCE.factories.stream()
            .anyMatch(f -> f instanceof MetamorphFactory);

        if (!present)
        {
            MorphManager.INSTANCE.factories.add(new MetamorphFactory());
        }
    }
}
