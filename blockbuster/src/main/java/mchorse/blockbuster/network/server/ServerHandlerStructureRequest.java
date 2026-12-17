package mchorse.blockbuster.network.server;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.structure.PacketStructure;
import mchorse.blockbuster.network.common.structure.PacketStructureRequest;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.LevelResource;

public class ServerHandlerStructureRequest extends ServerMessageHandler<PacketStructureRequest>
{
    public static Supplier<File> saveRoot;

    private static final String DEFAULT_NAMESPACE = "minecraft";

    public static List<String> getAllStructures()
    {
        Set<String> structures = new LinkedHashSet<String>();

        collectLegacy(structures);
        collectGenerated(structures);

        return new ArrayList<String>(structures);
    }

    private static void collectLegacy(Set<String> structures)
    {
        File files = getStructureFolder("");

        if (files == null || !files.isDirectory())
        {
            return;
        }

        File[] listed = files.listFiles();

        if (listed == null)
        {
            return;
        }

        for (File file : listed)
        {
            String name = file.getName();

            if (file.isFile() && name.endsWith(".nbt"))
            {
                structures.add(name.substring(0, name.lastIndexOf(".")));
            }
        }
    }

    private static void collectGenerated(Set<String> structures)
    {
        File[] namespaces = getGeneratedFolder().listFiles();

        if (namespaces == null)
        {
            return;
        }

        for (File namespace : namespaces)
        {
            File folder = new File(namespace, "structures");

            if (namespace.isDirectory() && folder.isDirectory())
            {
                collectTemplates(structures, folder, namespace.getName(), "");
            }
        }
    }

    private static void collectTemplates(Set<String> structures, File folder, String namespace, String prefix)
    {
        File[] listed = folder.listFiles();

        if (listed == null)
        {
            return;
        }

        for (File file : listed)
        {
            String name = file.getName();

            if (file.isDirectory())
            {
                collectTemplates(structures, file, namespace, prefix + name + "/");

                continue;
            }

            if (!file.isFile() || !name.endsWith(".nbt"))
            {
                continue;
            }

            String path = prefix + name.substring(0, name.lastIndexOf("."));

            structures.add(DEFAULT_NAMESPACE.equals(namespace) ? path : namespace + ":" + path);
        }
    }

    public static File getStructureFolder(String name)
    {
        File root = saveRoot == null ? null : saveRoot.get();

        String suffix = name.isEmpty() ? "" : "/" + name + ".nbt";
        File legacy = root == null ? new File("structures" + suffix) : new File(root, "structures" + suffix);

        if (name.isEmpty() || legacy.isFile())
        {
            return legacy;
        }

        File generated = getGeneratedFile(name);

        return generated == null ? legacy : generated;
    }

    public static File getGeneratedFolder()
    {
        File root = saveRoot == null ? null : saveRoot.get();

        return root == null ? new File("generated") : new File(root, "generated");
    }

    public static File getGeneratedFile(String name)
    {
        ResourceLocation id = ResourceLocation.tryParse(name);

        if (id == null)
        {
            return null;
        }

        return new File(getGeneratedFolder(), id.getNamespace() + "/structures/" + id.getPath() + ".nbt");
    }

    @Override
    public void run(ServerPlayer player, PacketStructureRequest message)
    {
        MinecraftServer server = player.getServer();

        if (server != null && saveRoot == null)
        {
            final MinecraftServer captured = server;

            saveRoot = () -> captured.getWorldPath(LevelResource.ROOT).toFile();
        }

        try
        {
            if (!message.name.isEmpty())
            {
                this.sendTemplate(player, message.name);

                return;
            }

            for (String struct : getAllStructures())
            {
                this.sendTemplate(player, struct);
            }
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to send structure template(s) for request \"{}\"", message.name, e);
        }
    }

    public void sendTemplate(ServerPlayer player, String key)
    {
        CompoundTag tag = this.loadTemplateTag(player, key);

        if (tag != null)
        {
            Dispatcher.sendTo(new PacketStructure(key, tag), player);
        }
    }

    private CompoundTag loadTemplateTag(ServerPlayer player, String key)
    {
        File file = getStructureFolder(key);

        if (file != null && file.isFile())
        {
            try
            {
                return NbtIo.readCompressed(file.toPath(), NbtAccounter.unlimitedHeap());
            }
            catch (Exception e)
            {
                Blockbuster.LOGGER.warn("Failed to read legacy structure file {}; falling back to vanilla template manager", file, e);
            }
        }

        MinecraftServer server = player.getServer();

        if (server == null)
        {
            return null;
        }

        StructureTemplateManager manager = server.getStructureManager();
        ResourceLocation id = ResourceLocation.tryParse(key);

        if (id == null)
        {
            return null;
        }

        StructureTemplate template = manager.get(id).orElse(null);

        if (template == null)
        {
            return null;
        }

        return template.save(new CompoundTag());
    }

    /**
     * Path helper exposed for tests / batch-4 wiring.
     */
    public static Path getStructureRootPath()
    {
        File root = saveRoot == null ? null : saveRoot.get();

        return root == null ? null : new File(root, "structures").toPath();
    }
}
