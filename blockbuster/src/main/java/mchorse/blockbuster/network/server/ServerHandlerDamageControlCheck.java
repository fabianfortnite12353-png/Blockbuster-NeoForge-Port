package mchorse.blockbuster.network.server;

import java.util.Map;

import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.network.common.PacketDamageControlCheck;
import mchorse.blockbuster.recording.capturing.DamageControl;
import mchorse.blockbuster.recording.capturing.DamageControl.BlockEntry;
import mchorse.blockbuster.recording.scene.Scene;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ServerHandlerDamageControlCheck extends ServerMessageHandler<PacketDamageControlCheck>
{
    @Override
    public void run(ServerPlayer player, PacketDamageControlCheck packet)
    {
        if (packet.pointPos != null && !player.level().getBlockState(packet.pointPos).isAir())
        {
            Scene target = null;

            for (Map.Entry<Object, DamageControl> entry : CommonProxy.damage.damage.entrySet())
            {
                if (!(entry.getKey() instanceof Scene))
                {
                    continue;
                }

                DamageControl control = entry.getValue();

                for (BlockEntry block : control.blocks)
                {
                    if (block.pos.equals(packet.pointPos))
                    {
                        target = (Scene) entry.getKey();
                        break;
                    }
                }

                if (target != null)
                {
                    break;
                }

                double x = Math.abs(control.target.getX() - (double) packet.pointPos.getX());
                double y = Math.abs(control.target.getY() - (double) packet.pointPos.getY());
                double z = Math.abs(control.target.getZ() - (double) packet.pointPos.getZ());

                if (x <= control.maxDistance && y <= control.maxDistance && z <= control.maxDistance)
                {
                    target = (Scene) entry.getKey();
                    break;
                }
            }

            if (target != null)
            {
                player.displayClientMessage(Component.translatable(
                    "blockbuster.info.damage_control.message", target.getId()), true);
            }
        }
    }
}
