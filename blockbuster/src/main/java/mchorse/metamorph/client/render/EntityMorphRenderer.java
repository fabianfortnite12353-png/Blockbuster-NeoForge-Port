package mchorse.metamorph.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.metamorph.api.morphs.EntityMorph;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;

public class EntityMorphRenderer implements IMorphRenderer<EntityMorph>
{
    public static IEntityMorphBodyPartPass bodyPartPass = IEntityMorphBodyPartPass.NOOP;

    public static LivingEntity renderEntity;
    /* --------------------------------------------------------------------- */
    /* In-world                                                              */
    /* --------------------------------------------------------------------- */

    @Override
    public void render(EntityMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context)
    {
        if (entity == null || context.matrices == null || context.consumers == null)
        {
            return;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc == null)
        {
            return;
        }

        LivingEntity dummy = morph.getEntity(entity.level());

        if (dummy == null)
        {
            return;
        }

        copyRotations(entity, dummy);

        Pose pose = dummy.getPose();

        dummy.setPose(entity.isShiftKeyDown() ? Pose.CROUCHING : Pose.STANDING);

        PoseStack matrices = context.matrices;
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        UserTextureSwap swap = new UserTextureSwap();

        Object armed = bodyPartPass.arm(dispatcher, dummy, morph);

        renderEntity = entity;

        matrices.pushPose();

        try
        {
            matrices.translate(x, y, z);
            matrices.scale(morph.scale, morph.scale, morph.scale);

            if (dummy instanceof EnderDragon)
            {
                matrices.mulPose(Axis.YP.rotationDegrees(180F));
            }

            swap.replace(morph.userTexture, mobTexture(dispatcher, dummy));

            dispatcher.setRenderShadow(false);
            dispatcher.render(dummy, 0, 0, 0, entityYaw, partialTicks, matrices, context.consumers, context.light);
            dispatcher.setRenderShadow(true);

            MorphNameplate.draw(entity, dummy, matrices, context.consumers, context.light);

            if (swap.isSwapped())
            {
                UserTextureSwap.flush(context.consumers);
            }
        }
        finally
        {
            renderEntity = null;

            bodyPartPass.disarm(armed);
            swap.restore();
            matrices.popPose();
            dummy.setPose(pose);
        }
    }

    public static ResourceLocation mobTexture(EntityRenderDispatcher dispatcher, LivingEntity dummy)
    {
        if (dispatcher == null || dummy == null)
        {
            return null;
        }

        @SuppressWarnings("unchecked")
        EntityRenderer<LivingEntity> renderer = (EntityRenderer<LivingEntity>) dispatcher.getRenderer(dummy);

        return renderer == null ? null : renderer.getTextureLocation(dummy);
    }

    public static void copyRotations(LivingEntity from, LivingEntity to)
    {
        to.setYRot(from.getYRot());
        to.setXRot(from.getXRot());
        to.yHeadRot = from.yHeadRot;
        to.yBodyRot = from.yBodyRot;

        to.yRotO = from.yRotO;
        to.xRotO = from.xRotO;
        to.yHeadRotO = from.yHeadRotO;
        to.yBodyRotO = from.yBodyRotO;
    }

    /* --------------------------------------------------------------------- */
    /* First-person arm                                                      */
    /* --------------------------------------------------------------------- */

