package mchorse.aperture.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import mchorse.aperture.Aperture;
import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.CameraControl;
import mchorse.aperture.camera.CameraProfile;
import mchorse.aperture.camera.data.Position;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;

public class CameraCommands
{
    private static final String[] EMPTY = new String[0];

    public static void register()
    {
        NeoForge.EVENT_BUS.addListener(CameraCommands::registerCommands);
    }

    private static void registerCommands(RegisterClientCommandsEvent event)
    {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        String name = Aperture.cameraCommandName();

        dispatcher.register(Commands.literal(name)
            .then(sub("start", CameraCommands::start))
            .then(sub("stop", CameraCommands::stop))
            .then(sub("reload", CameraCommands::reload))
            .then(sub("to_tp", CameraCommands::toTP))
            .then(sub("step", CameraCommands::step))
            .then(sub("rotate", CameraCommands::rotate))
            .then(sub("roll", CameraCommands::roll))
            .then(sub("fov", CameraCommands::fov))
            .then(sub("default", CameraCommands::defaults)));

        dispatcher.register(Commands.literal("load_chunks")
            .executes(context ->
            {
                LoadChunks.run(context.getSource());

                return 1;
            }));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> sub(String literal, SubHandler handler)
    {
        return Commands.literal(literal)
            .executes(context ->
            {
                handler.run(context.getSource(), EMPTY);

                return 1;
            })
            .then(Commands.argument("args", StringArgumentType.greedyString())
                .executes(context ->
                {
                    handler.run(context.getSource(), StringArgumentType.getString(context, "args").split(" "));

                    return 1;
                }));
    }

    private interface SubHandler
    {
        void run(CommandSourceStack source, String[] args);
    }

    /* /camera start [tick] */
    private static void start(CommandSourceStack source, String[] args)
    {
        if (!ClientProxy.canUseCameraEditor())
        {
            return;
        }

        int tick = args.length == 0 || args[0].isEmpty() ? 0 : parseIntSafe(args[0], 0);

        ClientProxy.runner.start(ClientProxy.control.currentProfile, tick);
        source.sendSuccess(() -> Component.translatable("aperture.info.profile.start"), false);
    }

    /* /camera stop */
    private static void stop(CommandSourceStack source, String[] args)
    {
        if (!ClientProxy.canUseCameraEditor())
        {
            return;
        }

        ClientProxy.runner.stop();
        source.sendSuccess(() -> Component.translatable("aperture.info.profile.stop"), false);
    }

    private static void reload(CommandSourceStack source, String[] args)
    {
        ClientProxy.cameraEditor = null;
    }

    private static void toTP(CommandSourceStack source, String[] args)
    {
        CameraProfile profile = ClientProxy.control.currentProfile;

        if (profile == null)
        {
            source.sendSuccess(() -> Component.literal("No camera profile selected..."), false);
            return;
        }

        double[] origin = null;

        if (args.length >= 3)
        {
            origin = new double[] {parseDoubleSafe(args[0]), parseDoubleSafe(args[1]), parseDoubleSafe(args[2])};
        }

        Minecraft.getInstance().keyboardHandler.setClipboard(generateToTP(profile, origin));
        source.sendSuccess(() -> Component.literal("Copied the thing to your clipboard!"), false);
    }

    public static String generateToTP(CameraProfile profile, double[] origin)
    {
        Position position = new Position();
        Position first = new Position();
        StringBuilder tps = new StringBuilder();

        profile.applyProfile(0, 0F, first);

        for (int i = 0, c = (int) profile.getDuration(); i < c; i++)
        {
            profile.applyProfile(i, 0F, position);

            if (origin != null)
            {
                position.point.set(origin[0] + (position.point.x - first.point.x),
                    origin[1] + (position.point.y - first.point.y),
                    origin[2] + (position.point.z - first.point.z));
            }

            tps.append("tp @s[scores={var=").append(i + 1).append("}] ")
                .append(position.point.x).append(" ")
                .append(position.point.y).append(" ")
                .append(position.point.z).append(" ")
                .append(position.angle.yaw).append(" ")
                .append(position.angle.pitch).append("\n");
        }

        return tps.toString();
    }

    private static void step(CommandSourceStack source, String[] args)
    {
        if (!OpHelper.isPlayerOp())
        {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null)
        {
            return;
        }

        double x = args.length > 0 && !args[0].isEmpty() ? parseRelativeDouble(args[0], player.getX()) : player.getX();
        double y = args.length > 1 && !args[1].isEmpty() ? parseRelativeDouble(args[1], player.getY()) : player.getY();
        double z = args.length > 2 && !args[2].isEmpty() ? parseRelativeDouble(args[2], player.getZ()) : player.getZ();

        player.moveTo(x, y, z, player.getYRot(), player.getXRot());
        player.setDeltaMovement(0, 0, 0);
    }

    private static void rotate(CommandSourceStack source, String[] args)
    {
        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null)
        {
            return;
        }

        double x = args.length > 0 && !args[0].isEmpty() ? parseRelativeDouble(args[0], player.getYRot()) : player.getYRot();
        double y = args.length > 1 && !args[1].isEmpty() ? parseRelativeDouble(args[1], player.getXRot()) : player.getXRot();

        player.moveTo(player.getX(), player.getY(), player.getZ(), (float) x, (float) y);
        player.setDeltaMovement(0, 0, 0);

        ClientProxy.renderer.smooth.set((float) x, (float) y);
    }

    private static void roll(CommandSourceStack source, String[] args)
    {
        CameraControl control = ClientProxy.control;

        if (args.length == 0 || args[0].isEmpty())
        {
            source.sendSuccess(() -> Component.translatable("aperture.info.camera.roll", control.roll), false);
        }
        else
        {
            control.setRoll((float) parseDoubleSafe(args[0]));
        }
    }

    private static void fov(CommandSourceStack source, String[] args)
    {
        if (args.length == 0 || args[0].isEmpty())
        {
            source.sendSuccess(() -> Component.translatable("aperture.info.camera.fov", Aperture.currentFov.get()), false);
        }
        else
        {
            ClientProxy.control.setFOV((float) parseDoubleSafe(args[0]));
        }
    }

    private static void defaults(CommandSourceStack source, String[] args)
    {
        ClientProxy.control.resetRoll();
        ClientProxy.control.resetFOV();
    }

    public static double parseRelativeDouble(String input, double base)
    {
        if (input.equals("~"))
        {
            return base;
        }

        boolean relative = input.startsWith("~");
        String number = relative ? input.substring(1) : input;
        double value = Double.parseDouble(number);

        return relative ? base + value : value;
    }

    private static int parseIntSafe(String input, int min)
    {
        int value = Integer.parseInt(input);

        return Math.max(value, min);
    }

    private static double parseDoubleSafe(String input)
    {
        return Double.parseDouble(input);
    }
}
