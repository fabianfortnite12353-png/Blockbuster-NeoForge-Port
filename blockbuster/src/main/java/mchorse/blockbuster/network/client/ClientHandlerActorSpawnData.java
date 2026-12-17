package mchorse.blockbuster.network.client;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.PacketActorSpawnData;
import mchorse.blockbuster.network.common.recording.PacketRequestFrames;
import mchorse.blockbuster.network.common.recording.actions.PacketRequestAction;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Mode;
import mchorse.blockbuster.recording.data.Record;
import mchorse.blockbuster.recording.scene.Replay;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public class ClientHandlerActorSpawnData extends ClientMessageHandler<PacketActorSpawnData>
{
    @Override
    public void run(LocalPlayer player, PacketActorSpawnData message)
    {
        if (player == null || player.level() == null)
        {
            return;
        }

        Entity entity = player.level().getEntity(message.id);

        if (!(entity instanceof EntityActor actor))
        {
            return;
        }

        actor.morph.setDirect(message.morph);
        actor.invisible = message.invisible;
        actor.enableBurning = message.enableBurning;
        actor.noPhysics = message.noClip;

        if (message.hasPlayback)
        {
            Replay replay = null;

            if (message.replayMorph != null)
            {
                replay = new Replay();
                replay.morph = message.replayMorph;
            }

            if (actor.playback == null)
            {
                Record record = ClientProxy.manager.getClient(message.filename);

                if (record != null)
                {
                    actor.playback = new RecordPlayer(record, Mode.FRAMES, actor);

                    record.applyPreviousMorph(actor, replay, message.tick - record.preDelay,
                        message.playing ? Record.MorphType.FORCE : Record.MorphType.PAUSE);
                }
                else
                {
                    actor.playback = new RecordPlayer(null, Mode.FRAMES, actor);

                    Dispatcher.sendToServer(new PacketRequestAction(message.filename, false));
                    Dispatcher.sendToServer(new PacketRequestFrames(actor.getId(), message.filename));
                }
            }

            actor.playback.tick = message.tick;
            actor.playback.playing = message.playing;
        }

        actor.setInvulnerable(message.invulnerable);
        actor.renderLast = message.renderLast;
    }
}
