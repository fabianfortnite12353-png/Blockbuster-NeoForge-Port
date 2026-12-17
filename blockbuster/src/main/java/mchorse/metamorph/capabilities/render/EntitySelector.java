package mchorse.metamorph.capabilities.render;

import mchorse.blockbuster.legacy.LegacyIdMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import java.util.function.Supplier;

public class EntitySelector
{
    public boolean enabled = true;
    public String name = "";
    public String type = "";
    public CompoundTag match;
    public CompoundTag morph;

    public boolean matches(LivingEntity target)
    {
        if (target == null || !this.enabled)
        {
            return false;
        }

        String nameTag = target.getName().getString();
        ResourceLocation entityName = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());

        if (entityName == null)
        {
            entityName = target instanceof Player
                ? ResourceLocation.parse("player")
                : ResourceLocation.tryParse("");
        }

        return this.matches(nameTag, entityName, () -> target.saveWithoutId(new CompoundTag()));
    }

    public boolean matches(String nameTag, ResourceLocation entityName, Supplier<CompoundTag> entityTag)
    {
        if (nameTag == null)
        {
            nameTag = "";
        }

        String n = this.name;
        String t = this.type;

        boolean negativeName = n.startsWith("!");
        boolean negativeType = t.startsWith("!");

        if (negativeName) n = n.substring(1);
        if (negativeType) t = t.substring(1);

        ResourceLocation rt = resolveType(t);

        boolean matchesName = this.name.isEmpty() || negativeName != nameTag.equals(n);
        boolean matchesType = this.type.equals("*") || negativeType != (entityName != null && entityName.equals(rt));

        if (matchesName && matchesType)
        {
            if (this.match != null && !this.match.isEmpty())
            {
                return this.match(entityTag.get());
            }

            return true;
        }

        return false;
    }

    public static ResourceLocation resolveType(String type)
    {
        if (type == null)
        {
            return null;
        }

        ResourceLocation direct = ResourceLocation.tryParse(type);

        if (direct != null && BuiltInRegistries.ENTITY_TYPE.containsKey(direct))
        {
            return direct;
        }

        if (!type.trim().isEmpty())
        {
            EntityType<?> mapped = LegacyIdMap.entityType(type).orElse(null);

            if (mapped != null)
            {
                return BuiltInRegistries.ENTITY_TYPE.getKey(mapped);
            }
        }

        return direct;
    }

    private boolean match(CompoundTag entityTag)
    {
        if (entityTag == null)
        {
            return false;
        }

        for (String key : this.match.getAllKeys())
        {
            Tag value = this.match.get(key);
            Tag entityValue = entityTag.get(key);

            if (value == null || !value.equals(entityValue))
            {
                return false;
            }
        }

        return true;
    }
}
