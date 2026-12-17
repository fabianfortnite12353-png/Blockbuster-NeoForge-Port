package mchorse.blockbuster.client.render.tileentity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.RenderingHandler;
import mchorse.blockbuster.client.render.item.InertDrawer;
import mchorse.blockbuster.client.render.item.ItemRenderContext;
import mchorse.blockbuster.client.render.item.ItemStackDrawer;
import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.blockbuster.fabric.BuiltinItemRendererRegistry.DynamicItemRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class TileEntityModelItemStackRenderer implements DynamicItemRenderer
{
    public static final Map<CompoundTag, TEModel> models = new HashMap<CompoundTag, TEModel>();

    private static boolean isRendering;

    public static TileEntityModelRenderer modelRenderer;

    public static ItemStackDrawer liveDrawer = InertDrawer.INSTANCE;

    public static ItemStackDrawer staticDrawer = InertDrawer.INSTANCE;

    public static TileEntityModel def;

    public static boolean isRendering()
    {
        return isRendering;
    }

    @Override
    public void render(ItemStack stack, ItemDisplayContext mode, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay)
    {
        this.render(ItemRenderContext.resolve(stack, mode, matrices, vertexConsumers, light, overlay));
    }

    public void render(ItemRenderContext context)
    {
        RenderingHandler.setTSRTTransform(context.mode);

        if (Blockbuster.modelBlockDisableItemRendering.get())
        {
            staticDrawer.draw(context);
        }
        else
        {
            liveDrawer.draw(context);
        }
    }

    public static void drawLive(ItemRenderContext context)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null)
        {
            return;
        }

        /* Thank you Mojang, very cool! */
        float partialTicks = mc.getTimer().getGameTimeDeltaPartialTick(false);

        if (def == null)
        {
            def = new TileEntityModel();
        }

        CustomData blockEntityData = context.stack == null ? null : context.stack.get(DataComponents.BLOCK_ENTITY_DATA);
        CompoundTag tag = blockEntityData == null ? null : blockEntityData.copyTag();

        if (tag != null)
        {
            TEModel model = models.get(tag);

            if (model == null)
            {
                TileEntityModel te = new TileEntityModel();
                te.loadAdditional(tag, mchorse.blockbuster.utils.RegistryHelper.provider());

                model = new TEModel(te);
                models.put(tag, model);
            }

            model.timer = 5;
            renderModel(model.model, context.matrices, context.vertexConsumers, context.light, context.overlay, partialTicks);

            return;
        }

        renderModel(def, context.matrices, context.vertexConsumers, context.light, context.overlay, partialTicks);
    }

    public static void renderModel(TileEntityModel model, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay, float partialTicks)
    {
        isRendering = true;

        try
        {
            TileEntityModelRenderer renderer = modelRenderer;

            if (renderer == null)
            {
                renderer = modelRenderer = new TileEntityModelRenderer(null);
            }

            renderer.render(model, partialTicks, matrices, vertexConsumers, light, overlay);
        }
        finally
        {
            isRendering = false;
        }
    }

    public static void tickCache()
    {
        Iterator<Map.Entry<CompoundTag, TEModel>> it = models.entrySet().iterator();

        while (it.hasNext())
        {
            TEModel model = it.next().getValue();

            model.timer--;

            if (model.timer <= 0)
            {
                it.remove();
            }
        }
    }

    public static class TEModel
    {
        public int timer = 20;
        public TileEntityModel model;

        public TEModel(TileEntityModel model)
        {
            this.model = model;
        }
    }
}
