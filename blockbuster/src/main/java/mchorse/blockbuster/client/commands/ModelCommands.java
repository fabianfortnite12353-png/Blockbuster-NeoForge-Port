package mchorse.blockbuster.client.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.api.ModelPose;
import mchorse.blockbuster.api.StructureReloader;
import mchorse.blockbuster.client.ActorsPack;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.SkinConverter;
import mchorse.blockbuster.client.model.parsing.ModelExporter;
import mchorse.blockbuster.client.model.parsing.ModelExporterOBJ;
import mchorse.blockbuster.commands.model.CombineJob;
import mchorse.blockbuster.commands.model.ModelReportBuilder;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.PacketReloadModels;
import mchorse.blockbuster.utils.BlockbusterPaths;
import mchorse.blockbuster.utils.TextureUtils;
import mchorse.mclib.utils.files.GlobalTree;
import mchorse.mclib.utils.files.entries.AbstractEntry;
import mchorse.mclib.utils.files.entries.FolderEntry;
import mchorse.mclib.utils.resources.MultiResourceLocation;
import mchorse.mclib.utils.resources.ResourceLocation;
import mchorse.mclib.utils.resources.TextureProcessor;
import mchorse.metamorph.api.EntityUtils;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.imageio.ImageIO;

public class ModelCommands
{
    private static final String[] EMPTY = new String[0];

