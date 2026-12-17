package mchorse.metamorph.bodypart;

import javax.vecmath.Matrix3f;
import javax.vecmath.Matrix4f;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector3f;

import mchorse.blockbuster.client.render.LayerBodyPart;
import mchorse.mclib.client.Draw;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.gui.framework.elements.input.GuiTransformations;
import mchorse.mclib.utils.DummyEntity;
import mchorse.mclib.utils.Interpolation;
import mchorse.mclib.utils.MatrixUtils;
import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.utils.Animation;
import mchorse.metamorph.api.morphs.utils.IAnimationProvider;
import mchorse.metamorph.client.MorphRenderUtils;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;

public final class BodyPartRenderer
{
    private BodyPartRenderer()
    {
    }

    public static void install()
    {
        BodyPartManager.initializer = BodyPartRenderer::init;
    }

    /* --------------------------------------------------------------------- */
    /* Init                                                                  */
    /* --------------------------------------------------------------------- */

    public static void init(BodyPart part)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.level == null)
        {
            return;
        }

        DummyEntity entity = new DummyEntity(EntityType.ARMOR_STAND, mc.level);

        entity.setYRot(entity.yRotO);
        entity.yHeadRot = entity.yHeadRotO;
        entity.setOnGround(true);

        part.entity = entity;
        part.updateEntity();
    }

    /* --------------------------------------------------------------------- */
    /* Matrix recording                                                      */
    /* --------------------------------------------------------------------- */

    public static void recordMatrix(AbstractMorph parent, LivingEntity entity, float partialTicks)
    {
        BodyPart.recording = true;

        MorphRenderContext.push(new PoseStack(), DISCARD, MorphRenderContext.FULL_BRIGHT, 0, partialTicks);

        try
        {
            MorphRenderUtils.render(parent, entity, 0, 0, 0, 0, partialTicks);
        }
        finally
        {
            MorphRenderContext.pop();
            BodyPart.recording = false;
        }
    }

    public static final MultiBufferSource DISCARD = new MultiBufferSource()
    {
        @Override
        public VertexConsumer getBuffer(RenderType layer)
        {
            return DiscardingVertexConsumer.INSTANCE;
        }
    };

    /* --------------------------------------------------------------------- */
    /* Render                                                                */
    /* --------------------------------------------------------------------- */

    public static void render(BodyPart part, AbstractMorph parent, LivingEntity target, float partialTicks)
    {
        MorphRenderContext context = MorphRenderContext.current();

        if (context == null || context.matrices == null)
        {
            return;
        }

        PoseStack matrices = context.matrices;

        if (BodyPart.recording)
        {
            part.lastMatrix = toVecmath(matrices.last().pose());

            return;
        }

        LivingEntity entity = part.useTarget ? target : part.entity;

        if (part.morph.get() == null || entity == null || !part.enabled)
        {
            return;
        }

        Animation animation = parent instanceof IAnimationProvider ? ((IAnimationProvider) parent).getAnimation() : null;

        float tx = part.translate.x;
        float ty = part.translate.y;
        float tz = part.translate.z;
        float sx = part.scale.x;
        float sy = part.scale.y;
        float sz = part.scale.z;
        float rx = part.rotate.x;
        float ry = part.rotate.y;
        float rz = part.rotate.z;

        Vector3f lastTranslate = part.getLastTranslate();

        if (animation != null && animation.isInProgress() && lastTranslate != null && part.animate)
        {
            Vector3f lastScale = part.getLastScale();
            Vector3f lastRotate = part.getLastRotate();
            Interpolation inter = animation.interp;
            float factor = animation.getFactor(partialTicks);

            tx = inter.interpolate(lastTranslate.x, tx, factor);
            ty = inter.interpolate(lastTranslate.y, ty, factor);
            tz = inter.interpolate(lastTranslate.z, tz, factor);
            sx = inter.interpolate(lastScale.x, sx, factor);
            sy = inter.interpolate(lastScale.y, sy, factor);
            sz = inter.interpolate(lastScale.z, sz, factor);
            rx = inter.interpolate(lastRotate.x, rx, factor);
            ry = inter.interpolate(lastRotate.y, ry, factor);
            rz = inter.interpolate(lastRotate.z, rz, factor);
        }

        /* Hand the accumulated world-space translation down to the sub-morph,
         * rotated/scaled into the frame the enclosing model established. Only
         * Snowstorm-style morphs read it; everything else ignores it. */
        if (!part.morph.isEmpty())
        {
            MatrixUtils.Transformation modelView = new MatrixUtils.Transformation();

            if (MatrixUtils.matrix != null)
            {
                modelView = MatrixUtils.extractTransformations(MatrixUtils.matrix, toVecmath(matrices.last().pose()));
            }

            part.morph.get().cachedTranslation.set(BodyPart.cachedTranslation);

            Vector3f translate = new Vector3f(tx, ty, tz);
            Matrix3f transformation = new Matrix3f(modelView.getRotation3f());

            transformation.mul(modelView.getScale3f());
            transformation.transform(translate);

            part.morph.get().cachedTranslation.add(translate);
        }

        BodyPart.cachedTranslation.set(0, 0, 0);

        matrices.pushPose();

        try
        {
            matrices.translate(tx, ty, tz);

            matrices.mulPose(Axis.ZP.rotationDegrees(rz));
            matrices.mulPose(Axis.YP.rotationDegrees(ry));
            matrices.mulPose(Axis.XP.rotationDegrees(rx));

            matrices.scale(sx, sy, sz);

            renderRebased(part, entity, matrices, partialTicks);
        }
        finally
        {
            matrices.popPose();
        }
    }

    private static void renderRebased(BodyPart part, LivingEntity entity, PoseStack matrices, float partialTicks)
    {
        LayerBodyPart.YawState state = new LayerBodyPart.YawState(
            entity.getYRot(), entity.yRotO,
            entity.yBodyRot, entity.yBodyRotO,
            entity.yHeadRot, entity.yHeadRotO);

        LayerBodyPart.renderWithYawRebase(state, () ->
        {
            applyYaw(entity, state);

            MorphRenderUtils.render(part.morph.get(), entity, 0, 0, 0, 0, partialTicks);

            drawAxis(part, matrices);
        });

        /* renderWithYawRebase has put the originals back into `state`. */
        applyYaw(entity, state);
    }

    /** Write a {@link LayerBodyPart.YawState} back onto the entity. */
    private static void applyYaw(LivingEntity entity, LayerBodyPart.YawState state)
    {
        entity.setYRot(state.yaw);
        entity.yRotO = state.prevYaw;
        entity.yBodyRot = state.bodyYaw;
        entity.yBodyRotO = state.prevBodyYaw;
        entity.yHeadRot = state.headYaw;
        entity.yHeadRotO = state.prevHeadYaw;
    }

    /* --------------------------------------------------------------------- */
    /* Editor axis gizmo                                                     */
    /* --------------------------------------------------------------------- */

    static void drawAxis(BodyPart part, PoseStack matrices)
    {
        if (!GuiModelRenderer.isRendering())
        {
            return;
        }

        List<GuiBodyPartEditor> editors = GuiBase.getCurrentChildren(GuiBodyPartEditor.class);

        if (editors == null || editors.isEmpty() || !editors.get(0).isSelected(part))
        {
            return;
        }

        matrices.pushPose();

        try
        {
            if (GuiTransformations.GuiStaticTransformOrientation.getOrientation() == GuiTransformations.TransformOrientation.GLOBAL)
            {
                revertRotationScale(matrices, part);
            }

            drawGizmo(matrices, Metamorph.renderBodyPartAxis.get());
        }
        finally
        {
            matrices.popPose();
        }
    }

    static void revertRotationScale(PoseStack matrices, BodyPart part)
    {
        Vector3d scale = new Vector3d(part.scale);

        matrices.scale(
            scale.x != 0 ? (float) (1D / scale.x) : 0F,
            scale.y != 0 ? (float) (1D / scale.y) : 0F,
            scale.z != 0 ? (float) (1D / scale.z) : 0F);

        matrices.mulPose(Axis.XP.rotationDegrees(-part.rotate.x));
        matrices.mulPose(Axis.YP.rotationDegrees(-part.rotate.y));
        matrices.mulPose(Axis.ZP.rotationDegrees(-part.rotate.z));
    }

    private static void drawGizmo(PoseStack matrices, boolean axis)
    {
        if (axis)
        {
            Draw.axis(matrices, 0.2F);
        }
        else
        {
            Draw.point(matrices);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Matrix bridge                                                         */
    /* --------------------------------------------------------------------- */

    static Matrix4f toVecmath(org.joml.Matrix4f m)
    {
        return new Matrix4f(
            m.m00(), m.m10(), m.m20(), m.m30(),
            m.m01(), m.m11(), m.m21(), m.m31(),
            m.m02(), m.m12(), m.m22(), m.m32(),
            m.m03(), m.m13(), m.m23(), m.m33());
    }
}
