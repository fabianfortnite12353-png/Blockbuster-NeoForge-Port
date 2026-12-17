package mchorse.chameleon.lib.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.vecmath.Vector3f;
import javax.vecmath.Vector4f;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import mchorse.chameleon.lib.data.model.ModelBone;
import mchorse.chameleon.lib.data.model.ModelCube;
import mchorse.chameleon.lib.data.model.ModelQuad;
import mchorse.chameleon.lib.data.model.ModelVertex;
import mchorse.chameleon.lib.utils.MatrixStack;
import mchorse.mclib.utils.Interpolation;
import net.minecraft.client.renderer.LightTexture;

public class ChameleonCubeRenderer implements IChameleonRenderProcessor
{
    private float r;
    private float g;
    private float b;
    private float a;

    /* Temporary variables to avoid allocating and GC vectors */
    private Vector3f normal = new Vector3f();
    private Vector4f vertex = new Vector4f();

    private com.mojang.blaze3d.vertex.PoseStack matrices;
    private int light;
    private int overlay;

    public void setup(com.mojang.blaze3d.vertex.PoseStack matrices, int light, int overlay)
    {
        this.matrices = matrices;
        this.light = light;
        this.overlay = overlay;
    }

    private int packLight(ModelBone bone)
    {
        int lightX = this.light & 0xFFFF;
        int lightY = (this.light >> 16) & 0xFFFF;

        if (bone.absoluteBrightness)
        {
            lightX = 0;
        }

        lightX = (int) Interpolation.LINEAR.interpolate(lightX, 240, bone.glow);

        return (lightX & 0xFFFF) | ((lightY & 0xFFFF) << 16);
    }

    @Override
    public boolean renderBone(VertexConsumer builder, MatrixStack stack, ModelBone bone)
    {
        this.r = bone.color.r;
        this.g = bone.color.g;
        this.b = bone.color.b;
        this.a = bone.color.a;

        int packed = this.packLight(bone);

        for (ModelCube cube : bone.cubes)
        {
            this.renderCube(builder, stack, cube, packed);
        }

        return false;
    }

    private void renderCube(VertexConsumer builder, MatrixStack stack, ModelCube cube, int packed)
    {
        com.mojang.blaze3d.vertex.PoseStack.Pose entry = this.matrices.last();
        Matrix4f pose = entry.pose();
        Matrix3f normalMatrix = entry.normal();

        stack.push();
        stack.moveToCubePivot(cube);
        stack.rotateCube(cube);
        stack.moveBackFromCubePivot(cube);

        for (ModelQuad quad : cube.quads)
        {
            this.normal.set(quad.normal.x, quad.normal.y, quad.normal.z);
            stack.getNormalMatrix().transform(this.normal);

            if (this.normal.getX() < 0 && (cube.size.y == 0 || cube.size.z == 0)) this.normal.x *= -1;
            if (this.normal.getY() < 0 && (cube.size.x == 0 || cube.size.z == 0)) this.normal.y *= -1;
            if (this.normal.getZ() < 0 && (cube.size.x == 0 || cube.size.y == 0)) this.normal.z *= -1;

            for (ModelVertex vertex : quad.vertices)
            {
                this.vertex.set(vertex.position);
                this.vertex.w = 1;
                stack.getModelMatrix().transform(this.vertex);

                builder.addVertex(pose, this.vertex.x, this.vertex.y, this.vertex.z)
                    .setColor(this.r, this.g, this.b, this.a)
                    .setUv(vertex.uv.x, vertex.uv.y)
                    .setOverlay(this.overlay)
                    .setLight(packed)
                    .setNormal(entry, this.normal.x, this.normal.y, this.normal.z);
            }
        }

        stack.pop();
    }
}