    public static void register()
    {
        NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event) -> registerCommands(event.getDispatcher()));
    }

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(Commands.literal("model")
            .then(sub("reload", ModelCommands::reload))
            .then(sub("report", ModelCommands::report))
            .then(sub("clear", ModelCommands::clear))
            .then(sub("combine", ModelCommands::combine))
            .then(sub("export", ModelCommands::export, ModelCommands::completeExport))
            .then(sub("export_obj", ModelCommands::exportObj, ModelCommands::completeExportObj))
            .then(sub("convert", ModelCommands::convert, ModelCommands::completeConvert))
            .then(sub("clear_structures", ModelCommands::clearStructures)));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> sub(String literal, SubHandler handler)
    {
        return sub(literal, handler, null);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> sub(String literal, SubHandler handler, TabCompleter completer)
    {
        RequiredArgumentBuilder<CommandSourceStack, String> args =
            Commands.argument("args", StringArgumentType.greedyString())
                .executes(context ->
                {
                    handler.run(context.getSource(), StringArgumentType.getString(context, "args").split(" "));

                    return 1;
                });

        if (completer != null)
        {
            args.suggests((context, builder) -> suggest(completer, builder));
        }

        return Commands.literal(literal)
            .executes(context ->
            {
                handler.run(context.getSource(), EMPTY);

                return 1;
            })
            .then(args);
    }

    private interface SubHandler
    {
        void run(CommandSourceStack source, String[] args);
    }

    private interface TabCompleter
    {
        List<String> complete(String[] args);
    }

    private static CompletableFuture<Suggestions> suggest(TabCompleter completer, SuggestionsBuilder builder)
    {
        String remaining = builder.getRemaining();
        /* -1 keeps the trailing "" that represents the token being typed */
        String[] args = remaining.isEmpty() ? new String[] {""} : remaining.split(" ", -1);

        SuggestionsBuilder offset = builder.createOffset(builder.getStart() + remaining.lastIndexOf(' ') + 1);
        String last = args[args.length - 1].toLowerCase();

        for (String completion : completer.complete(args))
        {
            if (completion.toLowerCase().startsWith(last))
            {
                offset.suggest(completion);
            }
        }

        return offset.buildFuture();
    }

    /* /model reload [force] */
    private static void reload(CommandSourceStack source, String[] args)
    {
        boolean force = args.length >= 1 && !args[0].isEmpty() && parseBoolean(args[0]);

        /* Reload models and skin locally, then ask the server to reload its
         * domain models (op-gated server side in ServerHandlerReloadModels). */
        CommonProxy.loadModels(force);

        Dispatcher.sendToServer(new PacketReloadModels(force));
    }

    /* /model report */
    private static void report(CommandSourceStack source, String[] args)
    {
        File models = BlockbusterPaths.models().toFile();
        String report = ModelReportBuilder.buildReport(models, CommonProxy.pack, ClientTextureRegistryOps.INSTANCE);

        Minecraft.getInstance().keyboardHandler.setClipboard(report);

        source.sendSystemMessage(Blockbuster.l10n.success("commands.model_report"));
    }

    /* /model clear [path] */
    private static void clear(CommandSourceStack source, String[] args)
    {
        String prefix = args.length == 0 ? "" : args[0];

        ClientTextureRegistryOps.INSTANCE.clearTextures(prefix);
    }

    /* /model combine <paths...> */
    private static void combine(CommandSourceStack source, String[] args)
    {
        if (args.length == 0 || args[0].isEmpty())
        {
            source.sendSystemMessage(Blockbuster.l10n.error("commands.combining_empty", 0));
            return;
        }

        List<FolderEntry> entries = CombineJob.resolve(args);

        if (entries.isEmpty())
        {
            source.sendSystemMessage(Blockbuster.l10n.error("commands.combining_empty", 0));
            return;
        }

        List<MultiResourceLocation> toExport = CombineJob.generate(entries);

        if (toExport.isEmpty())
        {
            source.sendSystemMessage(Blockbuster.l10n.error("commands.combining_folders_empty", 0));
            return;
        }

        source.sendSystemMessage(Blockbuster.l10n.info("commands.started_combining", toExport.size()));

        try
        {
            new Thread(new CombineThread(source, toExport)).start();
        }
        catch (Exception e)
        {}
    }

    /* /model export <entity_name> [entity_tag] */
    private static void export(CommandSourceStack source, String[] args)
    {
        if (args.length == 0 || args[0].isEmpty())
        {
            source.sendFailure(Blockbuster.l10n.error("model.export.wrong_type", ""));

            return;
        }

        String type = args[0];
        Entity entity = createEntity(type, Minecraft.getInstance().level);

        if (entity == null)
        {
            source.sendFailure(Blockbuster.l10n.error("model.export.wrong_type", type));

            return;
        }

        if (args.length > 1)
        {
            try
            {
                CompoundTag tag = new CompoundTag();

                entity.saveWithoutId(tag);
                tag.merge(TagParser.parseTag(String.join(" ", Arrays.copyOfRange(args, 1, args.length))));
                entity.load(tag);
            }
            catch (Exception e)
            {
                source.sendFailure(Component.translatable("metamorph.error.morph.nbt", e.getMessage()));

                return;
            }
        }

        EntityRenderer<?> render = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);

        if (!(render instanceof LivingEntityRenderer) || !(entity instanceof LivingEntity))
        {
            Blockbuster.LOGGER.warn("Can't export a model for " + type + ": no living entity renderer");
            source.sendFailure(Blockbuster.l10n.error("model.export.wrong_type", type));

            return;
        }

        /* Export the model */
        ModelExporter exporter = new ModelExporter((LivingEntity) entity, (LivingEntityRenderer<?, ?>) render);

        String output = exporter.exportJSON(type);
        File exportFolder = exportFolder();

        exportFolder.mkdirs();

        /* Save exported model */
        File destination = new File(exportFolder, sanitize(type) + ".json");

        try (PrintWriter writer = new PrintWriter(destination))
        {
            writer.print(output);
        }
        catch (Exception e)
        {
            source.sendFailure(Blockbuster.l10n.error("model.export.error_save"));

            return;
        }

        MutableComponent file = Component.literal(destination.getName());

        file.setStyle(file.getStyle()
            .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, destination.getAbsolutePath()))
            .withUnderlined(Boolean.TRUE));

        source.sendSystemMessage(Blockbuster.l10n.success("model.export.saved", type, file));
    }

    private static Entity createEntity(String type, Level world)
    {
        if (world == null)
        {
            return null;
        }

        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(type);

        if (id == null)
        {
            return null;
        }

        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);

        if (entityType == null)
        {
            return null;
        }

        try
        {
            return EntityUtils.createEntity(world, entityType);
        }
        catch (Exception e)
        {
            e.printStackTrace();

            return null;
        }
    }

    /* /model export_obj <model_name> [pose] */
    private static void exportObj(CommandSourceStack source, String[] args)
    {
        if (args.length == 0 || args[0].isEmpty())
        {
            source.sendFailure(Blockbuster.l10n.error("model.export.no_model", ""));

            return;
        }

        String modelName = args[0];
        ModelCustom model = ModelCustom.MODELS.get(modelName);

        if (model == null)
        {
            source.sendFailure(Blockbuster.l10n.error("model.export.no_model", modelName));

            return;
        }

        Model data = model.model;
        ModelPose pose = args.length >= 2 ? data.getPose(args[1]) : data.getPose("standing");
        String obj = new ModelExporterOBJ(data, pose).export(modelName);

        /* Save */
        String filename = sanitize(modelName);
        File exportFolder = exportFolder();
        File destination = new File(exportFolder, filename + ".obj");

        exportFolder.mkdirs();

        if (data.defaultTexture != null)
        {
            try
            {
                String mtl = "# MTL generated by Blockbuster (version " + Blockbuster.VERSION + ")\n\nnewmtl default\nKd 1.000000 1.000000 1.000000\nNi 1.000000\nd 1.000000\nillum 2\nmap_Kd " + filename + ".png";

                FileUtils.writeStringToFile(new File(exportFolder, filename + ".mtl"), mtl, StandardCharsets.UTF_8);
            }
            catch (Exception e)
            {}

            try
            {
                BufferedImage image = readTexture(Minecraft.getInstance(), data.defaultTexture);

                ImageIO.write(image, "png", new File(exportFolder, filename + ".png"));
            }
            catch (Exception e)
            {}
        }

        try
        {
            FileUtils.writeStringToFile(destination, obj, StandardCharsets.UTF_8);

            source.sendSystemMessage(Blockbuster.l10n.success("model.export.obj", modelName));
        }
        catch (Exception e)
        {
            e.printStackTrace();
            source.sendFailure(Blockbuster.l10n.error("model.export.obj", modelName));
        }
    }

    private static BufferedImage readTexture(Minecraft mc, ResourceLocation location) throws IOException
    {
        String domain = location.getResourceDomain();
        String path = location.getResourcePath();

        if (ActorsPack.handles(domain, path))
        {
            try (InputStream stream = ActorsPack.INSTANCE.open(domain, path))
            {
                return ImageIO.read(stream);
            }
        }

        try (InputStream stream = mc.getResourceManager().open(location.toIdentifier()))
        {
            return ImageIO.read(stream);
        }
    }

    /* /model convert <steve|fred> <skin> */
    private static void convert(CommandSourceStack source, String[] args)
    {
        if (args.length < 2 || args[0].isEmpty() || args[1].isEmpty())
        {
            source.sendFailure(Blockbuster.l10n.error("commands.convert_model", args.length == 0 ? "" : args[0]));

            return;
        }

        String model = args[0];
        String skin = String.join(" ", Arrays.copyOfRange(args, 1, args.length));

        if (!(model.equals("steve") || model.equals("fred")))
        {
            source.sendFailure(Blockbuster.l10n.error("commands.convert_model", model));

            return;
        }

        /* If extension or path exist, then it means we need to use the full path, not
         * not the shortened version... */
        String path = model + "/" + (skin.contains(".") || skin.contains("/") ? "skins/" + skin : skin);

        try
        {
            BufferedImage image;

            try (InputStream stream = ActorsPack.INSTANCE.open(ActorsPack.DOMAIN, path))
            {
                image = ImageIO.read(stream);
            }

            int w = image.getWidth();
            int h = image.getHeight();

            /* Check for correct aspect ratio */
            if (!SkinConverter.isValidAspect(w, h))
            {
                source.sendFailure(Blockbuster.l10n.error("commands.convert_skin_size", w, h));

                return;
            }

            BufferedImage target = SkinConverter.convert(image, model.equals("steve"));

            /* Set target to opposite model */
            String targetModel = model.equals("steve") ? "fred" : "steve";
            File file = new File(BlockbusterPaths.models().toFile(), targetModel + "/skins/" + skin);

            file.getParentFile().mkdirs();
            ImageIO.write(target, "png", file);

            target.flush();
            image.flush();
        }
        catch (Exception e)
        {
            e.printStackTrace();
            source.sendFailure(Blockbuster.l10n.error("commands.convert_skin", model, skin, String.valueOf(e.getMessage())));

            return;
        }

        source.sendSystemMessage(Blockbuster.l10n.success("commands.convert_skin", model, skin));
    }

    /* /model clear_structures */
    private static void clearStructures(CommandSourceStack source, String[] args)
    {
        StructureReloader.reload();
    }

    /* Tab completion */

    private static List<String> completeExport(String[] args)
    {
        if (args.length != 1)
        {
            return Collections.emptyList();
        }

        List<String> names = new ArrayList<String>();

        for (net.minecraft.resources.ResourceLocation id : BuiltInRegistries.ENTITY_TYPE.keySet())
        {
            names.add(id.toString());
        }

        return names;
    }

    private static List<String> completeExportObj(String[] args)
    {
        return args.length == 1 ? new ArrayList<String>(ModelCustom.MODELS.keySet()) : Collections.<String>emptyList();
    }

    private static List<String> completeConvert(String[] args)
    {
        if (args.length == 1)
        {
            return Arrays.asList("steve", "fred");
        }

        if (!Arrays.asList("steve", "fred").contains(args[0]))
        {
            return Collections.emptyList();
        }

        String skin = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        String path = ActorsPack.DOMAIN + "/" + args[0] + "/skins/" + skin;
        FolderEntry skins = GlobalTree.TREE.getByPath(path, null);
        String name = FilenameUtils.getBaseName(FilenameUtils.getPathNoEndSeparator(path));

        if (skins == null || !skins.title.equals(name))
        {
            return Collections.emptyList();
        }

        List<String> strings = new ArrayList<String>();
        String prefix = skin.contains("/") ? skin.substring(0, skin.lastIndexOf("/") + 1) : "";

        for (AbstractEntry entry : skins.getEntries())
        {
            if (entry.title.contains(".."))
            {
                continue;
            }

            strings.add(prefix + entry.title);
        }

        return strings;
    }

    private static File exportFolder()
    {
        return new File(BlockbusterPaths.configRoot().toFile(), "export");
    }

    private static String sanitize(String name)
    {
        return name.replaceAll("[^\\w\\d_-]", "_");
    }

    private static boolean parseBoolean(String input)
    {
        return input.equals("true") || input.equals("1");
    }

    public static class CombineThread implements Runnable
    {
        public final CommandSourceStack source;
        public final List<MultiResourceLocation> locations;

        public CombineThread(CommandSourceStack source, List<MultiResourceLocation> locations)
        {
            this.source = source;
            this.locations = locations;
        }

        @Override
        public void run()
        {
            int i = 0;

            for (MultiResourceLocation location : this.locations)
            {
                try
                {
                    BufferedImage image = TextureProcessor.process(location);
                    File folder = new File(BlockbusterPaths.configRoot().toFile(), "export");
                    File file = TextureUtils.getFirstAvailableFile(folder, "combined_" + i);

                    folder.mkdirs();
                    ImageIO.write(image, "png", file);

                    this.feedback(Blockbuster.l10n.info("commands.combined", i));

                    Thread.sleep(50);
                }
                catch (Exception e)
                {}

                i += 1;
            }

            this.feedback(Blockbuster.l10n.info("commands.finished_combining"));
        }

        private void feedback(Component message)
        {
            Minecraft.getInstance().execute(() -> this.source.sendSystemMessage(message));
        }
    }
}
