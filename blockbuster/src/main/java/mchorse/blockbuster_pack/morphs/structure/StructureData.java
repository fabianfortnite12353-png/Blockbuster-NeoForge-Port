package mchorse.blockbuster_pack.morphs.structure;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class StructureData
{
    /** Bounding size of the structure (blocks). */
    public Vec3i size = Vec3i.ZERO;

    /** Non-air block states, keyed by their in-template position. */
    public final Map<BlockPos, BlockState> blocks = new LinkedHashMap<BlockPos, BlockState>();

    /** Block-entity NBT (the {@code nbt} sub-tag of a block entry), keyed by position. */
    public final Map<BlockPos, CompoundTag> blockEntities = new LinkedHashMap<BlockPos, CompoundTag>();

    public static StructureData parse(CompoundTag template)
    {
        return parse(template, BuiltInRegistries.BLOCK.asLookup());
    }

    public static StructureData parse(CompoundTag template, HolderGetter<Block> lookup)
    {
        StructureData data = new StructureData();

        if (template == null)
        {
            return data;
        }

        StructurePalette.translate(template);

        data.size = readVec3i(template.getList(StructureTemplate.SIZE_TAG, Tag.TAG_INT));

        ListTag palette = pickPalette(template);
        BlockState[] states = new BlockState[palette.size()];

        for (int i = 0; i < palette.size(); i++)
        {
            states[i] = NbtUtils.readBlockState(lookup, palette.getCompound(i));
        }

        ListTag blocks = template.getList(StructureTemplate.BLOCKS_TAG, Tag.TAG_COMPOUND);

        for (int i = 0; i < blocks.size(); i++)
        {
            CompoundTag entry = blocks.getCompound(i);

            if (!entry.contains(StructureTemplate.BLOCK_TAG_STATE) || !entry.contains(StructureTemplate.BLOCK_TAG_POS, Tag.TAG_LIST))
            {
                continue;
            }

            int index = entry.getInt(StructureTemplate.BLOCK_TAG_STATE);

            if (index < 0 || index >= states.length)
            {
                continue;
            }

            BlockState state = states[index];

            if (state == null || state.isAir())
            {
                continue;
            }

            BlockPos pos = readPos(entry.getList(StructureTemplate.BLOCK_TAG_POS, Tag.TAG_INT));

            data.blocks.put(pos, state);

            if (entry.contains(StructureTemplate.BLOCK_TAG_NBT, Tag.TAG_COMPOUND))
            {
                data.blockEntities.put(pos, entry.getCompound(StructureTemplate.BLOCK_TAG_NBT));
            }
        }

        return data;
    }

    /** Single {@code palette}, else the first of {@code palettes}, else empty. */
    private static ListTag pickPalette(CompoundTag template)
    {
        if (template.contains(StructureTemplate.PALETTE_TAG, Tag.TAG_LIST))
        {
            return template.getList(StructureTemplate.PALETTE_TAG, Tag.TAG_COMPOUND);
        }

        if (template.contains(StructureTemplate.PALETTE_LIST_TAG, Tag.TAG_LIST))
        {
            ListTag palettes = template.getList(StructureTemplate.PALETTE_LIST_TAG, Tag.TAG_LIST);

            if (!palettes.isEmpty())
            {
                return palettes.getList(0);
            }
        }

        return new ListTag();
    }

    private static Vec3i readVec3i(ListTag list)
    {
        if (list.size() < 3)
        {
            return Vec3i.ZERO;
        }

        return new Vec3i(list.getInt(0), list.getInt(1), list.getInt(2));
    }

    private static BlockPos readPos(ListTag list)
    {
        if (list.size() < 3)
        {
            return BlockPos.ZERO;
        }

        return new BlockPos(list.getInt(0), list.getInt(1), list.getInt(2));
    }
}
