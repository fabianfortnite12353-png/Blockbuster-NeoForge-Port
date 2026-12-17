package mchorse.blockbuster.client.render.tileentity;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.render.item.ItemRenderContext;
import mchorse.blockbuster.fabric.ModelLoadingPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;

public final class ModelBlockStaticItemModel
{
    /** The extra model to bake: {@code assets/blockbuster/models/item/model_static.json}. */
    public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(Blockbuster.MOD_ID, "item/model_static");

    private static boolean registered;

    private ModelBlockStaticItemModel()
    {}

    public static void register()
    {
        if (registered)
        {
            return;
        }

        registered = true;

        try
        {
            ModelLoadingPlugin.register(context -> context.addModels(MODEL));
        }
        catch (Throwable t)
        {
            /* Totality: without the extra bake the static arm falls back to
             * drawing nothing, which is what it did before this phase. */
            Blockbuster.LOGGER.warn("Could not register the model block's static item model for baking", t);
        }
    }

    /** True once {@link #register()} has run (regression pin for the wiring test). */
    public static boolean isRegistered()
    {
        return registered;
    }

    public static BakedModel model()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null)
        {
            return null;
        }

        ModelManager manager = mc.getModelManager();

        if (manager == null)
        {
            return null;
        }

        BakedModel model = manager.getModel(ModelResourceLocation.standalone(MODEL));

        return model == null || model == manager.getMissingModel() ? null : model;
    }

    public static void draw(ItemRenderContext context)
    {
        if (context == null || context.matrices == null || context.vertexConsumers == null || context.stack == null || context.stack.isEmpty())
        {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        BakedModel model = model();

        if (mc == null || model == null)
        {
            return;
        }

        PoseStack matrices = context.matrices;

        matrices.pushPose();

        try
        {
            /* Undo ItemRenderer's centring translate so renderItem can apply the
             * static model's own transform + centring (see the class note). */
            matrices.translate(0.5F, 0.5F, 0.5F);

            mc.getItemRenderer().render(context.stack, context.mode, false, matrices,
                context.vertexConsumers, context.light, context.overlay, model);
        }
        finally
        {
            matrices.popPose();
        }
    }
}
