package mchorse.blockbuster.recording.actions;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Close-container action (auto id 23, no payload).
 */
public class CloseContainerAction extends Action
{
    @Override
    public void apply(LivingEntity actor)
    {
        Player player = Action.resolvePlayer(actor);

        if (player != null
            && !player.level().isClientSide
            && player.containerMenu != player.inventoryMenu)
        {
            player.closeContainer();
        }
    }
}
