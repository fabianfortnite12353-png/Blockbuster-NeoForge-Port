package mchorse.blockbuster.commands.record;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.commands.CommandRecord;
import mchorse.blockbuster.recording.RecordUtils;
import mchorse.blockbuster.recording.actions.Action;
import mchorse.blockbuster.recording.actions.SwipeAction;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.recording.data.Record;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;
import java.util.List;

public class SubCommandRecordCalculateBodyYaw extends SubCommandRecordBase
{
    @Override
    public String getName()
    {
        return "calculate_body_yaw";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.record.calculate_body_yaw";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}record {8}calculate_body_yaw{r} {7}<filename>{r}";
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        String filename = args[0];
        Record record = CommandRecord.getRecord(filename);
        Frame prev = null;
        float renderYawOffset = 0;
        int swingProgress = 0;

        for (int i = 0, c = record.frames.size(); i < c; i++)
        {
            Frame frame = record.frames.get(i);
            List<Action> actions = record.getActions(i);

            if (actions != null)
            {
                for (Action action : actions)
                {
                    if (action instanceof SwipeAction)
                    {
                        swingProgress = 6;
                    }
                }
            }

            if (prev == null)
            {
                prev = frame;
                renderYawOffset = prev.yaw;
            }

            double dx = frame.x - prev.x;
            double dz = frame.z - prev.z;
            float distSq = (float) (dx * dx + dz * dz);
            float tempRenderyawOffset = renderYawOffset;

            if (distSq > 0.0025000002F)
            {
                float f1 = (float) Mth.atan2(dz, dx) * (180F / (float) Math.PI) - 90.0F;
                float f2 = Mth.abs(Mth.wrapDegrees(frame.yaw) - f1);

                if (95.0F < f2 && f2 < 265.0F)
                {
                    tempRenderyawOffset = f1 - 180.0F;
                }
                else
                {
                    tempRenderyawOffset = f1;
                }
            }

            if (swingProgress > 0)
            {
                renderYawOffset = frame.yaw;
            }

            float coolBob = Mth.wrapDegrees(tempRenderyawOffset - renderYawOffset);
            renderYawOffset += coolBob * 0.3F;
            float anotherCoolBob = Mth.wrapDegrees(frame.yaw - renderYawOffset);

            if (anotherCoolBob < -75.0F)
            {
                anotherCoolBob = -75.0F;
            }

            if (anotherCoolBob >= 75.0F)
            {
                anotherCoolBob = 75.0F;
            }

            renderYawOffset = frame.yaw - anotherCoolBob;

            if (anotherCoolBob * anotherCoolBob > 2500.0F)
            {
                renderYawOffset += anotherCoolBob * 0.2F;
            }

            frame.hasBodyYaw = true;
            frame.bodyYaw = renderYawOffset;

            prev = frame;
            swingProgress--;
        }

        RecordUtils.dirtyRecord(record);

        Blockbuster.l10n.success(sender, "record.calculate_body_yaw", filename);
    }
}
