package mchorse.blockbuster.common.tileentity;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.recording.scene.Scene;
import mchorse.blockbuster.recording.scene.SceneManager;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityDirector extends BlockEntity
{
    public static final String[] SCENE_KEYS = {
        "Actors", "Loops", "Title", "StartCommand", "StopCommand", "Audio", "AudioShift"
    };

    public static final String PAYLOAD_KEY = "Actors";

    public TileEntityDirector(BlockPos pos, BlockState state)
    {
        super(Blockbuster.DIRECTOR_TILE, pos, state);
    }

    @Override
    public void loadAdditional(CompoundTag compound, net.minecraft.core.HolderLookup.Provider registries)
    {
        super.loadAdditional(compound, registries);

        rescue(compound, this.worldPosition);
    }

    public enum Status
    {
        /** No {@code Actors} key: an ordinary post-2.x director TE. Nothing to do. */
        NO_PAYLOAD,

        MALFORMED,

        INVALID_ID,

        /** The payload was written to {@code scenes/director_block_x_y_z.dat}. */
        WRITTEN,

        KEPT_EXISTING,

        SAVE_FAILED
    }

    public record Rescue(Status status, String id, CompoundTag payload, Scene scene)
    {}

    public static String sceneId(BlockPos pos)
    {
        return "director_block_" + pos.getX() + "_" + pos.getY() + "_" + pos.getZ();
    }

    public static Rescue rescue(CompoundTag compound, BlockPos pos)
    {
        /* At least the data wouldn't be lost */
        if (compound == null || !compound.contains(PAYLOAD_KEY))
        {
            return new Rescue(Status.NO_PAYLOAD, null, null, null);
        }

        String id = sceneId(pos);

        if (!isReadablePayload(compound))
        {
            Blockbuster.LOGGER.warn("Director block at {} carries an '{}' tag that is not a list of compounds"
                + " ({}); its data is left in the chunk untouched rather than rescued into a degraded"
                + " scene file.", pos, PAYLOAD_KEY, describe(compound.get(PAYLOAD_KEY)));

            return new Rescue(Status.MALFORMED, id, null, null);
        }

        if (!SceneManager.isValidFilename(id))
        {
            Blockbuster.LOGGER.warn("Director block at {} maps to scene id '{}', which is not a legal scene"
                + " filename; not rescued.", pos, id);

            return new Rescue(Status.INVALID_ID, id, null, null);
        }

        CompoundTag payload = payload(compound);
        Scene scene = new Scene();

        scene.fromNBT(payload);
        scene.setId(id);

        Status status;

        try
        {
            status = CommonProxy.scenes.rescue(id, payload) ? Status.WRITTEN : Status.KEPT_EXISTING;
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to rescue the director block at " + pos + " into scene '" + id + "'", e);

            return new Rescue(Status.SAVE_FAILED, id, payload, scene);
        }

        if (status == Status.WRITTEN)
        {
            Blockbuster.LOGGER.info("Rescued the legacy director block at {} into scene '{}' ({} actor(s)).",
                pos, id, scene.replays.size());
        }
        else
        {
            Blockbuster.LOGGER.warn("Legacy director block at {} maps to scene '{}', which already exists -"
                + " keeping the existing scene file. (Re-loading the same chunk is a no-op; two director"
                + " blocks at the same coordinates in different dimensions collide here, because the legacy"
                + " scene id carries no dimension.)", pos, id);
        }

        return new Rescue(status, id, payload, scene);
    }

    public static Scene migrate(CompoundTag compound, BlockPos pos)
    {
        return rescue(compound, pos).scene();
    }

    private static boolean isReadablePayload(CompoundTag compound)
    {
        Tag actors = compound.get(PAYLOAD_KEY);

        if (!(actors instanceof ListTag list))
        {
            return false;
        }

        return list.isEmpty() || list.getElementType() == Tag.TAG_COMPOUND;
    }

    public static CompoundTag payload(CompoundTag compound)
    {
        CompoundTag payload = new CompoundTag();

        for (String key : SCENE_KEYS)
        {
            Tag value = compound.get(key);

            if (value != null)
            {
                payload.put(key, value.copy());
            }
        }

        return payload;
    }

    private static String describe(Tag element)
    {
        return element == null ? "absent" : element.getType().getName();
    }
}
