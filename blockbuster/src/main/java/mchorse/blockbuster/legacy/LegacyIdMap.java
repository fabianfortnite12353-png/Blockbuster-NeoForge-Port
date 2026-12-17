package mchorse.blockbuster.legacy;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.Gson;

import mchorse.blockbuster.Blockbuster;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class LegacyIdMap
{
    public static final BlockState PLACEHOLDER_BLOCK = Blocks.STONE.defaultBlockState();

    public static final Item PLACEHOLDER_ITEM = Items.BARRIER;

    private static final String RESOURCE = "/assets/blockbuster/legacy/flattening.json";

    private static final LegacyIdTable TABLE = load();

    /** Distinct "category:key" strings already warned about (warn-once). */
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private LegacyIdMap()
    {}

    private static LegacyIdTable load()
    {
        try (InputStream in = LegacyIdMap.class.getResourceAsStream(RESOURCE))
        {
            if (in == null)
            {
                Blockbuster.LOGGER.error("legacy flattening table {} not found on classpath; all legacy ids will degrade to placeholders", RESOURCE);

                return new LegacyIdTable();
            }

            LegacyIdTable table = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), LegacyIdTable.class);

            return table == null ? new LegacyIdTable() : table;
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.error("failed to parse legacy flattening table {}; all legacy ids will degrade to placeholders", RESOURCE, e);

            return new LegacyIdTable();
        }
    }

    public static BlockState blockState(String name, int meta)
    {
        String id = blockId(name, meta);
        Block block = resolveBlock(id);

        if (block == null)
        {
            warn("block", name + "@" + meta + (id == null ? "" : " (" + id + ")"));

            return PLACEHOLDER_BLOCK;
        }

        return block.defaultBlockState();
    }

    public static BlockState blockState(int numericId, int meta)
    {
        String name = TABLE.numericBlocks.get(Integer.toString(numericId));

        if (name == null)
        {
            warn("block#", numericId + "@" + meta);

            return PLACEHOLDER_BLOCK;
        }

        return blockState("minecraft:" + name, meta);
    }

    public static Item item(String name, int damage)
    {
        String id = itemId(name, damage);
        Item item = resolveItem(id);

        if (item == null)
        {
            warn("item", name + "@" + damage + (id == null ? "" : " (" + id + ")"));

            return PLACEHOLDER_ITEM;
        }

        return item;
    }

    public static Item item(int numericId, int damage)
    {
        String key = Integer.toString(numericId);
        String name = TABLE.numericItems.get(key);

        if (name == null)
        {
            name = TABLE.numericBlocks.get(key);
        }

        if (name == null)
        {
            warn("item#", numericId + "@" + damage);

            return PLACEHOLDER_ITEM;
        }

        return item("minecraft:" + name, damage);
    }

    public static ItemStack itemStack(String id, int count, int damage)
    {
        Item item = item(id, damage);
        ItemStack stack = new ItemStack(item, Math.max(1, count));

        if (stack.isDamageableItem() && damage > 0)
        {
            stack.setDamageValue(damage);
        }

        return stack;
    }

    public static ItemStack itemStack(CompoundTag legacy)
    {
        if (legacy == null || !legacy.contains("id", Tag.TAG_STRING))
        {
            return ItemStack.EMPTY;
        }

        if (legacy.contains("components", Tag.TAG_COMPOUND) && legacy.contains("count"))
        {
            ItemStack parsed = ItemStack.parse(mchorse.blockbuster.utils.RegistryHelper.provider(), legacy).orElse(null);

            if (parsed != null)
            {
                return parsed;
            }
        }

        String rawId = legacy.getString("id");

        if (rawId == null || rawId.trim().isEmpty())
        {
            return ItemStack.EMPTY;
        }

        int count = legacy.contains("Count") ? legacy.getByte("Count") : 1;
        int damage = legacy.contains("Damage") ? legacy.getShort("Damage") : 0;

        String flatId = itemId(rawId, damage);
        Item item = resolveItem(flatId);

        if (item == null)
        {
            warn("itemstack", rawId + "@" + damage + (flatId == null ? "" : " (" + flatId + ")"));

            item = PLACEHOLDER_ITEM;
        }

        ItemStack stack = new ItemStack(item, Math.max(1, count));

        if (legacy.contains("tag", Tag.TAG_COMPOUND))
        {
            CompoundTag legacyTag = legacy.getCompound("tag").copy();

            /* modern durability lived in tag.Damage; 1.21 keeps it in the DAMAGE component */
            if (legacyTag.contains("Damage", Tag.TAG_ANY_NUMERIC) && stack.isDamageableItem())
            {
                stack.setDamageValue(legacyTag.getInt("Damage"));
            }

            legacyTag.remove("Damage");

            if (!legacyTag.isEmpty())
            {
                mchorse.blockbuster.utils.StackNBT.set(stack, legacyTag);
            }
        }

        if (stack.isDamageableItem() && damage > 0)
        {
            stack.setDamageValue(damage);
        }

        return stack;
    }

    public static Item spawnEgg(String legacyEntityId)
    {
        String entity = entityId(legacyEntityId);

        if (entity != null)
        {
            Item item = resolveItem(entity + "_spawn_egg");

            if (item != null)
            {
                return item;
            }
        }

        warn("spawn_egg", String.valueOf(legacyEntityId));

        return PLACEHOLDER_ITEM;
    }

    public static Optional<EntityType<?>> entityType(String legacyId)
    {
        String id = entityId(legacyId);
        ResourceLocation rl = id == null ? null : ResourceLocation.tryParse(id);

        if (rl != null)
        {
            Optional<EntityType<?>> type = BuiltInRegistries.ENTITY_TYPE.getOptional(rl);

            if (type.isPresent())
            {
                return type;
            }
        }

        warn("entity", String.valueOf(legacyId) + (id == null ? "" : " (" + id + ")"));

        return Optional.empty();
    }

    public static String blockId(String name, int meta)
    {
        String registered = registeredModdedId(name, BuiltInRegistries.BLOCK);

        if (registered != null)
        {
            return registered;
        }

        String path = path(name);

        if (path == null)
        {
            return null;
        }

        String family = colorFamily(path, meta);

        if (family != null)
        {
            return family;
        }

        String wood = woodFamily(path, meta);

        if (wood != null)
        {
            return wood;
        }

        List<String> picks = TABLE.metaBlocks.get(path);

        if (picks != null)
        {
            return "minecraft:" + pick(meta, picks);
        }

        return "minecraft:" + TABLE.blockRenames.getOrDefault(path, path);
    }

    public static String itemId(String name, int damage)
    {
        String registered = registeredModdedId(name, BuiltInRegistries.ITEM);

        if (registered != null)
        {
            return registered;
        }

        String path = path(name);

        if (path == null)
        {
            return null;
        }

        String family = colorFamily(path, damage);

        if (family != null)
        {
            return family;
        }

        if (TABLE.nullItems.contains(path))
        {
            return null;
        }

        List<String> picks = TABLE.metaItems.get(path);

        if (picks != null)
        {
            return "minecraft:" + pick(damage, picks);
        }

        for (Map.Entry<String, String> entry : TABLE.itemPrefixes.entrySet())
        {
            if (path.startsWith(entry.getKey()))
            {
                return "minecraft:" + entry.getValue() + path.substring(entry.getKey().length());
            }
        }

        String wood = woodFamily(path, damage);

        if (wood != null)
        {
            return wood;
        }

        String renamed = TABLE.itemRenames.get(path);

        if (renamed == null)
        {
            renamed = TABLE.blockRenames.getOrDefault(path, path);
        }

        return "minecraft:" + renamed;
    }

    public static String entityId(String legacyId)
    {
        String path = path(legacyId);

        return path == null ? null : "minecraft:" + TABLE.entityRenames.getOrDefault(path, path);
    }

    /* ------------------------------------------------------------------ *
     *  Internals                                                          *
     * ------------------------------------------------------------------ */

    private static String path(String id)
    {
        if (id == null)
        {
            return null;
        }

        String trimmed = id.trim();

        if (trimmed.isEmpty())
        {
            return null;
        }

        int colon = trimmed.indexOf(':');

        if (colon < 0)
        {
            return trimmed.toLowerCase(Locale.ROOT);
        }

        return trimmed.startsWith("minecraft:") ? trimmed.substring(colon + 1).toLowerCase(Locale.ROOT) : null;
    }

    private static String registeredModdedId(String id, Registry<?> registry)
    {
        if (id == null)
        {
            return null;
        }

        String trimmed = id.trim().toLowerCase(Locale.ROOT);
        int colon = trimmed.indexOf(':');

        if (colon <= 0 || trimmed.startsWith("minecraft:"))
        {
            return null;
        }

        ResourceLocation rl = ResourceLocation.tryParse(trimmed);

        return rl != null && registry.containsKey(rl) ? trimmed : null;
    }

    private static String colorFamily(String path, int meta)
    {
        if (TABLE.colors.isEmpty())
        {
            return null;
        }

        String suffix = TABLE.colorFamilies.get(path);

        if (suffix != null)
        {
            return "minecraft:" + TABLE.colors.get(meta & 15) + suffix;
        }

        String dye = TABLE.dyeDamageFamilies.get(path);

        if (dye != null)
        {
            return "minecraft:" + TABLE.colors.get(15 - (meta & 15)) + dye;
        }

        return null;
    }

    private static String woodFamily(String path, int meta)
    {
        LegacyIdTable.WoodFamily family = TABLE.woodFamilies.get(path);

        if (family == null || TABLE.woods.isEmpty())
        {
            return null;
        }

        int index = family.base + (meta & family.mask);

        index = Math.min(index, family.clamp);
        index = Math.max(0, Math.min(index, TABLE.woods.size() - 1));

        return "minecraft:" + TABLE.woods.get(index) + family.suffix;
    }

    /** meta-indexed pick that clamps to the first entry on out-of-range. */
    private static String pick(int meta, List<String> names)
    {
        return meta >= 0 && meta < names.size() ? names.get(meta) : names.get(0);
    }

    private static Block resolveBlock(String id)
    {
        ResourceLocation rl = id == null ? null : ResourceLocation.tryParse(id);

        return rl != null ? BuiltInRegistries.BLOCK.getOptional(rl).orElse(null) : null;
    }

    private static Item resolveItem(String id)
    {
        ResourceLocation rl = id == null ? null : ResourceLocation.tryParse(id);

        return rl != null ? BuiltInRegistries.ITEM.getOptional(rl).orElse(null) : null;
    }

    private static void warn(String category, String key)
    {
        if (WARNED.add(category + ":" + key))
        {
            Blockbuster.LOGGER.warn("legacy {} \"{}\" has no mapping - using placeholder", category, key);
        }
    }
}
