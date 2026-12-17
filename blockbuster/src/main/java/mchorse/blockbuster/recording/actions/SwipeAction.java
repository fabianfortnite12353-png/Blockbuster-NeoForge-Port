package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.utils.EntityUtils;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;

public class SwipeAction extends Action
{
    public SwipeAction()
    {}

    @Override
    public void apply(LivingEntity actor)
    {
        RecordPlayer player = EntityUtils.getRecordPlayer(actor);

        actor.swing(InteractionHand.MAIN_HAND, true);

        if (player != null && player.realPlayer && player.actor instanceof ServerPlayer serverPlayer)
        {
            serverPlayer.connection.send(new ClientboundAnimatePacket(serverPlayer, ClientboundAnimatePacket.SWING_MAIN_HAND));
        }

        if (Blockbuster.actorSwishSwipe.get())
        {
            actor.level().playSound(null, actor.getX(), actor.getY(), actor.getZ(),
                SoundEvents.PLAYER_ATTACK_WEAK, actor.getSoundSource(), 1.0F, 1.0F);
        }
    }

    @Override
    public boolean isSafe()
    {
        return true;
    }
}