    @Override
    public boolean renderHand(EntityMorph morph, Player player, InteractionHand hand)
    {
        if (morph.claimsHandByDefault())
        {
            return true;
        }

        MorphRenderContext context = MorphRenderContext.current();
        Minecraft mc = Minecraft.getInstance();

        if (context == null || context.matrices == null || context.consumers == null || mc == null || player == null)
        {
            return true;
        }

        LivingEntity dummy = morph.getEntity(player.level());

        if (dummy == null)
        {
            return true;
        }

        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        EntityModel<?> model = modelOf(dispatcher, dummy);
        ResourceLocation texture = mobTexture(dispatcher, dummy);

        if (model == null || texture == null)
        {
            return true;
        }

        EntityMorphArms.Arms arms = EntityMorphArms.find(model);

        if (!arms.complete())
        {
            return true;
        }

        UserTextureSwap swap = new UserTextureSwap();

        try
        {
            swap.replace(morph.userTexture, texture);

            model.attackTime = 0F;

            setNeutralAngles(model, dummy);

            ModelPart arm = hand == InteractionHand.MAIN_HAND ? arms.right : arms.left;
            boolean mainHand = hand == InteractionHand.MAIN_HAND;

            float pitch = arm.xRot;
            float yaw = arm.yRot;
            float roll = arm.zRot;
            float pivotX = arm.x;
            float pivotY = arm.y;
            float pivotZ = arm.z;

            arm.xRot = 0F;

            if (mainHand)
            {
                arm.yRot = 0F;
                arm.zRot = 0F;
            }

            arm.x = mainHand ? -6F : 6F;
            arm.y = 4F;
            arm.z = 0F;

            context.matrices.pushPose();

            try
            {
                context.matrices.scale(ARM_SCALE, ARM_SCALE, ARM_SCALE);

                /* Always the mob's own id: UserTextureSwap works by putting the
                 * user texture's object under that id, so the layer must ask for
                 * the id the swap displaced, not for the override. */
                arm.render(context.matrices,
                    context.consumers.getBuffer(RenderType.entityTranslucent(texture)),
                    context.light, context.overlay);
            }
            finally
            {
                context.matrices.popPose();
            }

            arm.xRot = pitch;
            arm.yRot = yaw;
            arm.zRot = roll;
            arm.x = pivotX;
            arm.y = pivotY;
            arm.z = pivotZ;

            if (swap.isSwapped())
            {
                UserTextureSwap.flush(context.consumers);
            }
        }
        finally
        {
            swap.restore();
        }

        return true;
    }

    public static final float ARM_SCALE = 0.0625F;

    public static EntityModel<?> modelOf(EntityRenderDispatcher dispatcher, LivingEntity dummy)
    {
        if (dispatcher == null || dummy == null)
        {
            return null;
        }

        EntityRenderer<?> renderer = dispatcher.getRenderer(dummy);

        return renderer instanceof LivingEntityRenderer
            ? ((LivingEntityRenderer<?, ?>) renderer).getModel()
            : null;
    }

    /**
     * Legacy's {@code setRotationAngles(0, 0, 0, 0, 0, 0.0625F, entity)}. The
     * generic bound is unenforceable here - the dummy is whatever entity the
     * morph wraps and the model is that entity's - so the cast is unchecked by
     * construction, exactly as legacy's {@code @SuppressWarnings("rawtypes")}
     * was.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setNeutralAngles(EntityModel<?> model, LivingEntity dummy)
    {
        ((EntityModel) model).setupAnim(dummy, 0F, 0F, 0F, 0F, 0F);
    }

    /* --------------------------------------------------------------------- */
    /* On screen (GUI)                                                       */
    /* --------------------------------------------------------------------- */

    @Override
    public void renderOnScreen(EntityMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        if (player == null)
        {
            return;
        }

        LivingEntity dummy = morph.getEntity(player.level());

        if (dummy == null)
        {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        UserTextureSwap swap = new UserTextureSwap();

        Object armed = mc == null ? null : bodyPartPass.arm(mc.getEntityRenderDispatcher(), dummy, morph);

        try
        {
            swap.replace(morph.userTexture, mc == null ? null : mobTexture(mc.getEntityRenderDispatcher(), dummy));

            GuiUtils.drawEntityOnScreen(x, y, guiScale(scale, dummy.getBbHeight(), morph.name), dummy, alpha);
        }
        finally
        {
            bodyPartPass.disarm(armed);

            /* No flush here: drawEntityOnScreen ends with DrawContext.draw(). */
            swap.restore();
        }
    }

    public static float guiScale(float scale, float height, String name)
    {
        if (height > 2)
        {
            scale *= 2 / height;
        }
        else if (height < 0.6)
        {
            scale *= 0.5 / height;
        }

        if ("minecraft:ghast".equals(name))
        {
            scale = 5F;
        }
        else if ("minecraft:guardian".equals(name) && height > 1.8)
        {
            scale *= 1 / height;
        }

        return scale;
    }
}
