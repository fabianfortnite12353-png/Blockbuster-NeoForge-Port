package mchorse.blockbuster.network.server;

import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.structure.PacketStructureList;
import mchorse.blockbuster.network.common.structure.PacketStructureListRequest;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;

public class ServerHandlerStructureListRequest extends ServerMessageHandler<PacketStructureListRequest>
{
    @Override
    public void run(ServerPlayer player, PacketStructureListRequest message)
    {
        if (ServerHandlerStructureRequest.saveRoot == null && player.getServer() != null)
        {
            final MinecraftServer server = player.getServer();

            ServerHandlerStructureRequest.saveRoot = () -> server.getWorldPath(LevelResource.ROOT).toFile();
        }

        Dispatcher.sendTo(new PacketStructureList(ServerHandlerStructureRequest.getAllStructures()), player);
    }
}
