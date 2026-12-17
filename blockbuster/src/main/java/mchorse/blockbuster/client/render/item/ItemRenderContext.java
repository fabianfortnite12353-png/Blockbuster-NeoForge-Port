package mchorse.blockbuster.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.blockbuster.client.RenderingHandler;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class ItemRenderContext
{
    public final ItemStack stack;
    public final ItemDisplayContext mode;
    public final Entity holder;
    public final PoseStack matrices;
    public final MultiBufferSource vertexConsumers;
    public final int light;
    public final int overlay;

    public ItemRenderContext(ItemStack stack, ItemDisplayContext mode, Entity holder, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay)
    {
        this.stack = stack;
        this.mode = mode;
        this.holder = holder;
        this.matrices = matrices;
        this.vertexConsumers = vertexConsumers;
        this.light = light;
        this.overlay = overlay;
    }

    public static ItemRenderContext resolve(ItemStack stack, ItemDisplayContext mode, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay)
    {
        return new ItemRenderContext(stack, mode, resolveHolder(stack), matrices, vertexConsumers, light, overlay);
    }

    public static Entity resolveHolder(ItemStack stack)
    {
        Entity holder = stack == null ? null : stack.getEntityRepresentation();

        return holder != null ? holder : RenderingHandler.getLastItemHolder();
    }

    /** True for the two first-person hand transforms (gun hand-render gate). */
    public boolean isFirstPerson()
    {
        return this.mode == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
            || this.mode == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
    }

    /** True for the inventory (GUI) transform. */
    public boolean isGui()
    {
        return this.mode == ItemDisplayContext.GUI;
    }

    /** True for the dropped-item / item-frame ground transform. */
    public boolean isGround()
    {
        return this.mode == ItemDisplayContext.GROUND;
    }
}
