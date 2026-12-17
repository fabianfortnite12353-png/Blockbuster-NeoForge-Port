package mchorse.blockbuster.recording.capturing;

import java.util.Objects;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.aperture.CameraHandler;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.PacketDamageControlCheck;
import mchorse.blockbuster.recording.RecordRecorder;
import mchorse.blockbuster.fabric.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class FrameHandler
{
    private static FrameHandler instance;

    private BlockPos last = null;

    public static void install()
    {
        if (instance != null)
        {
            return;
        }

        instance = new FrameHandler();

        ClientTickEvents.END_CLIENT_TICK.register(instance::onPlayerTick);
    }

    /** The installed handler, or {@code null} before {@link #install()}. */
    public static FrameHandler get()
    {
        return instance;
    }

    public void onPlayerTick(Minecraft mc)
    {
        if (mc == null)
        {
            return;
        }

        LocalPlayer player = mc.player;

        if (player == null)
        {
            return;
        }

        this.tick(player, ClientProxy.manager.recorders.get(player), mc.isPaused(), mc.hitResult);
    }

    public void tick(Player player, RecordRecorder recorder, boolean paused, HitResult target)
    {
        if (paused)
        {
            return;
        }

        if (recorder != null)
        {
            recorder.record(player);
        }

        if (Blockbuster.damageControlMessage.get() && !CameraHandler.isCameraEditorOpen())
        {
            this.probe(targetBlock(target));
        }
    }

    public boolean probe(BlockPos pos)
    {
        if (pos == null)
        {
            this.last = null;

            return false;
        }

        boolean changed = !Objects.equals(this.last, pos);

        if (changed)
        {
            Dispatcher.sendToServer(new PacketDamageControlCheck(pos));
        }

        this.last = pos;

        return changed;
    }

    public static BlockPos targetBlock(HitResult target)
    {
        if (target instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK)
        {
            return hit.getBlockPos();
        }

        return null;
    }

    public BlockPos getLast()
    {
        return this.last;
    }
}
