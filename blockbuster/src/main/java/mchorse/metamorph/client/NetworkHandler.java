package mchorse.metamorph.client;

import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphSettings;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.ForeignMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.blockbuster.fabric.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Function;

public class NetworkHandler
{
    public static final ResourceLocation CHANNEL = ResourceLocation.fromNamespaceAndPath(Metamorph.MOD_ID, "plugin_morph");

    public static final int MAX_PAYLOAD_BYTES = 1048576;

    public static void register()
    {
        ClientPlayNetworking.registerGlobalReceiver(CHANNEL, (client, handler, buf, responseSender) ->
        {
            String[] args = readPayload(buf);

            if (args == null)
            {
                return;
            }

            client.execute(new MorphRunnable(args));
        });
    }

    public static String[] readPayload(FriendlyByteBuf buf)
    {
        try
        {
            int length = buf.readableBytes();

            if (length > MAX_PAYLOAD_BYTES)
            {
                Metamorph.LOGGER.warn("{}: dropping a {} byte payload (limit {})", CHANNEL, length, MAX_PAYLOAD_BYTES);

                return null;
            }

            byte[] array = new byte[length];

            buf.readBytes(array);

            return new String(array, StandardCharsets.UTF_8).trim().split(" ");
        }
        catch (Exception e)
        {
            Metamorph.LOGGER.warn("{}: malformed payload - ignoring", CHANNEL, e);

            return null;
        }
    }

    public static Command parse(String[] args)
    {
        if (args == null || args.length == 0)
        {
            return null;
        }

        String target = args[0];

        if (args.length >= 3)
        {
            /* NBT re-joined from args[2..]: the payload is space-split, so an
             * SNBT compound containing spaces arrives as several tokens. */
            StringBuilder data = new StringBuilder(args[2]);

            for (int i = 3; i < args.length; i++)
            {
                data.append(" ").append(args[i]);
            }

            CompoundTag tag;

            try
            {
                tag = TagParser.parseTag(data.toString());
            }
            catch (Exception e)
            {
                Metamorph.LOGGER.warn("{}: unparsable morph NBT '{}' - ignoring", CHANNEL, data);

                return null;
            }

            tag.putString("Name", args[1]);

            return command(target, tag);
        }
        else if (args.length == 2)
        {
            CompoundTag tag = new CompoundTag();

            tag.putString("Name", args[1]);

            return command(target, tag);
        }

        return new Command(target, null);
    }

    public static void apply(Command command, Player player)
    {
        if (command == null || player == null)
        {
            return;
        }

        IMorphing morphing = Morphing.get(player);

        if (morphing == null)
        {
            return;
        }

        morphing.setCurrentMorph(command.morph, player, true);
    }

    public static <T> T findPlayer(List<? extends T> players, Function<T, String> name, String target)
    {
        if (players == null || target == null)
        {
            return null;
        }

        for (T player : players)
        {
            if (target.equals(name.apply(player)))
            {
                return player;
            }
        }

        return null;
    }

    private static Command command(String target, CompoundTag tag)
    {
        AbstractMorph morph = MorphManager.INSTANCE.morphFromNBT(tag);

        if (morph == null)
        {
            /* blacklisted, or no factory registered at all */
            Metamorph.LOGGER.warn("{}: morph '{}' is unavailable (blacklisted or unregistered) - ignoring", CHANNEL, tag.getString("Name"));

            return null;
        }

        if (morph instanceof ForeignMorph)
        {
            Metamorph.LOGGER.warn("{}: no factory claims morph '{}' - ignoring", CHANNEL, tag.getString("Name"));

            return null;
        }

        /* No fancy stuff or actions */
        morph.forceSettings(MorphSettings.DEFAULT);

        return new Command(target, morph);
    }

    public static class Command
    {
        public final String player;
        public final AbstractMorph morph;

        public Command(String player, AbstractMorph morph)
        {
            this.player = player;
            this.morph = morph;
        }

        public boolean isDemorph()
        {
            return this.morph == null;
        }
    }

    public static class MorphRunnable implements Runnable
    {
        public String[] args;

        public MorphRunnable(String[] args)
        {
            this.args = args;
        }

        @Override
        public void run()
        {
            Minecraft mc = Minecraft.getInstance();
            ClientLevel world = mc == null ? null : mc.level;

            if (world == null)
            {
                return;
            }

            Player player = findPlayer(world.players(), p -> p.getName().getString(), this.args[0]);

            if (player == null)
            {
                return;
            }

            apply(parse(this.args), player);
        }
    }
}
