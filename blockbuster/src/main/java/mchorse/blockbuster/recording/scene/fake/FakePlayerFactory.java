package mchorse.blockbuster.recording.scene.fake;

import java.util.UUID;

import com.mojang.authlib.GameProfile;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.capabilities.recording.IRecording;
import mchorse.blockbuster.capabilities.recording.Recording;
import mchorse.blockbuster.recording.scene.Replay;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.EntityMorph;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;

public class FakePlayerFactory
{
    public static final int ALL_MODEL_PARTS = 127;

    public static ServerPlayer create(ServerLevel world, Replay replay, int actorIndex)
    {
        if (world == null || world.getServer() == null)
        {
            Blockbuster.LOGGER.warn("Cannot create a fake player for replay '" + (replay == null ? "?" : replay.id) + "': no server world");

            return null;
        }

        try
        {
            GameProfile profile = createProfile(replay, actorIndex);
            ClientInformation options = createClientOptions(profile.getName());

            ServerPlayer player = new ServerPlayer(world.getServer(), world, profile, options);

            /* Attach a dead handler so nothing ever gets sent to a nonexistent
             * client. */
            player.connection = new FakePlayerNetworkHandler(player);

            player.updateOptions(options);

            IRecording recording = Recording.get(player);

            if (recording != null)
            {
                recording.setFakePlayer(true);
            }

            return player;
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to create a fake player for replay '" + (replay == null ? "?" : replay.id) + "'", e);

            return null;
        }
    }

    public static GameProfile createProfile(Replay replay, int actorIndex)
    {
        String name = replay == null || replay.name.isEmpty() ? "Player" : replay.name;
        GameProfile profile = new GameProfile(new UUID(0, actorIndex), name);

        if (replay != null && replay.isPlayerMorph())
        {
            GameProfile fromMorph = readMorphProfile(replay.morph);

            if (fromMorph != null)
            {
                profile = fromMorph;
            }
        }

        return profile;
    }

    private static GameProfile readMorphProfile(AbstractMorph morph)
    {
        return morph instanceof EntityMorph entity && entity.isPlayer() ? entity.profile : null;
    }

    public static ClientInformation createClientOptions(String name)
    {
        return new ClientInformation("en_US", 10, ChatVisiblity.FULL, true, ALL_MODEL_PARTS, HumanoidArm.RIGHT, false, true);
    }
}
