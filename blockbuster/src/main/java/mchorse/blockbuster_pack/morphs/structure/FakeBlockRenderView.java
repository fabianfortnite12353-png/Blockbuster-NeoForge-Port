package mchorse.blockbuster_pack.morphs.structure;

import mchorse.blockbuster.fabric.EnvType;
import mchorse.blockbuster.fabric.Environment;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

@Environment(EnvType.CLIENT)
public class FakeBlockRenderView implements BlockAndTintGetter
{
    private final StructureData data;

    /** Biome used for colour resolution; null bakes untinted. */
    public Biome biome;

    /** Light levels the next bake reports, set per frame from the caller's packed light. */
    private int blockLight = 15;
    private int skyLight = 15;

    public FakeBlockRenderView(StructureData data)
    {
        this.data = data;
    }

    public void setLight(int packedLight)
    {
        this.blockLight = LightTexture.block(packedLight);
        this.skyLight = LightTexture.sky(packedLight);
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos)
    {
        return null;
    }

    @Override
    public BlockState getBlockState(BlockPos pos)
    {
        BlockState state = this.data.blocks.get(pos.immutable());

        return state == null ? Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    public FluidState getFluidState(BlockPos pos)
    {
        return this.getBlockState(pos).getFluidState();
    }

    @Override
    public float getShade(Direction direction, boolean shaded)
    {
        if (!shaded)
        {
            return 1.0F;
        }

        switch (direction)
        {
            case DOWN:
                return 0.5F;
            case UP:
                return 1.0F;
            case NORTH:
            case SOUTH:
                return 0.8F;
            default:
                return 0.6F;
        }
    }

    @Override
    public LevelLightEngine getLightEngine()
    {
        /* Never consulted: getLightLevel is overridden directly, so the default
         * BlockRenderView delegation to the provider is bypassed on both the
         * flat and the AO bake paths. */
        return null;
    }

    @Override
    public int getBlockTint(BlockPos pos, ColorResolver resolver)
    {
        return this.biome != null ? resolver.getColor(this.biome, pos.getX(), pos.getZ()) : 0xFFFFFFFF;
    }

    @Override
    public int getBrightness(LightLayer type, BlockPos pos)
    {
        return type == LightLayer.SKY ? this.skyLight : this.blockLight;
    }

    @Override
    public int getRawBrightness(BlockPos pos, int ambientDarkness)
    {
        return 15;
    }

    @Override
    public int getHeight()
    {
        return 384;
    }

    @Override
    public int getMinBuildHeight()
    {
        return -64;
    }
}
