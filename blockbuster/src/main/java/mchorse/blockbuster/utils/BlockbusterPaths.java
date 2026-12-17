package mchorse.blockbuster.utils;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.fabric.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public final class BlockbusterPaths
{
    /* World-relative folder names (the single source for these string literals). */

    public static final String RECORDS_FOLDER = "blockbuster/records";

    public static final String SCENES_FOLDER = "blockbuster/scenes";

    public static final String WORLD_MODELS_FOLDER = "blockbuster/models";

    public static final String MODEL_BLOCKS_FOLDER = "blockbuster/model_blocks";

    public static final String CAMERAS_FOLDER = "aperture/cameras";

    public static Supplier<String> extraModelFolderPath = () -> Blockbuster.modelFolderPath.get();

    private BlockbusterPaths()
    {}

    public static Path configRoot()
    {
        return FabricLoader.getInstance().getConfigDir().resolve("blockbuster");
    }

    public static Path models()
    {
        return configRoot().resolve("models");
    }

    public static Path particles()
    {
        return models().resolve("particles");
    }

    public static Path audio()
    {
        return configRoot().resolve("audio");
    }

    public static Path skins()
    {
        return configRoot().resolve("skins");
    }

    public static Optional<Path> extraModelFolder()
    {
        String path = extraModelFolderPath.get();

        return path == null || path.isEmpty() ? Optional.empty() : Optional.of(Path.of(path));
    }

    public static List<Path> firstRunClientFolders()
    {
        Path root = configRoot();
        List<Path> folders = new ArrayList<>();

        folders.add(skins());
        folders.add(root.resolve("models/steve/skins"));
        folders.add(root.resolve("models/alex/skins"));
        folders.add(root.resolve("models/fred/skins"));
        folders.add(root.resolve("models/image/skins"));
        folders.add(root.resolve("models/cape/skins"));
        folders.add(root.resolve("models/eyes/3.0/skins"));

        return folders;
    }

    public static Path defaultSkinFolder()
    {
        return models().resolve("image/skins");
    }

    public static final String DEFAULT_SKIN_RESOURCE = "/assets/blockbuster/textures/gui/icon.png";

    public static void copyDefaultSkin()
    {
        copyDefaultSkin(defaultSkinFolder().resolve("default.png").toFile());
    }

    public static void copyDefaultSkin(File target)
    {
        if (target.exists())
        {
            return;
        }

        target.getParentFile().mkdirs();

        try (InputStream in = BlockbusterPaths.class.getResourceAsStream(DEFAULT_SKIN_RESOURCE))
        {
            if (in != null)
            {
                Files.copy(in, target.toPath());
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public static List<Path> createClientFolders()
    {
        List<Path> folders = firstRunClientFolders();

        for (Path folder : folders)
        {
            folder.toFile().mkdirs();
        }

        return folders;
    }

    public static Path worldRoot(MinecraftServer server)
    {
        return server.getWorldPath(LevelResource.ROOT).normalize();
    }

    public static File records(MinecraftServer server, String filename)
    {
        return records(worldRoot(server), filename);
    }

    public static List<String> records(MinecraftServer server)
    {
        return records(worldRoot(server));
    }

    public static File records(Path saveRoot, String filename)
    {
        return serverFile(saveRoot, RECORDS_FOLDER, filename);
    }

    public static List<String> records(Path saveRoot)
    {
        return serverFiles(saveRoot, RECORDS_FOLDER);
    }

    public static File recordsFolder(Path saveRoot)
    {
        return saveRoot.resolve(RECORDS_FOLDER).toFile();
    }

    public static File scenes(MinecraftServer server, String filename)
    {
        return scenes(worldRoot(server), filename);
    }

    public static List<String> scenes(MinecraftServer server)
    {
        return scenes(worldRoot(server));
    }

    public static File scenes(Path saveRoot, String filename)
    {
        return serverFile(saveRoot, SCENES_FOLDER, filename);
    }

    public static List<String> scenes(Path saveRoot)
    {
        return serverFiles(saveRoot, SCENES_FOLDER);
    }

    public static File modelBlocks(Path saveRoot, String filename)
    {
        return serverFile(saveRoot, MODEL_BLOCKS_FOLDER, filename);
    }

    public static List<String> modelBlocks(Path saveRoot)
    {
        return serverFiles(saveRoot, MODEL_BLOCKS_FOLDER);
    }

    public static File modelBlocks(MinecraftServer server, String filename)
    {
        return modelBlocks(worldRoot(server), filename);
    }

    public static List<String> modelBlocks(MinecraftServer server)
    {
        return modelBlocks(worldRoot(server));
    }

    public static Path worldModels(MinecraftServer server)
    {
        return worldModels(worldRoot(server));
    }

    public static Path worldModels(Path saveRoot)
    {
        return saveRoot.resolve(WORLD_MODELS_FOLDER);
    }

    public static Path cameras(Path saveRoot)
    {
        return saveRoot.resolve(CAMERAS_FOLDER);
    }

    public static Path cameras(MinecraftServer server)
    {
        return cameras(worldRoot(server));
    }

    public static File cameraFile(Path saveRoot, String filename)
    {
        File file = cameras(saveRoot).toFile();

        if (!file.exists())
        {
            file.mkdirs();
        }

        return new File(file, filename + ".json");
    }

    public static String builtinRecordResource(String filename)
    {
        return "/assets/blockbuster/records/" + filename + ".dat";
    }

    public static File serverFile(Path saveRoot, String folder, String filename)
    {
        File file = saveRoot.resolve(folder).toFile();

        if (!file.exists())
        {
            file.mkdirs();
        }

        return new File(file, filename + ".dat");
    }

    public static List<String> serverFiles(Path saveRoot, String folder)
    {
        List<String> files = new ArrayList<>();
        File[] children = saveRoot.resolve(folder).toFile().listFiles();

        if (children == null)
        {
            return files;
        }

        for (File file : children)
        {
            String name = file.getName();

            if (file.isFile() && name.endsWith(".dat"))
            {
                files.add(name.substring(0, name.lastIndexOf(".")));
            }
        }

        return files;
    }
}
