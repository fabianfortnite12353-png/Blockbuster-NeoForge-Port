package mchorse.blockbuster.client.particles.components.expiration;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.particles.components.BedrockComponentBase;
import mchorse.blockbuster.client.particles.emitter.BedrockEmitter;
import mchorse.blockbuster.client.particles.emitter.BedrockParticle;
import mchorse.blockbuster.legacy.LegacyIdMap;
import mchorse.mclib.math.molang.MolangException;
import mchorse.mclib.math.molang.MolangParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import javax.vecmath.Vector3d;
import java.util.ArrayList;
import java.util.List;

public abstract class BedrockComponentExpireBlocks extends BedrockComponentBase
{
    public List<Block> blocks = new ArrayList<Block>();

    private BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

    @Override
    public BedrockComponentBase fromJson(JsonElement element, MolangParser parser) throws MolangException
    {
        if (element.isJsonArray())
        {
            for (JsonElement value : element.getAsJsonArray())
            {
                String id = value.getAsString();
                Block block = resolveBlock(id);

                if (block != null)
                {
                    this.blocks.add(block);
                }
                else
                {
                    Blockbuster.LOGGER.warn("Snowstorm expire-blocks: block id \"{}\" has no mapping - dropping", id);
                }
            }
        }

        return super.fromJson(element, parser);
    }

    @Override
    public JsonElement toJson()
    {
        JsonArray array = new JsonArray();

        for (Block block : this.blocks)
        {
            ResourceLocation rl = BuiltInRegistries.BLOCK.getKey(block);

            if (rl != null)
            {
                array.add(rl.toString());
            }
        }

        return array;
    }

    private static Block resolveBlock(String id)
    {
        String translated = LegacyIdMap.blockId(id, 0);
        Block block = lookup(translated);

        if (block == null)
        {
            block = lookup(id);
        }

        return block;
    }

    private static Block lookup(String id)
    {
        ResourceLocation rl = id == null ? null : ResourceLocation.tryParse(id);

        return rl != null ? BuiltInRegistries.BLOCK.getOptional(rl).orElse(null) : null;
    }

    public Block getBlock(BedrockEmitter emitter, BedrockParticle particle)
    {
        if (emitter.world == null)
        {
            return Blocks.AIR;
        }

        Vector3d position = particle.getGlobalPosition(emitter);

        this.pos.set(position.x, position.y, position.z);

        return emitter.world.getBlockState(this.pos).getBlock();
    }
}
