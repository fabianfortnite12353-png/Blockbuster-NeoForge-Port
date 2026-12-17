package mchorse.vanilla_pack.render;

import com.mojang.authlib.GameProfile;

import mchorse.metamorph.api.morphs.EntityMorph;
import mchorse.metamorph.client.render.MorphRenderContext;
import mchorse.metamorph.client.render.MorphRendererRegistry;
import mchorse.vanilla_pack.morphs.BlockMorph;
import mchorse.vanilla_pack.morphs.ItemMorph;
import mchorse.vanilla_pack.morphs.LabelMorph;
import mchorse.vanilla_pack.morphs.PlayerMorphClientEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public final class VanillaPackMorphRenderers
{
    private VanillaPackMorphRenderers()
    {}

    public static void register()
    {
        MorphRendererRegistry.register(BlockMorph.class, new BlockMorphRenderer());
        MorphRendererRegistry.register(ItemMorph.class, new ItemMorphRenderer());
        MorphRendererRegistry.register(LabelMorph.class, new LabelMorphRenderer());

        EntityMorph.clientPlayerFactory = new EntityMorph.IClientPlayerFactory()
        {
            @Override
            public LivingEntity create(Level world, GameProfile profile)
            {
                return createClientPlayer(world, profile);
            }

            @Override
            public void applySkinType(LivingEntity entity, String skinType)
            {
                if (entity instanceof PlayerMorphClientEntity player)
                {
                    player.skinType = skinType == null ? "" : skinType;
                }
            }
        };
    }

    public static LivingEntity createClientPlayer(Level world, GameProfile profile)
    {
        if (!(world instanceof ClientLevel client) || profile == null)
        {
            return null;
        }

        return new PlayerMorphClientEntity(client, profile);
    }

    public static int lightOf(boolean lighting, int light)
    {
        return lighting ? light : MorphRenderContext.FULL_BRIGHT;
    }
}
