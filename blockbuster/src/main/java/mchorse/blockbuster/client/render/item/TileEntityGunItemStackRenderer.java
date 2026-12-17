package mchorse.blockbuster.client.render.item;

import mchorse.blockbuster.client.KeyboardHandler;
import mchorse.blockbuster.client.RenderingHandler;
import mchorse.blockbuster.client.render.GunItemContextRouter;
import mchorse.blockbuster.client.render.GunPropsRenderer;
import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.item.GunState;
import mchorse.blockbuster.utils.NBTUtils;
import mchorse.blockbuster.fabric.BuiltinItemRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class TileEntityGunItemStackRenderer implements BuiltinItemRendererRegistry.DynamicItemRenderer
{
    public static final Map<ItemStack, GunEntry> models = new HashMap<ItemStack, GunEntry>();

    private static boolean isRendering;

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

        isRendering = true;

        try
        {
            GunEntry entry = touch(context.stack);

            if (entry == null)
            {
                return;
            }

            GunProps props = entry.props;
            boolean zooming = KeyboardHandler.zoom != null && KeyboardHandler.zoom.isDown();

            GunItemContextRouter.Decision decision = GunItemContextRouter.route(
                context.mode,
                zooming,
                props.hideHandsOnZoom,
                props.useZoomOverlayMorph,
                props.useInventoryMorph,
                props.inventoryMorph != null
            );

            LivingEntity holder = context.holder instanceof LivingEntity ? (LivingEntity) context.holder : null;
            boolean firstPerson = GunItemContextRouter.isFirstPerson(context.mode);
            float partialTicks = tickDelta();

            if (decision.hands)
            {
                GunPropsRenderer.renderHands(props, holder, context.matrices, context.vertexConsumers, context.light, partialTicks, firstPerson);
            }

            if (decision.zoomOverlay)
            {
                GunPropsRenderer.renderZoomOverlay(props, holder, context.matrices, context.vertexConsumers, context.light, partialTicks);
            }

            if (decision.gun)
            {
                GunPropsRenderer.render(props, holder, context.matrices, context.vertexConsumers, context.light, partialTicks, firstPerson);
            }

            if (decision.inventory)
            {
                GunPropsRenderer.renderInventoryMorph(props, holder, context.matrices, context.vertexConsumers, context.light, partialTicks);
            }
        }
        finally
        {
            isRendering = false;
        }
    }

    private static float tickDelta()
    {
        return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }

    public static GunEntry touch(ItemStack stack)
    {
        GunEntry entry = models.get(stack);

        if (entry == null)
        {
            GunProps props = NBTUtils.getGunProps(stack);

            if (props == null)
            {
                return null;
            }

            entry = new GunEntry(props);
            models.put(stack, entry);
        }

        entry.timer = 5;

        return entry;
    }

    public static void updateClient()
    {
        Iterator<Map.Entry<ItemStack, GunEntry>> it = models.entrySet().iterator();

        while (it.hasNext())
        {
            GunEntry entry = it.next().getValue();

            entry.timer--;

            if (entry.timer <= 0)
            {
                it.remove();
            }
            else
            {
                entry.props.update();
            }
        }
    }

    public static void shot(ItemStack stack)
    {
        GunEntry entry = models.get(stack);

        if (entry != null)
        {
            entry.props.shot();
        }
    }

    public static void transplantState(ItemStack stack, GunState state)
    {
        GunEntry entry = models.get(stack);

        if (entry != null)
        {
            entry.props.state = state;
        }
    }

    public static void migrate(ItemStack oldStack, ItemStack newStack)
    {
        GunEntry entry = models.remove(oldStack);

        if (entry != null)
        {
            models.put(newStack, entry);
        }
    }

    public static class GunEntry
    {
        public int timer = 20;
        public GunProps props;

        public GunEntry(GunProps props)
        {
            this.props = props;
        }
    }
}
