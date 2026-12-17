package mchorse.vanilla_pack.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiInventoryElement;
import mchorse.mclib.client.render.McLibRenderLayers;
import mchorse.metamorph.client.render.IMorphRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import mchorse.vanilla_pack.morphs.ItemMorph;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;

public class ItemMorphRenderer implements IMorphRenderer<ItemMorph>
{
    private static final Map<String, ItemDisplayContext> TRANSFORM_TYPES = buildTransformTypes();

    private static Map<String, ItemDisplayContext> buildTransformTypes()
    {
        Map<String, ItemDisplayContext> types = new HashMap<String, ItemDisplayContext>();

        types.put("none", ItemDisplayContext.NONE);
        types.put("third_person_left_hand", ItemDisplayContext.THIRD_PERSON_LEFT_HAND);
        types.put("third_person_right_hand", ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
        types.put("first_person_left_hand", ItemDisplayContext.FIRST_PERSON_LEFT_HAND);
        types.put("first_person_right_hand", ItemDisplayContext.FIRST_PERSON_RIGHT_HAND);
        types.put("head", ItemDisplayContext.HEAD);
        types.put("gui", ItemDisplayContext.GUI);
        types.put("ground", ItemDisplayContext.GROUND);
        types.put("fixed", ItemDisplayContext.FIXED);

        return Collections.unmodifiableMap(types);
    }

    public static Map<String, ItemDisplayContext> getTransformTypes()
    {
        return TRANSFORM_TYPES;
    }

    public static ItemDisplayContext transformType(String transform)
    {
        if (transform == null || transform.isEmpty())
        {
            return ItemDisplayContext.NONE;
        }

        ItemDisplayContext mode = TRANSFORM_TYPES.get(transform);

        return mode == null ? ItemDisplayContext.NONE : mode;
    }

    /** Reverse of {@link #transformType}, for the editor's dropdown label. */
    public static String transformName(ItemDisplayContext mode)
    {
        for (Map.Entry<String, ItemDisplayContext> entry : TRANSFORM_TYPES.entrySet())
        {
            if (entry.getValue() == mode)
            {
                return entry.getKey();
            }
        }

        return "none";
    }

    public static ItemStack stackForRender(ItemMorph morph, LivingEntity entity)
    {
        if (morph.itemFromEquipment)
        {
            if (GuiModelRenderer.isRendering())
            {
                Minecraft mc = Minecraft.getInstance();

                entity = mc == null ? entity : mc.player;
            }

            return entity == null ? ItemStack.EMPTY : entity.getItemBySlot(morph.equipmentSlot);
        }

        return morph.stack;
    }

    public static float bobbing(long worldTime, float partialTicks)
    {
        return Mth.sin((worldTime + partialTicks) / 10F) * 0.1F + 0.1F;
    }

    /* --------------------------------------------------------------------- */
    /* In-world                                                              */
    /* --------------------------------------------------------------------- */

    @Override
    public void render(ItemMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || entity == null || context.matrices == null || context.consumers == null)
        {
            return;
        }

        ItemRenderer items = mc.getItemRenderer();

        if (items == null)
        {
            return;
        }

        ItemStack stack = stackForRender(morph, entity);
        PoseStack matrices = context.matrices;
        int light = VanillaPackMorphRenderers.lightOf(morph.lighting, context.light);
        ItemDisplayContext mode = transformType(morph.transform);
        int seed = entity.getId() + mode.ordinal();

        ItemTransform transform = cameraTransformation(items, stack, entity, mode, seed);

        matrices.pushPose();

        try
        {
            matrices.translate(x, y, z);

            transform.apply(false, matrices);

            if (morph.animation)
            {
                matrices.translate(0F, bobbing(entity.level().getGameTime(), partialTicks), 0F);
                matrices.mulPose(Axis.YP.rotationDegrees((entity.tickCount + partialTicks) * 2F));
            }

            if (morph.texture != null)
            {
                CachedExtrusion extrusion = ItemExtruder.extrude(morph.texture.toIdentifier());

                if (extrusion != null)
                {
                    extrusion.emit(context.consumers.getBuffer(McLibRenderLayers.extrusion(extrusion.texture, false)),
                        matrices.last(), light, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
                }

                return;
            }

            if (stack.isEmpty())
            {
                return;
            }

            applyInverse(matrices, transform);

            items.renderStatic(entity, stack, mode, false, matrices, context.consumers, entity.level(),
                light, OverlayTexture.NO_OVERLAY, seed);
        }
        finally
        {
            matrices.popPose();
        }
    }

    private static ItemTransform cameraTransformation(ItemRenderer items, ItemStack stack, LivingEntity entity, ItemDisplayContext mode, int seed)
    {
        if (mode == ItemDisplayContext.NONE)
        {
            return ItemTransform.NO_TRANSFORM;
        }

        BakedModel model = items.getModel(stack, entity.level(), entity, seed);

        if (mode == ItemDisplayContext.GUI || mode == ItemDisplayContext.GROUND || mode == ItemDisplayContext.FIXED)
        {
            ModelManager models = items.getItemModelShaper().getModelManager();

            if (stack.is(Items.TRIDENT))
            {
                model = models.getModel(ModelResourceLocation.vanilla("trident", "inventory"));
            }
            else if (stack.is(Items.SPYGLASS))
            {
                model = models.getModel(ModelResourceLocation.vanilla("spyglass", "inventory"));
            }
        }

        if (model == null)
        {
            return ItemTransform.NO_TRANSFORM;
        }

        ItemTransform transform = model.getTransforms().getTransform(mode);

        return invertible(transform) ? transform : ItemTransform.NO_TRANSFORM;
    }

    public static boolean invertible(ItemTransform transform)
    {
        return Math.abs(transform.scale.x()) > 1.0E-6F
            && Math.abs(transform.scale.y()) > 1.0E-6F
            && Math.abs(transform.scale.z()) > 1.0E-6F;
    }

    public static void applyInverse(PoseStack matrices, ItemTransform transform)
    {
        if (transform == ItemTransform.NO_TRANSFORM)
        {
            return;
        }

        matrices.scale(1F / transform.scale.x(), 1F / transform.scale.y(), 1F / transform.scale.z());

        matrices.mulPose(new Quaternionf().rotationXYZ(
            transform.rotation.x() * DEG_TO_RAD,
            transform.rotation.y() * DEG_TO_RAD,
            transform.rotation.z() * DEG_TO_RAD).conjugate());

        matrices.translate(-transform.translation.x(), -transform.translation.y(), -transform.translation.z());
    }

    private static final float DEG_TO_RAD = 0.017453292F;

    /* --------------------------------------------------------------------- */
    /* On screen (GUI)                                                       */
    /* --------------------------------------------------------------------- */

    @Override
    public void renderOnScreen(ItemMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        GuiGraphics dc = GuiDraw.getDrawContext();

        if (dc == null)
        {
            return;
        }

        PoseStack matrices = dc.pose();
        float cell = scale;

        scale = scale / 16F;

        matrices.pushPose();

        try
        {
            matrices.translate(x, y - 12, 0);

            if (morph.texture != null)
            {
                CachedExtrusion extrusion = ItemExtruder.extrude(morph.texture.toIdentifier());

                if (extrusion != null)
                {
                    MultiBufferSource.BufferSource consumers = dc.bufferSource();

                    matrices.scale(cell, -cell, cell);

                    extrusion.emit(consumers.getBuffer(McLibRenderLayers.extrusion(extrusion.texture, false)),
                        matrices.last(), MorphRenderContext.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);

                    consumers.endBatch();
                }

                return;
            }

            matrices.scale(scale, scale, scale);

            GuiInventoryElement.drawItemStack(stackForRender(morph, player), -8, -8, 0, null);
        }
        finally
        {
            matrices.popPose();
        }
    }
}
