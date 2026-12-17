package mchorse.blockbuster.commands.record;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.recording.RecordUtils;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.recording.data.Record;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class SubCommandRecordCreate extends SubCommandRecordBase
{
    @Override
    public String getName()
    {
        return "create";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.record.create";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}record {8}create{r} {7}<filename> <duration> [x] [y] [z] [yaw] [pitch]{r}";
    }

    @Override
    public int getRequiredArgs()
    {
        return 2;
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        String filename = args[0];

        try
        {
            Vec3 pos = sender.getPosition();
            Player player = sender.getEntity() instanceof Player ? (Player) sender.getEntity() : null;

            int duration = parseInt(args[1], 1, 100000);
            float yaw = player == null ? 0 : player.getYRot();
            float pitch = player == null ? 0 : player.getXRot();

            double x = args.length >= 3 ? parseDouble(pos.x, args[2], false) : pos.x;
            double y = args.length >= 4 ? parseDouble(pos.y, args[3], false) : pos.y;
            double z = args.length >= 5 ? parseDouble(pos.z, args[4], false) : pos.z;
            yaw = args.length >= 6 ? (float) parseDouble(yaw, args[5], false) : yaw;
            pitch = args.length >= 7 ? (float) parseDouble(pitch, args[6], false) : pitch;

            Record record = this.generateProfile(player, filename, duration, x, y, z, yaw, pitch);

            CommonProxy.manager.records.put(filename, record);
            RecordUtils.saveRecord(record);

            Blockbuster.l10n.success(sender, "record.create", filename, duration);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            Blockbuster.l10n.error(sender, "record.couldnt_save", filename);
        }
    }

    private Record generateProfile(Player player, String filename, int duration, double x, double y, double z, float yaw, float pitch)
    {
        Record record = new Record(filename);
        Frame original = new Frame();

        if (player != null)
        {
            original.fromPlayer(player);
        }

        original.x = x;
        original.y = y;
        original.z = z;
        original.yaw = original.yawHead = original.bodyYaw = yaw;
        original.pitch = pitch;
        original.hasBodyYaw = true;

        for (int i = 0; i <= duration; i++)
        {
            record.frames.add(original.copy());
            record.actions.add(null);
        }

        return record;
    }
}
