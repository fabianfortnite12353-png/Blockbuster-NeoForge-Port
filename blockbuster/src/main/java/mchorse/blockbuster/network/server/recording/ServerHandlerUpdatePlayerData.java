package mchorse.blockbuster.network.server.recording;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.network.common.recording.PacketUpdatePlayerData;
import mchorse.blockbuster.recording.MPMHelper;
import mchorse.blockbuster.recording.data.Record;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

public class ServerHandlerUpdatePlayerData extends ServerMessageHandler<PacketUpdatePlayerData>
{
    @Override
    public void run(ServerPlayer player, PacketUpdatePlayerData message)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        Record record = null;

        try
        {
            record = CommonProxy.manager.get(message.record);
        }
        catch (Exception e)
        {}

        if (record == null)
        {
            Blockbuster.l10n.error(player, "record.not_exist", message.record);

            return;
        }

        CompoundTag tag = new CompoundTag();

        player.addAdditionalSaveData(tag);
        record.playerData = tag;

        if (MPMHelper.isLoaded())
        {
            tag = MPMHelper.getMPMData(player);

            if (tag != null)
            {
                record.playerData.put("MPMData", tag);
            }
        }

        record.dirty = true;
        record.resetUnload();
    }
}
