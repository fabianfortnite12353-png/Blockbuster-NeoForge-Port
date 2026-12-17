package mchorse.blockbuster.client.model;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.api.ModelLimb;
import mchorse.blockbuster.api.ModelTransform;
import mchorse.blockbuster.api.formats.Mesh;
import mchorse.blockbuster.api.formats.vox.MeshesVOX;
import mchorse.blockbuster.api.formats.vox.data.VoxTexture;
import mchorse.blockbuster.client.compat.iris.IrisPbrGifBridge;
import mchorse.blockbuster.client.textures.MaterialTextures;
import mchorse.blockbuster.client.textures.TextureRegistry;
import mchorse.blockbuster.client.textures.VoxPaletteTexture;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.concurrent.atomic.AtomicInteger;

public class ModelVoxRenderer extends ModelCustomRenderer
{
    public static final ResourceLocation VOXTEX = new ResourceLocation("blockbuster", "textures/dynamic_vox");

    private static final AtomicInteger PALETTE_SERIAL = new AtomicInteger();

    public MeshesVOX mesh;
    public VoxTexture texture;

    public net.minecraft.resources.ResourceLocation paletteTex;

    /** Transformed triangle-soup vertices [x,y,z,u,v,nx,ny,nz]. */
    protected float[][] verts;

    public ModelVoxRenderer(ModelCustom model, ModelLimb limb, ModelTransform transform, MeshesVOX mesh)
    {
        super(model, limb, transform);

        this.mesh = mesh;
        this.min = mesh.getMin();
        this.max = mesh.getMax();
    }

    public float[][] bakeVertices()
    {
        Mesh mesh = this.mesh.build();

        float[][] out = new float[mesh.triangles][];

        for (int i = 0, c = mesh.triangles; i < c; i++)
        {
            float x = (mesh.posData[i * 3] - this.limb.origin[0]) / 16F;
            float y = -(mesh.posData[i * 3 + 1] - this.limb.origin[1]) / 16F;
            float z = (mesh.posData[i * 3 + 2] - this.limb.origin[2]) / 16F;

            float u = mesh.texData[i * 2];
            float v = mesh.texData[i * 2 + 1];

            float nx = mesh.normData[i * 3];
            float ny = -mesh.normData[i * 3 + 1];
            float nz = mesh.normData[i * 3 + 2];

            out[i] = new float[] {x, y, z, u, v, nx, ny, nz};
        }

        return out;
    }

    @Override
    public void bake()
    {
        this.verts = this.bakeVertices();
        this.texture = new VoxTexture(this.mesh.document.palette, this.limb.specular);
        this.mesh = null;
        this.compiled = true;

        this.uploadPalette();
    }

    protected void uploadPalette()
    {
        if (this.texture == null || Minecraft.getInstance() == null)
        {
            return;
        }

        try
        {
            net.minecraft.resources.ResourceLocation id = this.paletteTex != null
                ? this.paletteTex
                : net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(VOXTEX.getResourceDomain(), VOXTEX.getResourcePath() + "_" + PALETTE_SERIAL.getAndIncrement());

            VoxPaletteTexture palette = new VoxPaletteTexture(this.texture);

            TextureRegistry.get().register(id, palette);

            this.paletteTex = id;

            IrisPbrGifBridge.trackPalette(palette);
        }
        catch (Throwable t)
        {
            /* Total: a palette that will not upload draws with the model's own
             * skin rather than crashing the limb. */
            Blockbuster.LOGGER.warn("Failed to upload a VOX palette texture", t);
        }
    }

    @Override
    protected void emit(PoseStack matrices, VertexConsumer consumer, float scale, float r, float g, float b, float a, int light, int overlay)
    {
        this.emit(matrices, consumer, MaterialTextures.ambient(), r, g, b, a, light, overlay);
    }

    public void emit(PoseStack matrices, VertexConsumer consumer, MaterialTextures.Consumers consumers, float r, float g, float b, float a, int light, int overlay)
    {
        PoseStack.Pose entry = matrices.last();
        Matrix4f pose = entry.pose();

        consumer = MaterialTextures.pick(consumers, this.paletteTex, consumer);

        for (int i = 0; i < this.verts.length; i += 3)
        {
            /* Emit each triangle as a degenerate quad (repeat the last vertex)
             * so it fits the entity quad vertex format. */
            emitVertex(consumer, entry, pose, this.verts[i], r, g, b, a, light, overlay);
            emitVertex(consumer, entry, pose, this.verts[i + 1], r, g, b, a, light, overlay);
            emitVertex(consumer, entry, pose, this.verts[i + 2], r, g, b, a, light, overlay);
            emitVertex(consumer, entry, pose, this.verts[i + 2], r, g, b, a, light, overlay);
        }
    }

    private static void emitVertex(VertexConsumer consumer, PoseStack.Pose entry, Matrix4f pose, float[] v, float r, float g, float b, float a, int light, int overlay)
    {
        consumer.addVertex(pose, v[0], v[1], v[2])
            .setColor(r, g, b, a)
            .setUv(v[3], v[4])
            .setOverlay(overlay)
            .setLight(light)
            .setNormal(entry, v[5], v[6], v[7]);
    }

    @Override
    public void delete()
    {
        super.delete();

        this.texture = null;

        if (this.paletteTex != null)
        {
            try
            {
                if (Minecraft.getInstance() != null)
                {
                    TextureRegistry.get().delete(this.paletteTex);
                }
            }
            catch (Throwable t)
            {
                /* Total: tearing a limb down never throws. */
            }

            this.paletteTex = null;
        }
    }
}
