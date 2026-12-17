package mchorse.blockbuster.client.model;

import mchorse.blockbuster.api.ModelLimb;
import mchorse.blockbuster.api.ModelTransform;
import mchorse.blockbuster.client.model.parsing.ModelExtrudedLayer;
import mchorse.blockbuster.client.render.RenderCustomModel;
import mchorse.blockbuster.common.OrientedBB;
import mchorse.blockbuster_pack.morphs.CustomMorph.LimbProperties;
import mchorse.mclib.client.render.RenderingUtilsClient;
import mchorse.mclib.utils.MatrixUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.vecmath.Matrix3f;
import javax.vecmath.Matrix4d;
import javax.vecmath.Vector3f;

public class ModelCustomRenderer
{
    public ModelLimb limb;
    public ModelTransform trasnform;
    public ModelCustomRenderer parent;
    public ModelCustom model;

    public Vector3f cachedTranslation = new Vector3f();
    public Vector3f angularVelocity = new Vector3f();

    private static int fullBrightBlockKeepSky(int light)
    {
        return (light & 0xFFFF0000) | LightTexture.FULL_BLOCK;
    }

    public float rotationPointX;
    public float rotationPointY;
    public float rotationPointZ;
    public float rotateAngleX;
    public float rotateAngleY;
    public float rotateAngleZ;
    public float offsetX;
    public float offsetY;
    public float offsetZ;

    public float scaleX = 1;
    public float scaleY = 1;
    public float scaleZ = 1;

    public boolean mirror;
    public boolean showModel = true;
    public boolean isHidden = false;

    protected boolean compiled;
    protected final List<float[]> boxes = new ArrayList<float[]>();
    protected float[][][] baked;

    public int stencilIndex = -1;
    public boolean stencilRendering = false;

    public Vector3f min;
    public Vector3f max;
    private final Matrix4d worldTransformation = new Matrix4d();
    private Matrix4d modelView = new Matrix4d();

    public final List<ModelCustomRenderer> childModels = new ArrayList<ModelCustomRenderer>();

    public ModelCustomRenderer(ModelCustom model, int texOffX, int texOffY)
    {
        this.model = model;
    }

    public ModelCustomRenderer(ModelCustom model, ModelLimb limb, ModelTransform transform)
    {
        this(model, limb.texture[0], limb.texture[1]);

        this.limb = limb;
        this.trasnform = transform;
    }

    public Matrix4d getWorldTransformation()
    {
        return new Matrix4d(this.worldTransformation);
    }

    public Matrix4d getModelView()
    {
        return new Matrix4d(this.modelView);
    }

    public void setupStencilRendering(int stencilIndex)
    {
        this.stencilIndex = stencilIndex;
        this.stencilRendering = true;
    }

    public void addBox(float x, float y, float z, int width, int height, int depth, float delta)
    {
        this.boxes.add(new float[] {x, y, z, width, height, depth, delta});
        this.compiled = false;
    }

    public void applyTransform(ModelTransform transform)
    {
        this.trasnform = transform;

        float x = transform.translate[0];
        float y = transform.translate[1];
        float z = transform.translate[2];

        this.rotationPointX = x;
        this.rotationPointY = this.limb.parent.isEmpty() ? (-y + 24) : -y;
        this.rotationPointZ = -z;

        this.rotateAngleX = transform.rotate[0] * (float) Math.PI / 180;
        this.rotateAngleY = -transform.rotate[1] * (float) Math.PI / 180;
        this.rotateAngleZ = -transform.rotate[2] * (float) Math.PI / 180;

        this.scaleX = transform.scale[0];
        this.scaleY = transform.scale[1];
        this.scaleZ = transform.scale[2];
    }

    public void addChild(ModelCustomRenderer renderer)
    {
        renderer.parent = this;
        this.childModels.add(renderer);
    }

    public void bake()
    {
        float texW = this.model != null ? this.model.model.texture[0] : 64;
        float texH = this.model != null ? this.model.model.texture[1] : 32;
        int texU = this.limb != null ? this.limb.texture[0] : 0;
        int texV = this.limb != null ? this.limb.texture[1] : 0;

        this.baked = new float[this.boxes.size()][][];

        for (int i = 0; i < this.boxes.size(); i++)
        {
            float[] b = this.boxes.get(i);

            this.baked[i] = ModelBoxBaker.bake(texU, texV, b[0], b[1], b[2], (int) b[3], (int) b[4], (int) b[5], b[6], this.mirror, texW, texH);
        }

        this.compiled = true;
    }

