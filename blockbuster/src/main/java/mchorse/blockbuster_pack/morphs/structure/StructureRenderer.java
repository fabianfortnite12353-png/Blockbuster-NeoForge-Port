package mchorse.blockbuster_pack.morphs.structure;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.LinkedHashMap;
import java.util.Map;

import mchorse.blockbuster_pack.morphs.StructureMorph;
import mchorse.blockbuster.fabric.EnvType;
import mchorse.blockbuster.fabric.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

@Environment(EnvType.CLIENT)
public class StructureRenderer
{
    /** Static, cross-renderer recursion guard for structure-in-structure TEs. */
    public static int renderTimes = 0;

    public StructureStatus status = StructureStatus.UNLOADED;
    public StructureData data;
    public FakeBlockRenderView world;
    public BlockPos size;

    /** Lazily instantiated block entities for TE rendering, keyed by position. */
    private final Map<BlockPos, BlockEntity> blockEntities = new LinkedHashMap<BlockPos, BlockEntity>();

    private final RandomSource random = RandomSource.create();

    public StructureRenderer()
    {}

    public StructureRenderer(StructureData data)
    {
        this.data = data;
        Vec3i s = data.size;
        this.size = new BlockPos(s.getX(), s.getY(), s.getZ());
        this.world = new FakeBlockRenderView(data);
        this.status = StructureStatus.LOADED;
    }

    public void render(PoseStack matrices, MultiBufferSource consumers, StructureMorph morph, int light, int overlay)
    {
        if (this.status != StructureStatus.LOADED || this.data == null)
        {
            return;
        }

        this.world.setLight(light);
        this.world.biome = resolveBiome(morph);

        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();

        int w = this.size.getX();
        int d = this.size.getZ();

        matrices.pushPose();
        matrices.translate(-w / 2.0F, 0.0F, -d / 2.0F);

        for (Map.Entry<BlockPos, BlockState> entry : this.data.blocks.entrySet())
        {
            BlockPos pos = entry.getKey();
            BlockState state = entry.getValue();

            FluidState fluid = state.getFluidState();

            if (!fluid.isEmpty())
            {
                this.renderFluid(dispatcher, matrices, consumers, pos, state, fluid);
            }

            if (state.getRenderShape() == RenderShape.INVISIBLE)
            {
                continue;
            }

            RenderType layer = ItemBlockRenderTypes.getChunkRenderType(state);
            VertexConsumer consumer = consumers.getBuffer(layer);

            matrices.pushPose();
            matrices.translate(pos.getX(), pos.getY(), pos.getZ());
            dispatcher.renderBatched(state, pos, this.world, matrices, consumer, true, this.random);
            matrices.popPose();
        }

        matrices.popPose();
    }

    private void renderFluid(BlockRenderDispatcher dispatcher, PoseStack matrices, MultiBufferSource consumers, BlockPos pos, BlockState state, FluidState fluid)
    {
        RenderType layer = ItemBlockRenderTypes.getRenderLayer(fluid);

        matrices.pushPose();
        matrices.translate(pos.getX() & ~15, pos.getY() & ~15, pos.getZ() & ~15);

        VertexConsumer consumer = new MatrixVertexConsumer(consumers.getBuffer(layer), matrices.last());

        dispatcher.renderLiquid(pos, this.world, consumer, state, fluid);
        matrices.popPose();
    }

    private static Biome resolveBiome(StructureMorph morph)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.level == null)
        {
            return null;
        }

        Registry<Biome> registry = mc.level.registryAccess().registryOrThrow(Registries.BIOME);
        Biome biome = registry.get(morph.getBiome());

        return biome == null ? registry.get(StructureMorph.DEFAULT_BIOME) : biome;
    }

    public void renderTEs(PoseStack matrices, MultiBufferSource consumers, StructureMorph morph, float tickDelta, int light, int overlay)
    {
        if (renderTimes >= 10 || this.data == null || this.data.blockEntities.isEmpty())
        {
            return;
        }

        renderTimes++;

        try
        {
            int w = this.size.getX();
            int d = this.size.getZ();

            Minecraft mc = Minecraft.getInstance();
            BlockEntityRenderDispatcher dispatcher = mc.getBlockEntityRenderDispatcher();

            for (Map.Entry<BlockPos, CompoundTag> entry : this.data.blockEntities.entrySet())
            {
                BlockPos pos = entry.getKey();
                BlockEntity te = this.blockEntities.get(pos);

                if (te == null)
                {
                    BlockState state = this.data.blocks.get(pos);

                    if (state == null)
                    {
                        continue;
                    }

                    te = BlockEntity.loadStatic(pos, state, entry.getValue(), mchorse.blockbuster.utils.RegistryHelper.provider());

                    if (te == null)
                    {
                        continue;
                    }

                    this.blockEntities.put(pos, te);
                }

                BlockEntityRenderer<BlockEntity> renderer = dispatcher.getRenderer(te);

                if (renderer == null)
                {
                    continue;
                }

                if (te.getLevel() != mc.level)
                {
                    te.setLevel(mc.level);
                }

                matrices.pushPose();
                /* Same bottom-center anchor as render()'s block loop. */
                matrices.translate(pos.getX() - w / 2.0, pos.getY(), pos.getZ() - d / 2.0);

                try
                {
                    renderer.render(te, tickDelta, matrices, consumers, light, overlay);
                }
                catch (Exception ignored)
                {
                }

                matrices.popPose();
            }
        }
        finally
        {
            renderTimes--;
        }
    }

    public void delete()
    {
        if (this.data != null)
        {
            this.data = null;
            this.world = null;
            this.blockEntities.clear();
            this.status = StructureStatus.UNLOADED;
        }
    }
}
