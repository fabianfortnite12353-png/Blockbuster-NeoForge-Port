package mchorse.blockbuster.utils;

import mchorse.blockbuster.aperture.CameraHandler;
import mchorse.blockbuster.capabilities.recording.IRecording;
import mchorse.blockbuster.capabilities.recording.Recording;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.mclib.utils.Interpolations;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import java.util.UUID;
import java.util.function.Supplier;

public class EntityUtils
{
    public static void sendStatusMessage(ServerPlayer player, Component message)
    {
        player.displayClientMessage(message, true);
    }

    public static String poseForEntity(LivingEntity entity)
    {
        return poseForEntity(entity.isPassenger(), entity.isFallFlying(), entity.isShiftKeyDown());
    }

    public static String poseForEntity(boolean riding, boolean flying, boolean sneaking)
    {
        if (riding)
        {
            return "riding";
        }

        if (flying)
        {
            return "flying";
        }

        if (sneaking)
        {
            return "sneaking";
        }

        return "standing";
    }

    public static Supplier<LivingEntity> clientPlayer = () -> null;

    public static float getRoll(LivingEntity entity, float partialTicks)
    {
        if (entity instanceof EntityActor actor)
        {
            return Interpolations.lerp(actor.prevRoll, actor.roll, partialTicks);
        }
        else if (entity != null && entity == clientPlayer.get())
        {
            return CameraHandler.getRoll(partialTicks);
        }

        return 0F;
    }

    public static Entity entityByUUID(Level world, UUID target)
    {
        if (target == null || !(world instanceof ServerLevel serverWorld))
        {
            return null;
        }

        return serverWorld.getEntity(target);
    }

    public static RecordPlayer getRecordPlayer(LivingEntity entity)
    {
        if (entity instanceof EntityActor actor)
        {
            return actor.playback;
        }
        else if (entity instanceof Player player)
        {
            IRecording record = Recording.get(player);

            return record == null ? null : record.getRecordPlayer();
        }

        return null;
    }

    public static void setRecordPlayer(LivingEntity entity, RecordPlayer player)
    {
        if (entity instanceof EntityActor actor)
        {
            actor.playback = player;
        }
        else if (entity instanceof Player playerEntity)
        {
            IRecording record = Recording.get(playerEntity);

            if (record != null)
            {
                record.setRecordPlayer(player);
            }
        }
    }
}
