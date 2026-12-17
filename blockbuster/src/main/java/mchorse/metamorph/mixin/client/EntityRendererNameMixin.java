package mchorse.metamorph.mixin.client;

import mchorse.metamorph.client.render.EntityMorphRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererNameMixin
{
    @Shadow
    protected abstract boolean shouldShowName(Entity entity);

    @Redirect(
        method = "render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;shouldShowName(Lnet/minecraft/world/entity/Entity;)Z"
        )
    )
    private boolean metamorph$hideMorphDummyLabel(EntityRenderer<Entity> self, Entity entity)
    {
        if (EntityMorphRenderer.renderEntity != null)
        {
            return false;
        }

        return this.shouldShowName(entity);
    }
}
