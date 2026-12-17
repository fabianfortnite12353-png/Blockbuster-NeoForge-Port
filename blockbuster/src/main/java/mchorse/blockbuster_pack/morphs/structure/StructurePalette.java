package mchorse.blockbuster_pack.morphs.structure;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import mchorse.blockbuster.legacy.LegacyIdMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public final class StructurePalette
{
    private static final Map<String, Integer> DYE_META = new HashMap<String, Integer>();

    static
    {
        String[] order = {
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
        };

        for (int i = 0; i < order.length; i++)
        {
            DYE_META.put(order[i], i);
        }

        DYE_META.put("silver", 8);
    }

    private StructurePalette()
    {}

    public static CompoundTag translate(CompoundTag template)
    {
        if (template == null)
        {
            return null;
        }

        if (template.contains(StructureTemplate.PALETTE_TAG, Tag.TAG_LIST))
        {
            translatePalette(template.getList(StructureTemplate.PALETTE_TAG, Tag.TAG_COMPOUND));
        }

        if (template.contains(StructureTemplate.PALETTE_LIST_TAG, Tag.TAG_LIST))
        {
            ListTag palettes = template.getList(StructureTemplate.PALETTE_LIST_TAG, Tag.TAG_LIST);

            for (int i = 0; i < palettes.size(); i++)
            {
                translatePalette(palettes.getList(i));
            }
        }

        return template;
    }

    private static void translatePalette(ListTag palette)
    {
        for (int i = 0; i < palette.size(); i++)
        {
            translateState(palette.getCompound(i));
        }
    }

    private static void translateState(CompoundTag state)
    {
        if (!state.contains("Name", Tag.TAG_STRING))
        {
            return;
        }

        String name = state.getString("Name");

        if (isModernBlock(name))
        {
            return;
        }

        int meta = metaFromProperties(state);
        String flattened = LegacyIdMap.blockId(name, meta);

        if (flattened != null && isModernBlock(flattened))
        {
            state.putString("Name", flattened);
        }
    }

    private static boolean isModernBlock(String id)
    {
        ResourceLocation rl = ResourceLocation.tryParse(id);

        return rl != null && BuiltInRegistries.BLOCK.containsKey(rl);
    }

    private static int metaFromProperties(CompoundTag state)
    {
        if (!state.contains("Properties", Tag.TAG_COMPOUND))
        {
            return 0;
        }

        CompoundTag props = state.getCompound("Properties");

        if (props.contains("color", Tag.TAG_STRING))
        {
            Integer meta = DYE_META.get(props.getString("color").toLowerCase(Locale.ROOT));

            if (meta != null)
            {
                return meta;
            }
        }

        for (String key : new String[] {"variant", "type", "metadata", "damage"})
        {
            if (props.contains(key, Tag.TAG_STRING))
            {
                try
                {
                    return Integer.parseInt(props.getString(key).trim());
                }
                catch (NumberFormatException ignored)
                {
                }
            }
        }

        return 0;
    }
}
