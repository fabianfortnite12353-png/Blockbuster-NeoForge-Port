package mchorse.blockbuster.client.gui.dashboard.panels.model_editor.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.api.ModelLimb;
import mchorse.blockbuster.api.ModelPose;
import mchorse.blockbuster.api.formats.obj.ShapeKey;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import mchorse.blockbuster.client.model.PoseContext;
import mchorse.blockbuster.client.render.RenderCustomModel;
import mchorse.blockbuster.client.render.layer.LayerHeldItem;
import mchorse.blockbuster_pack.client.gui.ILimbSelector;
import mchorse.mclib.client.Draw;
import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.gui.framework.elements.input.GuiTransformations;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.utils.DummyEntity;
import mchorse.mclib.utils.Interpolations;
import mchorse.mclib.utils.resources.ResourceLocation;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import javax.vecmath.Matrix4d;
import javax.vecmath.Vector3d;

public class GuiBBModelRenderer extends GuiModelRenderer
{
    public Map<String, ResourceLocation> materials;
    public net.minecraft.resources.ResourceLocation texture;

    public ResourceLocation skin;

    public ModelCustom model;

    public boolean items;

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public boolean swinging;

    private float swing;
    private float swingAmount;

    private int swipe;

    public void swipe()
    {
        this.swipe = 6;
    }

