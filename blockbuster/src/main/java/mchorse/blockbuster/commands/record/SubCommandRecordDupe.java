package mchorse.blockbuster.commands.record;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.commands.CommandRecord;
import mchorse.blockbuster.recording.RecordUtils;
import mchorse.blockbuster.recording.data.Record;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;

public class SubCommandRecordDupe extends SubCommandRecordBase
{
    @Override
    public String getName()
    {
        return "dupe";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.record.dupe";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}record {8}dupe{r} {7}<filename> <new_filename> [overwrite]{r}";
    }

    @Override
    public int getRequiredArgs()
    {
        return 2;
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        boolean overwrite = (args.length > 2) ? parseBoolean(args[2]) : false;

        if (RecordUtils.isReplayExists(args[1]) && !overwrite)
        {
            throw new CommandException("record.already_exists", args[1]);
        }

        try
        {
            Record record = CommandRecord.getRecord(args[0]).clone();

            record.filename = args[1];
            record.save(RecordUtils.replayFile(record.filename));

            CommonProxy.manager.records.put(args[1], record);
            Blockbuster.l10n.success(sender, "record.duped", args[0], args[1]);
        }
        catch (Exception e)
        {
            Blockbuster.l10n.error(sender, "record.couldnt_save", args[1]);
        }
    }
}