    public void pushTransform(PoseStack matrices, float scale)
    {
        matrices.translate(this.offsetX, this.offsetY, this.offsetZ);

        if (this.rotateAngleX == 0.0F && this.rotateAngleY == 0.0F && this.rotateAngleZ == 0.0F)
        {
            if (!(this.rotationPointX == 0.0F && this.rotationPointY == 0.0F && this.rotationPointZ == 0.0F))
            {
                matrices.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
            }
        }
        else
        {
            matrices.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);

            if (this.rotateAngleZ != 0.0F)
            {
                matrices.mulPose(new Quaternionf().rotationZ(this.rotateAngleZ));
            }

            if (this.rotateAngleY != 0.0F)
            {
                matrices.mulPose(new Quaternionf().rotationY(this.rotateAngleY));
            }

            if (this.rotateAngleX != 0.0F)
            {
                matrices.mulPose(new Quaternionf().rotationX(this.rotateAngleX));
            }
        }

        matrices.scale(this.scaleX, this.scaleY, this.scaleZ);
    }

    public void computeCachedTranslation(MatrixUtils.Transformation modelView)
    {
        this.cachedTranslation.set(this.rotationPointX / 16,
            (this.limb.parent.isEmpty() ? this.rotationPointY - 24 : this.rotationPointY) / 16,
            this.rotationPointZ / 16);

        if (modelView != null)
        {
            Matrix3f transformation = new Matrix3f(modelView.getRotation3f());

            transformation.mul(modelView.getScale3f());
            transformation.transform(this.cachedTranslation);
        }

        if (this.parent != null)
        {
            this.cachedTranslation.add(this.parent.cachedTranslation);
        }
    }

    public void render(PoseStack matrices, VertexConsumer consumer, float scale, float r, float g, float b, float a, int light, int overlay)
    {
        if (this.isHidden || !this.showModel)
        {
            return;
        }

        if (!this.compiled)
        {
            this.bake();
        }

        if (MatrixUtils.matrix != null)
        {
            this.computeCachedTranslation(null);
        }

        matrices.pushPose();
        this.pushTransform(matrices, scale);

        this.renderRenderer(matrices, consumer, scale, r, g, b, a, light, overlay);

        for (ModelCustomRenderer child : this.childModels)
        {
            child.render(matrices, consumer, scale, r, g, b, a, light, overlay);
        }

        this.updateObbs(matrices);

        matrices.popPose();
    }

    public void updateObbs(PoseStack matrices)
    {
        if (this.model == null || this.limb == null)
        {
            return;
        }

        Map<ModelLimb, List<OrientedBB>> limbs = this.model.getOrientedBBs();

        if (limbs == null)
        {
            return;
        }

        List<OrientedBB> obbs = limbs.get(this.limb);

        if (obbs == null)
        {
            return;
        }

        for (OrientedBB obb : obbs)
        {
            if (MatrixUtils.matrix != null && matrices != null)
            {
                MatrixUtils.Transformation modelView = MatrixUtils.extractTransformations(MatrixUtils.matrix,
                    RenderingUtilsClient.toVecmath(matrices.last().pose()));

                obb.rotation.set(modelView.getRotation3f());
                obb.offset.set(modelView.getTranslation3f());
                obb.scale.set(modelView.getScale3f());
            }

            obb.buildCorners();
        }
    }

    public void renderForStencil(PoseStack matrices, StencilConsumers buffers, float scale, int light, int overlay)
    {
        if (this.isHidden || !this.showModel)
        {
            return;
        }

        if (!this.compiled)
        {
            this.bake();
        }

        if (MatrixUtils.matrix != null)
        {
            this.computeCachedTranslation(null);
        }

        matrices.pushPose();
        this.pushTransform(matrices, scale);

        float[] tint = this.resolveLimbTint(1F, 1F, 1F, 1F);

        if (tint != null)
        {
            /* Flush whatever the previous limb emitted, THEN set this limb's
             * stencil index, THEN emit this limb's geometry. */
            VertexConsumer consumer = buffers.flushAndGet();

            if (this.stencilRendering)
            {
                this.emitStencilFunc();
                this.stencilRendering = false;
            }

            int effectiveLight = this.resolveLimbLight(light);

            this.emit(matrices, consumer, scale, tint[0], tint[1], tint[2], tint[3], effectiveLight, overlay);
        }

        for (ModelCustomRenderer child : this.childModels)
        {
            child.renderForStencil(matrices, buffers, scale, light, overlay);
        }

        matrices.popPose();
    }

    public interface StencilConsumers
    {
        VertexConsumer flushAndGet();
    }

    protected void renderRenderer(PoseStack matrices, VertexConsumer consumer, float scale, float r, float g, float b, float a, int light, int overlay)
    {
        float[] tint = this.resolveLimbTint(r, g, b, a);

        if (tint == null)
        {
            return;
        }

        if (this.stencilRendering)
        {
            this.emitStencilFunc();
            this.stencilRendering = false;
        }

        this.emit(matrices, consumer, scale, tint[0], tint[1], tint[2], tint[3], this.resolveLimbLight(light), overlay);
    }

    protected float[] resolveLimbTint(float r, float g, float b, float a)
    {
        if (this.limb.opacity <= 0)
        {
            return null;
        }

        float lr = this.limb.color[0];
        float lg = this.limb.color[1];
        float lb = this.limb.color[2];
        float la = this.limb.opacity;

        if (this.trasnform instanceof LimbProperties)
        {
            LimbProperties prop = (LimbProperties) this.trasnform;

            if (prop.color.a <= 0)
            {
                return null;
            }

            lr = prop.color.r;
            lg = prop.color.g;
            lb = prop.color.b;
            la = prop.color.a;
        }

        return new float[] {r * lr, g * lg, b * lb, a * la};
    }

    protected int resolveLimbLight(int light)
    {
        int effective = this.limb.lighting ? light : fullBrightBlockKeepSky(light);

        if (this.trasnform instanceof LimbProperties)
        {
            effective = ((LimbProperties) this.trasnform).applyGlow(effective);
        }

        return effective;
    }

    private void emitStencilFunc()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.getWindow() == null)
        {
            return;
        }

        try
        {
            org.lwjgl.opengl.GL11.glStencilFunc(org.lwjgl.opengl.GL11.GL_ALWAYS, this.stencilIndex, -1);
        }
        catch (Throwable t)
        {
        }
    }

    /**
     * Emit baked box quads. Subclasses override for mesh geometry.
     */
    protected void emit(PoseStack matrices, VertexConsumer consumer, float scale, float r, float g, float b, float a, int light, int overlay)
    {
        if (this.limb != null && this.limb.is3D)
        {
            this.emitExtruded(matrices, consumer, r, g, b, a, light, overlay);

            return;
        }

        if (LimbGeometryCache.isEnabled() && LimbGeometryCache.isCacheable(this))
        {
            LimbGeometryCache.emit(this, matrices, consumer, scale, r, g, b, a, light, overlay);

            return;
        }

        PoseStack.Pose entry = matrices.last();
        Matrix4f pose = entry.pose();

        for (float[][] box : this.baked)
        {
            for (float[] v : box)
            {
                consumer.addVertex(pose, v[0] * scale, v[1] * scale, v[2] * scale)
                    .setColor(r, g, b, a)
                    .setUv(v[3], v[4])
                    .setOverlay(overlay)
                    .setLight(light)
                    .setNormal(entry, v[5], v[6], v[7]);
            }
        }
    }

    private void emitExtruded(PoseStack matrices, VertexConsumer consumer, float r, float g, float b, float a, int light, int overlay)
    {
        ResourceLocation skin = RenderCustomModel.lastSkin;

        if (skin == null || this.model == null || this.model.model == null)
        {
            return;
        }

        ModelExtrudedLayer.render3DLayer(this, skin,
            new ModelExtrudedLayer.ExtrudeParams(this.limb, this.model.model),
            consumer, matrices.last(), light, overlay, r, g, b, a);
    }

    public void postRender(PoseStack matrices, float scale)
    {
        if (this.parent != null)
        {
            this.parent.postRender(matrices, scale);
        }

        if (this.isHidden || !this.showModel)
        {
            return;
        }

        this.pushTransform(matrices, scale);
    }

    public void delete()
    {
        LimbGeometryCache.invalidate(this);

        this.baked = null;
        this.compiled = false;
    }
}