    @Override
    protected void update()
    {
        super.update();

        if (this.swipe > -1)
        {
            this.swipe--;
        }

        if (this.swinging)
        {
            this.swing += 0.75F;
            this.swingAmount = 1.0F;
        }
        else
        {
            this.swing = 0.0F;
            this.swingAmount = 0.0F;
        }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public ModelLimb limb;

    public boolean origin;

    public boolean aabb;

    public boolean looking = true;

    public float[] anchorPreview;

    private ModelPose pose;
    private List<ShapeKey> shapes;

    private List<ModelPose> onionSkins;

    private Matrix4d modelMatrix = new Matrix4d();

    protected float partialTicks;

    public GuiBBModelRenderer(Minecraft mc)
    {
        super(mc);

        this.modelMatrix.setIdentity();
    }

    public void setModel(ModelCustom model, net.minecraft.resources.ResourceLocation texture)
    {
        this.model = model;
        this.texture = texture;
        this.skin = null;
    }

    public void setPose(ModelPose pose)
    {
        this.setPose(pose, pose == null ? null : pose.shapes);
    }

    public void setPose(ModelPose pose, List<ShapeKey> shapes)
    {
        this.pose = pose;
        this.shapes = shapes;
    }

    public ModelPose getPose()
    {
        return this.pose;
    }

    public void setOnionSkins(List<ModelPose> onionSkins)
    {
        this.onionSkins = onionSkins;
    }

    public void toggleItems()
    {
        this.items = !this.items;

        if (this.entity instanceof DummyEntity)
        {
            ((DummyEntity) this.entity).toggleItems(this.items);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Picking                                                               */
    /* --------------------------------------------------------------------- */

    public GuiBBModelRenderer pickLimbs(Supplier<Object> delegate)
    {
        this.picker((limb) -> ILimbSelector.select(delegate == null ? null : delegate.get(), limb));

        return this;
    }

    public void highlightLimb(String name)
    {
        this.limb = this.model == null || this.model.model == null || name == null
            ? null
            : this.model.model.limbs.get(name);
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        boolean result = super.mouseClicked(context);

        if (this.dragging && GuiUtils.isCtrlKeyDown())
        {
            this.tryPicking = true;
            this.dragging = false;
        }

        return result;
    }

    @Override
    public void mouseReleased(GuiContext context)
    {
        super.mouseReleased(context);

        this.tryPicking = false;
    }

    /* --------------------------------------------------------------------- */
    /* Transform                                                             */
    /* --------------------------------------------------------------------- */

    protected float getScale()
    {
        return 1;
    }

    public Matrix4d getModelMatrix()
    {
        return new Matrix4d(this.modelMatrix);
    }

    protected void applyModelTransform(PoseStack matrices)
    {
        /* Total: a hand-edited model.json can carry a short "scale" array.
         * Model.fillInMissing normalises on parse; normalise again here so any
         * programmatically built blueprint cannot AIOOBE out of the render. */
        float[] scale = Model.normalize(this.model.model.scale, 1F, 1F, 1F);
        float s = this.getScale();

        matrices.scale(scale[0], scale[1], scale[2]);
        matrices.scale(-1F * s, -1F * s, 1F * s);
        matrices.translate(0F, -1.501F, 0F);
        matrices.mulPose(Axis.YP.rotationDegrees(180 + (this.customEntity ? this.entityYawBody : 0)));
    }

    protected Matrix4d computeModelMatrix()
    {
        Matrix4d result = new Matrix4d(this.cameraMatrix);

        if (this.model == null || this.model.model == null)
        {
            return result;
        }

        /* Total: a hand-edited model.json can carry a short "scale" array.
         * Model.fillInMissing normalises on parse; normalise again here so any
         * programmatically built blueprint cannot AIOOBE out of the render. */
        float[] scale = Model.normalize(this.model.model.scale, 1F, 1F, 1F);
        float s = this.getScale();
        Matrix4d op = new Matrix4d();

        op.setIdentity();
        op.m00 = scale[0];
        op.m11 = scale[1];
        op.m22 = scale[2];
        result.mul(op);

        op.setIdentity();
        op.m00 = -s;
        op.m11 = -s;
        op.m22 = s;
        result.mul(op);

        op.setIdentity();
        op.setTranslation(new Vector3d(0, -1.501F, 0));
        result.mul(op);

        op.rotY(Math.toRadians(180 + (this.customEntity ? this.entityYawBody : 0)));
        result.mul(op);

        return result;
    }

    /* --------------------------------------------------------------------- */
    /* Draw                                                                  */
    /* --------------------------------------------------------------------- */

    @Override
    protected void drawUserModel(GuiContext context)
    {
        if (this.model == null || this.model.model == null)
        {
            return;
        }

        this.partialTicks = context.partialTicks;

        PoseStack matrices = new PoseStack();

        this.applyModelTransform(matrices);
        this.modelMatrix = this.computeModelMatrix();

        if (this.texture != null)
        {
            RenderCustomModel.bindLastTexture(this.skin, this.texture);
        }

        this.tryPicking(context);

        this.renderOnionSkins(matrices);
        this.renderModel(matrices);

        if (this.items)
        {
            this.renderHeldItems(matrices);
        }

        this.applyPose(this.pose);

        this.setDepthTest(false);
        matrices.pushPose();

        if (this.limb != null && this.model.limbs != null)
        {
            ModelCustomRenderer targetLimb = this.model.get(this.limb.name);

            if (targetLimb != null)
            {
                if (this.model.limbs.length > 1)
                {
                    if (targetLimb.getClass() != ModelCustomRenderer.class)
                    {
                        this.renderObjHighlight(matrices, targetLimb);
                    }
                    else
                    {
                        targetLimb.postRender(matrices, 1F / 16F);
                        this.renderLimbHighlight(matrices, this.limb);
                    }
                }
                else
                {
                    if (this.origin)
                    {
                        targetLimb.postRender(matrices, 1F / 16F);
                        this.drawAxis(matrices, targetLimb, 0.25F);
                    }
                }

                this.renderAnchorPreview(matrices, targetLimb);
            }
        }

        matrices.popPose();
        this.setDepthTest(true);

        if (this.aabb)
        {
            this.renderAABB();
        }
    }

    private void setDepthTest(boolean enabled)
    {
        try
        {
            if (enabled)
            {
                RenderSystem.enableDepthTest();
            }
            else
            {
                RenderSystem.disableDepthTest();
            }
        }
        catch (Exception e)
        {
        }
    }

    protected void renderOnionSkins(PoseStack matrices)
    {
        if (this.onionSkins == null || this.onionSkins.isEmpty())
        {
            return;
        }

        for (ModelPose ghost : this.onionSkins)
        {
            this.renderPose(matrices, ghost, 0.3F);
        }
    }

    protected void renderModel(PoseStack matrices)
    {
        this.renderPose(matrices, this.pose, 1F);
    }

    private void renderPose(PoseStack matrices, ModelPose pose, float alpha)
    {
        net.minecraft.resources.ResourceLocation texture = this.skin();

        if (texture == null || this.mc == null)
        {
            return;
        }

        try
        {
            this.applyPose(pose);

            MultiBufferSource.BufferSource immediate = this.mc.renderBuffers().bufferSource();
            VertexConsumer consumer = immediate.getBuffer(RenderType.entityTranslucent(texture));

            MorphRenderContext.push(matrices, immediate,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0F);

            try
            {
                this.model.render(matrices, consumer, 1F, 1F, 1F, alpha,
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            }
            finally
            {
                MorphRenderContext.pop();
            }

            immediate.endBatch();
        }
        catch (Exception e)
        {
            /* Total: a bad model / missing texture never crashes the GUI. */
        }
    }

    static RenderType stencilLayer(net.minecraft.resources.ResourceLocation texture)
    {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    protected void drawForStencil(GuiContext context)
    {
        if (this.model == null || this.model.model == null)
        {
            return;
        }

        try
        {
            this.applyPose(this.pose);

            PoseStack matrices = new PoseStack();

            this.applyModelTransform(matrices);

            MultiBufferSource.BufferSource immediate = this.mc.renderBuffers().bufferSource();
            RenderType layer = stencilLayer(this.texture == null ? this.blankTexture() : this.texture);

            this.model.renderForStencil(matrices, () ->
            {
                immediate.endBatch();

                return immediate.getBuffer(layer);
            }, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

            immediate.endBatch();
        }
        catch (Exception e)
        {
        }
    }

    private void applyPose(ModelPose pose)
    {
        this.model.materials = this.materials;
        this.model.shapes = this.shapes;
        this.model.pose = pose;

        if (pose == null || this.model.limbs == null)
        {
            return;
        }

        this.model.setRotationAngles(this.poseContext());
    }

    protected PoseContext poseContext()
    {
        PoseContext context = new PoseContext();

        float partial = this.partialTicks;
        float headYaw = this.yaw - (this.customEntity ? this.entityYawBody : 0);
        float headPitch = -this.pitch;

        if (!this.looking)
        {
            headYaw = this.customEntity ? this.entityYawHead - this.entityYawBody : 0;
            headPitch = this.customEntity ? this.entityPitch : 0;
        }

        context.limbSwing = this.swinging ? this.swing + partial : 0;
        context.limbSwingAmount = this.swingAmount;
        context.ageInTicks = this.customEntity ? this.entityTicksExisted : this.timer;
        context.netHeadYaw = headYaw;
        context.headPitch = headPitch;
        context.swingProgress = this.swipe == -1 ? 0 : Mth.clamp(1.0F - (this.swipe - 1.0F * partial) / 6.0F, 0.0F, 1.0F);

        return context;
    }

    protected void renderHeldItems(PoseStack matrices)
    {
        if (this.mc == null || this.entity == null || this.model == null)
        {
            return;
        }

        try
        {
            MultiBufferSource.BufferSource immediate = this.mc.renderBuffers().bufferSource();
            PoseContext context = this.poseContext();

            matrices.pushPose();

            new LayerHeldItem().doRenderLayer(matrices, immediate,
                LightTexture.FULL_BRIGHT, this.entity, this.model,
                context.limbSwing, context.limbSwingAmount, context.ageInTicks,
                context.netHeadYaw, context.headPitch, 1F / 16F);

            immediate.endBatch();
            matrices.popPose();
        }
        catch (Exception e)
        {
            /* Total: the held-item preview never crashes the editor. */
        }
    }

    private net.minecraft.resources.ResourceLocation blankTexture()
    {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("mclib", "textures/pixel.png");
    }

    private net.minecraft.resources.ResourceLocation skin()
    {
        return RenderCustomModel.skinOrBlank(this.texture, this.model == null ? null : this.model.model);
    }

    @Override
    protected String getStencilValue(int value)
    {
        return this.model == null ? null : this.model.getStencilLimbName(value);
    }

    /* --------------------------------------------------------------------- */
    /* Highlight geometry                                                    */
    /* --------------------------------------------------------------------- */

    protected void renderLimbHighlight(PoseStack matrices, ModelLimb limb)
    {
        float[] b = limbHighlightBounds(limb);

        this.drawCube(matrices, b[0], b[1], b[2], b[3], b[4], b[5], 0F, 0.5F, 1F, 0.2F);

        if (this.origin)
        {
            this.drawAxis(matrices, this.model.get(limb.name), 0.25F);
        }
    }

    public static float[] limbHighlightBounds(ModelLimb limb)
    {
        float f = 1F / 16F;
        float w = limb.size[0] * f;
        float h = limb.size[1] * f;
        float d = limb.size[2] * f;
        float o = limb.sizeOffset * f;

        float minX = 0;
        float minY = 0;
        float minZ = 0;
        float maxX = w;
        float maxY = h;
        float maxZ = d;

        minX -= w * limb.anchor[0] + 0.1F * f;
        maxX -= w * limb.anchor[0] - 0.1F * f;
        minY -= h * limb.anchor[1] + 0.1F * f;
        maxY -= h * limb.anchor[1] - 0.1F * f;
        minZ -= d * limb.anchor[2] + 0.1F * f;
        maxZ -= d * limb.anchor[2] - 0.1F * f;

        minX *= -1;
        maxX *= -1;

        return new float[] {minX + o, minY - o, minZ - o, maxX - o, maxY + o, maxZ + o};
    }

    protected void renderObjHighlight(PoseStack matrices, ModelCustomRenderer renderer)
    {
        float f = 1F / 16F;

        matrices.pushPose();

        if (renderer.parent != null)
        {
            renderer.parent.postRender(matrices, f);
        }

        List<ModelCustomRenderer> children = new ArrayList<ModelCustomRenderer>(renderer.childModels);

        renderer.childModels.clear();

        try
        {
            net.minecraft.resources.ResourceLocation texture = this.skin();

            if (this.mc != null && texture != null)
            {
                MultiBufferSource.BufferSource immediate = this.mc.renderBuffers().bufferSource();

                renderer.render(matrices, immediate.getBuffer(RenderType.entityTranslucent(texture)), f,
                    0F, 0.5F, 1F, 0.2F, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

                immediate.endBatch();
            }
        }
        catch (Exception e)
        {
            /* Total: the highlight never crashes the editor. */
        }
        finally
        {
            renderer.childModels.clear();
            renderer.childModels.addAll(children);

            this.setDepthTest(false);
        }

        matrices.popPose();

        renderer.postRender(matrices, f);

        if (this.origin)
        {
            this.drawAxis(matrices, renderer, 0.25F);
        }
    }

    protected void drawAxis(PoseStack matrices, ModelCustomRenderer target, float length)
    {
        matrices.pushPose();

        if (target != null && GuiTransformations.GuiStaticTransformOrientation.getOrientation() == GuiTransformations.TransformOrientation.GLOBAL)
        {
            this.revertRotationScale(matrices, target);
        }

        this.drawAxisLines(matrices, length);

        matrices.popPose();
    }

    protected void revertRotationScale(PoseStack matrices, ModelCustomRenderer target)
    {
        float invSx = target.scaleX != 0 ? 1F / target.scaleX : 0;
        float invSy = target.scaleY != 0 ? 1F / target.scaleY : 0;
        float invSz = target.scaleZ != 0 ? 1F / target.scaleZ : 0;

        matrices.scale(invSx, invSy, invSz);

        matrices.mulPose(Axis.XP.rotationDegrees((float) -Math.toDegrees(target.rotateAngleX)));
        matrices.mulPose(Axis.YP.rotationDegrees((float) -Math.toDegrees(target.rotateAngleY)));
        matrices.mulPose(Axis.ZP.rotationDegrees((float) -Math.toDegrees(target.rotateAngleZ)));
    }

    protected void drawAxisLines(PoseStack matrices, float length)
    {
        if (this.mc == null)
        {
            return;
        }

        Draw.axis(matrices, length);
    }

    protected void drawPoint(PoseStack matrices)
    {
        if (this.mc == null)
        {
            return;
        }

        Draw.point(matrices);
    }

    protected void drawCube(PoseStack matrices, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, float red, float green, float blue, float alpha)
    {
        if (this.mc == null)
        {
            return;
        }

        Draw.cube(matrices, minX, minY, minZ, maxX, maxY, maxZ, red, green, blue, alpha);
    }

    protected void renderAABB()
    {
        ModelPose current = this.pose;

        if (current == null || this.mc == null)
        {
            return;
        }

        try
        {
            /* Inside the trap: hitboxBounds indexes pose.size[0..1], and a
             * hand-edited model.json can still reach here through a code path
             * that bypassed Model.fillInMissing's array normalisation. */
            float[] b = hitboxBounds(current);

            MultiBufferSource.BufferSource immediate = this.mc.renderBuffers().bufferSource();

            LevelRenderer.renderLineBox(new PoseStack(), immediate.getBuffer(RenderType.lines()),
                b[0], b[1], b[2], b[3], b[4], b[5], 1.0F, 1.0F, 1.0F, 1.0F);

            immediate.endBatch();
        }
        catch (Exception e)
        {
        }
    }

    public static float[] hitboxBounds(ModelPose pose)
    {
        return new float[] {
            -pose.size[0] / 2.0F,
            0.0F,
            -pose.size[0] / 2.0F,
            pose.size[0] / 2.0F,
            pose.size[1],
            pose.size[0] / 2.0F
        };
    }

    protected void renderAnchorPreview(PoseStack matrices, ModelCustomRenderer renderer)
    {
        if (this.anchorPreview == null || this.anchorPreview.length < 3
            || this.limb == null || this.limb.origin == null || this.limb.origin.length < 3
            || renderer.min == null || renderer.max == null)
        {
            return;
        }

        float[] t = anchorTranslation(renderer, this.limb, this.anchorPreview);

        matrices.pushPose();
        matrices.translate(t[0], t[1], t[2]);

        this.drawPoint(matrices);

        matrices.popPose();
    }

    public static float[] anchorTranslation(ModelCustomRenderer renderer, ModelLimb limb, float[] anchor)
    {
        float dx = renderer.max.x - renderer.min.x;
        float dy = renderer.max.y - renderer.min.y;
        float dz = renderer.max.z - renderer.min.z;

        float x = renderer.min.x + Interpolations.lerp(0, dx, anchor[0]) - limb.origin[0];
        float y = renderer.min.y + Interpolations.lerp(0, dy, anchor[1]) - limb.origin[1];
        float z = renderer.min.z + Interpolations.lerp(0, dz, anchor[2]) - limb.origin[2];

        return new float[] {-x, -y, z};
    }
}
