package mchorse.blockbuster.common.tileentity;

import io.netty.buffer.ByteBuf;
import java.nio.file.Path;
import javax.vecmath.Vector3d;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.client.render.IRenderLast;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.legacy.OrphanedModelBlocks;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.PacketModifyModelBlock;
import mchorse.blockbuster.recording.scene.Scene;
import mchorse.mclib.network.IByteBufSerializable;
import mchorse.metamorph.api.Morph;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityModel extends BlockEntity implements IByteBufSerializable, IRenderLast
{
    private static AbstractMorph DEFAULT_MORPH;

    public Morph morph = new Morph();
    public LivingEntity entity;

    private long lastModelUpdate;
    private TileEntityModelSettings settings = new TileEntityModelSettings();

    static
    {
        CompoundTag tag = new CompoundTag();

        tag.putString("Name", "blockbuster.fred");

        DEFAULT_MORPH = MorphManager.INSTANCE.morphFromNBT(tag);
    }

    public TileEntityModel()
    {
        this(BlockPos.ZERO, Blockbuster.MODEL_BLOCK.defaultBlockState());
    }

    public TileEntityModel(BlockPos pos, BlockState state)
    {
        super(Blockbuster.MODEL_BLOCK_TILE, pos, state);

        this.morph.setDirect(MorphUtils.copy(getDefaultMorph()));

        this.lastModelUpdate = Scene.lastUpdate;
    }

    /**
     * @return reference to this {@link #settings} object.
     */
    public TileEntityModelSettings getSettings()
    {
        return this.settings;
    }

    @Override
    public Vector3d getRenderLastPos(float partialTicks)
    {
        BlockPos blockPos = this.getBlockPos();

        return new Vector3d(
            blockPos.getX() + this.settings.getX(),
            blockPos.getY() + this.settings.getY(),
            blockPos.getZ() + this.settings.getZ());
    }

    public static AbstractMorph getDefaultMorph()
    {
        return DEFAULT_MORPH;
    }

    public void setMorph(AbstractMorph morph)
    {
        this.morph.set(morph);
        this.setChanged();
    }

    public void createEntity(Level world)
    {
        if (world == null)
        {
            return;
        }

        this.entity = new EntityActor(world);
        this.entity.setOnGround(true);
        this.updateEntity();
    }

    public void updateEntity()
    {
        if (this.entity == null)
        {
            return;
        }

        ItemStack[] slots = this.settings.getSlots();

        for (int i = 0; i < slots.length; i++)
        {
            this.entity.setItemSlot(EquipmentSlot.values()[i], slots[i]);
        }

        this.entity.setPos(
            this.worldPosition.getX() + this.settings.getX() + 0.5,
            this.worldPosition.getY() + this.settings.getY(),
            this.worldPosition.getZ() + this.settings.getZ() + 0.5);
    }

    public void update(Level world)
    {
        if (this.entity == null)
        {
            this.createEntity(world);
        }

        if (this.entity != null && this.settings.isEnabled())
        {
            this.entity.tickCount++;
            this.entity.setPos(
                this.worldPosition.getX() + this.settings.getX() + 0.5,
                this.worldPosition.getY() + this.settings.getY(),
                this.worldPosition.getZ() + this.settings.getZ() + 0.5);

            if (!this.morph.isEmpty())
            {
                this.morph.get().update(this.entity);
            }
        }

        if (this.lastModelUpdate < Scene.lastUpdate && !this.settings.isExcludeResetPlayback())
        {
            if (world instanceof ServerLevel serverWorld)
            {
                PacketModifyModelBlock message = new PacketModifyModelBlock(this.worldPosition, this);

                Dispatcher.sendToDimension(message, serverWorld);
            }

            this.lastModelUpdate = Scene.lastUpdate;
        }
    }

    public void copyData(TileEntityModel model, boolean merge)
    {
        this.settings.copy(model.settings);

        if (merge)
        {
            this.morph.set(model.morph.get());
        }
        else
        {
            this.morph.setDirect(model.morph.get());
        }

        this.updateEntity();
        this.setChanged();
    }

    /* NBT */

    @Override
    public void saveAdditional(CompoundTag compound, net.minecraft.core.HolderLookup.Provider registries)
    {
        this.settings.toNBT(compound);

        if (!this.morph.isEmpty())
        {
            compound.put("Morph", this.morph.toNBT());
        }
    }

    @Override
    public void loadAdditional(CompoundTag compound, net.minecraft.core.HolderLookup.Provider registries)
    {
        rescue(compound, this.worldPosition, this.getBlockState());

        this.settings.fromNBT(compound);

        if (compound.contains("Morph", Tag.TAG_COMPOUND))
        {
            this.morph.setDirect(MorphManager.INSTANCE.morphFromNBT(compound.getCompound("Morph")));
        }
    }

    public static final String[] ENVELOPE_KEYS = {"id", "x", "y", "z"};

    public enum Status
    {
        NOT_ORPHANED,

        NO_DESTINATION,

        NOTHING_TO_RESCUE,

        INVALID_ID,

        /** The payload was written to {@code model_blocks/model_block_x_y_z.dat}. */
        WRITTEN,

        KEPT_EXISTING,

        SAVE_FAILED
    }

    public record Rescue(Status status, String id, CompoundTag dump)
    {}

    public static Rescue rescue(CompoundTag compound, BlockPos pos, BlockState state)
    {
        if (compound == null || pos == null || state == null || state.hasBlockEntity())
        {
            return new Rescue(Status.NOT_ORPHANED, null, null);
        }

        Path saveRoot = CommonProxy.saveRoot();

        if (saveRoot == null)
        {
            return new Rescue(Status.NO_DESTINATION, null, null);
        }

        if (!hasModelData(compound))
        {
            return new Rescue(Status.NOTHING_TO_RESCUE, null, null);
        }

        String id = OrphanedModelBlocks.dumpId(pos);

        if (!OrphanedModelBlocks.isValidFilename(id))
        {
            Blockbuster.LOGGER.warn("Orphaned model block at {} maps to dump id '{}', which is not a legal"
                + " filename; not rescued.", pos, id);

            return new Rescue(Status.INVALID_ID, id, null);
        }

        CompoundTag dump = OrphanedModelBlocks.envelope(compound, pos);
        boolean written;

        try
        {
            written = OrphanedModelBlocks.write(saveRoot, id, dump);
        }
        catch (Exception e)
        {
            /* Never thrown: a failed rescue must not break chunk loading. */
            Blockbuster.LOGGER.warn("Failed to rescue the orphaned model block at " + pos
                + " into 'blockbuster/model_blocks/" + id + ".dat'", e);

            return new Rescue(Status.SAVE_FAILED, id, dump);
        }

        if (written)
        {
            Blockbuster.LOGGER.info("Rescued an orphaned model block at {} into"
                + " 'blockbuster/model_blocks/{}.dat'. The block itself did not survive the world upgrade,"
                + " so Minecraft is about to discard this block entity; its morph and settings are now in"
                + " that file instead.", pos, id);
        }
        else
        {
            Blockbuster.LOGGER.warn("Orphaned model block at {} maps to 'blockbuster/model_blocks/{}.dat',"
                + " which already exists - keeping the existing dump. (Re-loading the same chunk is a no-op;"
                + " two model blocks at the same coordinates in different dimensions collide here, because"
                + " the dump id carries no dimension.)", pos, id);
        }

        return new Rescue(written ? Status.WRITTEN : Status.KEPT_EXISTING, id, dump);
    }

    public static boolean hasModelData(CompoundTag compound)
    {
        for (String key : compound.getAllKeys())
        {
            boolean envelope = false;

            for (String skip : ENVELOPE_KEYS)
            {
                if (skip.equals(key))
                {
                    envelope = true;

                    break;
                }
            }

            if (!envelope)
            {
                return true;
            }
        }

        return false;
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries)
    {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /* Byte-buf sync (IByteBufSerializable) */

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.settings.fromBytes(buf);

        this.morph.setDirect(MorphUtils.morphFromBuf(new FriendlyByteBuf(buf)));
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        this.settings.toBytes(buf);

        MorphUtils.morphToBuf(new FriendlyByteBuf(buf), this.morph.get());
    }
}
