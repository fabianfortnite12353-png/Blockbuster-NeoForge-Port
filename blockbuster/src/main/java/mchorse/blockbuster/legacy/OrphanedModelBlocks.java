package mchorse.blockbuster.legacy;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.utils.BlockbusterPaths;
import mchorse.mclib.utils.AtomicWrite;
import mchorse.mclib.utils.Patterns;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;

public final class OrphanedModelBlocks
{
    /** Dump-format version. Bump only for a breaking change; readers accept older. */
    public static final int VERSION = 1;

    /** The registry id of the block a dumped tile entity belongs to. */
    public static final String BLOCK = Blockbuster.MOD_ID + ":model";

    public static final String PREFIX = "model_block_";

    private OrphanedModelBlocks()
    {}

    public static String dumpId(BlockPos pos)
    {
        return PREFIX + pos.getX() + "_" + pos.getY() + "_" + pos.getZ();
    }

    /** Whether {@code id} is a legal {@code .dat} filename ({@code Patterns.FILENAME}). */
    public static boolean isValidFilename(String id)
    {
        return id != null && !id.isEmpty() && Patterns.FILENAME.matcher(id).matches();
    }

    public static CompoundTag envelope(CompoundTag tileEntity, BlockPos pos)
    {
        CompoundTag root = new CompoundTag();

        root.putInt("Version", VERSION);
        root.putString("Block", BLOCK);
        root.putInt("X", pos.getX());
        root.putInt("Y", pos.getY());
        root.putInt("Z", pos.getZ());
        root.put("Data", tileEntity.copy());

        return root;
    }

    public static boolean write(Path saveRoot, String id, CompoundTag root) throws IOException
    {
        File file = BlockbusterPaths.modelBlocks(saveRoot, id);

        if (file.exists())
        {
            return false;
        }

        AtomicWrite.write(file, stream -> NbtIo.writeCompressed(root, stream));

        return true;
    }

    public static CompoundTag read(Path saveRoot, String id)
    {
        File file = BlockbusterPaths.modelBlocks(saveRoot, id);

        if (!file.isFile())
        {
            return null;
        }

        try (FileInputStream in = new FileInputStream(file))
        {
            return NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to read the model-block dump '" + id + "'", e);

            return null;
        }
    }

    /** Every dump id in the current world, for a future restore command / the GUI. */
    public static List<String> list(Path saveRoot)
    {
        return BlockbusterPaths.modelBlocks(saveRoot);
    }

    /** Convenience overload against the live world save root (null when no world). */
    public static List<String> list()
    {
        Path root = CommonProxy.saveRoot();

        return root == null ? List.of() : list(root);
    }
}
