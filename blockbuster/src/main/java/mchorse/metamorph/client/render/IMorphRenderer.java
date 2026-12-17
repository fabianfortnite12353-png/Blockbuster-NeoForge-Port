package mchorse.metamorph.client.render;

import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public interface IMorphRenderer<T extends AbstractMorph>
{
    void render(T morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context);

    void renderOnScreen(T morph, Player player, int x, int y, float scale, float alpha);

    default boolean renderHand(T morph, Player player, InteractionHand hand)
    {
        return morph.claimsHandByDefault();
    }
}
