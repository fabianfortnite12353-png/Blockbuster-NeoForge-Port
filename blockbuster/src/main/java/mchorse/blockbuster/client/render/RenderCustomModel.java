package mchorse.blockbuster.client.render;

import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.api.ModelPose;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import mchorse.blockbuster.client.model.PoseContext;
import mchorse.mclib.utils.MatrixUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.bodypart.IBodyPartProvider;
import mchorse.metamorph.client.render.MorphNameplate;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import javax.vecmath.Matrix4f;

public class RenderCustomModel
{
    public static net.minecraft.resources.ResourceLocation lastTexture;

    public static ResourceLocation lastSkin;

    public static final net.minecraft.resources.ResourceLocation BLANK_SKIN = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("blockbuster", "textures/entity/pixel.png");

    public static void bindLastTexture(net.minecraft.resources.ResourceLocation location)
    {
        lastTexture = location;
        lastSkin = null;
    }

    public static void bindLastTexture(ResourceLocation skin, net.minecraft.resources.ResourceLocation resolved)
    {
        lastTexture = resolved;
        lastSkin = skin;
    }

    public static net.minecraft.resources.ResourceLocation skinOrBlank(net.minecraft.resources.ResourceLocation skin, Model data)
    {
        if (skin != null)
        {
            return skin;
        }

        return data != null && data.providesMtl ? BLANK_SKIN : null;
    }

    public IModelCustomMorph current;

    public ModelCustom mainModel;

    public PoseContext poseContext;

    /* Ref-counted matrix capture for recursive morph renders (morph inside a
     * body part inside a morph): only the outermost capturer releases. */
    private int captured;
    private boolean capturedByMe;

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public void setupModel(LivingEntity entity, float partialTicks)
    {
        ModelCustom model = null;
        ModelPose pose = null;

        if (this.current != null)
        {
            model = ModelCustom.MODELS.get(this.current.getKey());
            pose = this.current.getPose(entity, partialTicks);
        }

        if (model != null)
        {
            if (pose == null)
            {
                pose = model.model.getPose("standing");
            }

            model.materials = this.current.getMaterials();
            model.shapes = this.current.getShapesForRendering(partialTicks);
            model.pose = pose;
            model.current = this.current;
        }

        this.mainModel = model;
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public void captureMatrix(Matrix4f modelView)
    {
        if (this.captured == 0)
        {
            this.capturedByMe = MatrixUtils.captureMatrix(modelView);
        }

        this.captured++;
    }

    public void releaseMatrixRef()
    {
        if (this.captured > 0)
        {
            this.captured--;

            if (this.captured == 0 && this.capturedByMe)
            {
                MatrixUtils.releaseMatrix();

                this.capturedByMe = false;
            }
        }
    }

    public int getCaptured()
    {
        return this.captured;
    }

    public boolean isCapturedByMe()
    {
        return this.capturedByMe;
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public enum RotationMode
    {
        /** Player sleeping in a bed. */
        SLEEPING,
        /** Flying an elytra. */
        ELYTRA,
        /** Everything else (all rotations handled by vanilla super). */
        NORMAL
    }

    /** Axis of a single rotation op. */
    public enum RotAxis
    {
        X, Y, Z
    }

    /** One {@code GlStateManager.rotate(deg, axis)} op, angle in degrees. */
    public static final class Rotation
    {
        public final float degrees;
        public final RotAxis axis;

        public Rotation(float degrees, RotAxis axis)
        {
            this.degrees = degrees;
            this.axis = axis;
        }
    }

    public static final class ApplyRotationsInput
    {
        public final RotationMode mode;
        /** SLEEPING: bed orientation degrees; death-max rotation degrees. */
        public final float bedOrientationDegrees;
        public final float deathMaxRotation;
        /** ELYTRA: elytra-flying ticks + partialTicks already summed. */
        public final float ticksElytraFlying;
        public final float rotationPitch;
        public final double motionX;
        public final double motionZ;
        public final double lookX;
        public final double lookZ;

        public final float bodyYaw;
        public final int deathTime;
        /** Partial ticks, needed by the death-spin ramp only. */
        public final float partialTicks;
        /** Dinnerbone/Grumm ({@code LivingEntityRenderer.shouldFlipUpsideDown}). */
        public final boolean flipUpsideDown;
        public final float entityHeight;

        private ApplyRotationsInput(RotationMode mode, float bedOrientationDegrees, float deathMaxRotation,
            float ticksElytraFlying, float rotationPitch, double motionX, double motionZ, double lookX, double lookZ,
            float bodyYaw, int deathTime, float partialTicks, boolean flipUpsideDown, float entityHeight)
        {
            this.mode = mode;
            this.bedOrientationDegrees = bedOrientationDegrees;
            this.deathMaxRotation = deathMaxRotation;
            this.ticksElytraFlying = ticksElytraFlying;
            this.rotationPitch = rotationPitch;
            this.motionX = motionX;
            this.motionZ = motionZ;
            this.lookX = lookX;
            this.lookZ = lookZ;
            this.bodyYaw = bodyYaw;
            this.deathTime = deathTime;
            this.partialTicks = partialTicks;
            this.flipUpsideDown = flipUpsideDown;
            this.entityHeight = entityHeight;
        }

        public static ApplyRotationsInput normal()
        {
            return new ApplyRotationsInput(RotationMode.NORMAL, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, 0);
        }

        public static ApplyRotationsInput sleeping(float bedOrientationDegrees, float deathMaxRotation)
        {
            return new ApplyRotationsInput(RotationMode.SLEEPING, bedOrientationDegrees, deathMaxRotation, 0, 0, 0, 0, 0, 0,
                0, 0, 0, false, 0);
        }

        public static ApplyRotationsInput elytra(float ticksElytraFlying, float rotationPitch,
            double motionX, double motionZ, double lookX, double lookZ)
        {
            return new ApplyRotationsInput(RotationMode.ELYTRA, 0, 0, ticksElytraFlying, rotationPitch,
                motionX, motionZ, lookX, lookZ, 0, 0, 0, false, 0);
        }

        public ApplyRotationsInput withVanilla(float bodyYaw, int deathTime, float partialTicks,
            boolean flipUpsideDown, float entityHeight)
        {
            return new ApplyRotationsInput(this.mode, this.bedOrientationDegrees, this.deathMaxRotation,
                this.ticksElytraFlying, this.rotationPitch, this.motionX, this.motionZ, this.lookX, this.lookZ,
                bodyYaw, deathTime, partialTicks, flipUpsideDown, entityHeight);
        }

        public static ApplyRotationsInput of(LivingEntity entity, float partialTicks)
        {
            if (entity == null)
            {
                return normal();
            }

            float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
            boolean flip = LivingEntityRenderer.isEntityUpsideDown(entity);
            boolean player = entity instanceof Player;

            ApplyRotationsInput in;

            switch (modeOf(entity.isAlive(), player, entity.isSleeping(), entity.isFallFlying()))
            {
                case SLEEPING:
                    in = sleeping(bedOrientationDegrees(entity.getBedOrientation()), DEATH_MAX_ROTATION);
                    break;

                case ELYTRA:
                {
                    Vec3 look = entity.getViewVector(partialTicks);
                    Vec3 motion = entity.getDeltaMovement();

                    in = elytra(entity.getFallFlyingTicks() + partialTicks, entity.getXRot(),
                        motion.x, motion.z, look.x, look.z);
                    break;
                }

                case NORMAL:
                default:
                    in = normal();
                    break;
            }

            return in.withVanilla(bodyYaw, entity.deathTime, partialTicks, flip, entity.getBbHeight());
        }
    }

    public static final float DEATH_MAX_ROTATION = 90.0F;

    public static final float MODEL_Y_OFFSET = -1.501F;

    public static RotationMode modeOf(boolean alive, boolean isPlayer, boolean sleeping, boolean fallFlying)
    {
        if (alive && isPlayer && sleeping)
        {
            return RotationMode.SLEEPING;
        }

        if (fallFlying)
        {
            return RotationMode.ELYTRA;
        }

        return RotationMode.NORMAL;
    }

    public static float bedOrientationDegrees(Direction direction)
    {
        if (direction == null)
        {
            return 0.0F;
        }

        switch (direction)
        {
            case SOUTH:
                return 90.0F;
            case WEST:
                return 0.0F;
            case NORTH:
                return 270.0F;
            case EAST:
                return 180.0F;
            default:
                return 0.0F;
        }
    }

    public static List<Rotation> blockbusterRotations(ApplyRotationsInput in)
    {
        List<Rotation> ops = new ArrayList<Rotation>();

        switch (in.mode)
        {
            case SLEEPING:
                ops.add(new Rotation(in.bedOrientationDegrees, RotAxis.Y));
                ops.add(new Rotation(in.deathMaxRotation, RotAxis.Z));
                ops.add(new Rotation(270.0F, RotAxis.Y));
                break;

            case ELYTRA:
            {
                float f = in.ticksElytraFlying;
                float f1 = clamp(f * f / 100.0F, 0.0F, 1.0F);

                ops.add(new Rotation(f1 * (-90.0F - in.rotationPitch), RotAxis.X));

                double d0 = in.motionX * in.motionX + in.motionZ * in.motionZ;
                double d1 = in.lookX * in.lookX + in.lookZ * in.lookZ;

                if (d0 > 0.0D && d1 > 0.0D)
                {
                    double d2 = (in.motionX * in.lookX + in.motionZ * in.lookZ) / (Math.sqrt(d0) * Math.sqrt(d1));
                    double d3 = in.motionX * in.lookZ - in.motionZ * in.lookX;

                    ops.add(new Rotation((float) (Math.signum(d3) * Math.acos(d2)) * 180.0F / (float) Math.PI, RotAxis.Y));
                }

                break;
            }

            case NORMAL:
            default:
                break;
        }

        return ops;
    }

    /** Apply a {@link #blockbusterRotations} list to a live {@link PoseStack}. */
    public static void applyRotations(PoseStack matrices, ApplyRotationsInput in)
    {
        for (Rotation op : blockbusterRotations(in))
        {
            rotate(matrices, op.degrees, op.axis);
        }
    }

    private static void rotate(PoseStack matrices, float degrees, RotAxis axis)
    {
        switch (axis)
        {
            case X:
                matrices.mulPose(Axis.XP.rotationDegrees(degrees));
                break;
            case Y:
                matrices.mulPose(Axis.YP.rotationDegrees(degrees));
                break;
            case Z:
                matrices.mulPose(Axis.ZP.rotationDegrees(degrees));
                break;
        }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static final class VanillaOp
    {
        public final RotAxis axis;
        public final float degrees;
        /** Y translation, when {@link #axis} is null. */
        public final float translateY;

        private VanillaOp(RotAxis axis, float degrees, float translateY)
        {
            this.axis = axis;
            this.degrees = degrees;
            this.translateY = translateY;
        }

        public static VanillaOp rotate(float degrees, RotAxis axis)
        {
            return new VanillaOp(axis, degrees, 0F);
        }

        public static VanillaOp liftY(float y)
        {
            return new VanillaOp(null, 0F, y);
        }

        public boolean isRotation()
        {
            return this.axis != null;
        }
    }

    public static List<VanillaOp> vanillaRotations(ApplyRotationsInput in)
    {
        List<VanillaOp> ops = new ArrayList<VanillaOp>();

        ops.add(VanillaOp.rotate(180.0F - in.bodyYaw, RotAxis.Y));

        if (in.deathTime > 0)
        {
            float f = ((float) in.deathTime + in.partialTicks - 1.0F) / 20.0F * 1.6F;

            f = (float) Math.sqrt(f);

            if (f > 1.0F)
            {
                f = 1.0F;
            }

            ops.add(VanillaOp.rotate(f * DEATH_MAX_ROTATION, RotAxis.Z));
        }
        else if (in.flipUpsideDown)
        {
            ops.add(VanillaOp.liftY(in.entityHeight + 0.1F));
            ops.add(VanillaOp.rotate(180.0F, RotAxis.Z));
        }

        return ops;
    }

    /** Apply a {@link #vanillaRotations} list to a live {@link PoseStack}. */
    public static void applyVanillaRotations(PoseStack matrices, ApplyRotationsInput in)
    {
        for (VanillaOp op : vanillaRotations(in))
        {
            if (op.isRotation())
            {
                rotate(matrices, op.degrees, op.axis);
            }
            else
            {
                matrices.translate(0.0F, op.translateY, 0.0F);
            }
        }
    }

    public static void applyAllRotations(PoseStack matrices, ApplyRotationsInput in)
    {
        if (in.mode != RotationMode.SLEEPING)
        {
            applyVanillaRotations(matrices, in);
        }

        applyRotations(matrices, in);
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public static float[] preRenderScale(Model model, float morphScale)
    {
        return new float[]
        {
            model.scale[0] * morphScale,
            model.scale[1] * morphScale,
            model.scale[2] * morphScale
        };
    }

    /* --------------------------------------------------------------------- */
    /* First-person arm alignment formula                                    */
    /* --------------------------------------------------------------------- */

    public static float armRotationPointY(float sizeY)
    {
        return 13.8F - (sizeY > 8 ? sizeY : sizeY + 2F);
    }

    public static void positionArmLimbs(ModelCustomRenderer[] arms, boolean leftSide)
    {
        float px = leftSide ? 6.0F : -6.0F;

        for (ModelCustomRenderer arm : arms)
        {
            arm.rotateAngleX = 0;
            arm.rotationPointX = px;
            arm.rotationPointY = armRotationPointY(arm.limb.size[1]);
            arm.rotationPointZ = 0;
        }
    }

    public void renderArm(LivingEntity player, boolean leftSide, PoseStack matrices,
        VertexConsumer consumer, int light, int overlay)
    {
        if (this.mainModel == null)
        {
            return;
        }

        PoseContext context = new PoseContext();

        context.living = player != null;

        this.mainModel.setRotationAngles(context);
        this.poseContext = context;

        ModelCustomRenderer[] arms = leftSide ? this.mainModel.left : this.mainModel.right;

        if (arms == null)
        {
            return;
        }

        positionArmLimbs(arms, leftSide);

        for (ModelCustomRenderer arm : arms)
        {
            arm.render(matrices, consumer, ARM_SCALE, 1F, 1F, 1F, 1F, light, overlay);
        }
    }

    public static final float ARM_SCALE = 0.0625F;

    /* --------------------------------------------------------------------- */
    /* Nametag rule (custom-model / morph-block variant)                     */
    /* --------------------------------------------------------------------- */

    public static boolean canRenderName(boolean superCanRenderName, boolean hasCustomName, boolean isPointedEntity)
    {
        return superCanRenderName && hasCustomName && isPointedEntity;
    }

    protected boolean canRenderName(boolean vanillaRule, boolean hasCustomName, boolean hudEnabled, boolean isPointedEntity)
    {
        return canRenderName(vanillaRule, hasCustomName, isPointedEntity);
    }

    protected void renderName(LivingEntity entity, PoseStack matrices)
    {
        Minecraft mc = Minecraft.getInstance();
        MorphRenderContext frame = MorphRenderContext.current();

        if (entity == null || matrices == null || mc == null || frame == null || frame.consumers == null)
        {
            return;
        }

        boolean shown = this.canRenderName(MorphNameplate.canRenderName(entity), entity.hasCustomName(),
            Minecraft.renderNames(), mc.crosshairPickEntity == entity);

        if (!shown)
        {
            return;
        }

        Entity camera = mc.getCameraEntity();
        boolean sneaking = entity.isShiftKeyDown();

        if (camera == null || !MorphNameplate.isWithinNameDistance(entity.distanceToSqr(camera), sneaking))
        {
            return;
        }

        String name = entity.getDisplayName() == null ? "" : entity.getDisplayName().getString();

        Nameplate.draw(matrices, frame.consumers, name,
            MorphNameplate.nameHeight(entity.getBbHeight(), sneaking),
            MorphNameplate.textShift(name), sneaking, frame.light);
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public void render(LivingEntity entity, float partialTicks, ApplyRotationsInput rotations,
        PoseStack matrices, VertexConsumer consumer,
        float r, float g, float b, float a, int light, int overlay)
    {
        this.setupModel(entity, partialTicks);

        if (this.mainModel == null)
        {
            return;
        }

        matrices.pushPose();

        try
        {
            this.captureMatrix(toVecmath(matrices.last().pose()));

            /* rotateCorpse + Blockbuster's applyRotations delta. */
            applyAllRotations(matrices, rotations);

            matrices.scale(-1.0F, -1.0F, 1.0F);

            float scale = this.current == null ? 1.0F : this.current.getScale();
            float[] s = preRenderScale(this.mainModel.model, scale);
            matrices.scale(s[0], s[1], s[2]);

            matrices.translate(0.0F, MODEL_Y_OFFSET, 0.0F);

            if (entity != null)
            {
                Vec3 lerped = entity.getPosition(partialTicks);

                this.mainModel.updateObbCenters(lerped.x, lerped.y, lerped.z);
            }

            this.mainModel.render(matrices, consumer, r, g, b, a, light, overlay);

            this.renderLayers(entity, partialTicks, matrices);
        }
        finally
        {
            matrices.popPose();
        }

        this.renderName(entity, matrices);

        this.releaseMatrixRef();
    }

    protected void renderLayers(LivingEntity entity, float partialTicks, PoseStack matrices)
    {
        if (this.current == null || this.mainModel == null)
        {
            return;
        }

        AbstractMorph morph = this.current.getMorph();

        IModelCustomMorph current = this.current;
        ModelCustom mainModel = this.mainModel;
        PoseContext poseContext = this.poseContext;

        try
        {
            if (morph instanceof IBodyPartProvider)
            {
                LayerBodyPart.renderBodyParts(entity, morph,
                    ((IBodyPartProvider) morph).getBodyPart(),
                    mainModel, poseContext, partialTicks, BODY_PART_SCALE);
            }
        }
        finally
        {
            this.current = current;
            this.poseContext = poseContext;

            this.setupModel(entity, partialTicks);
        }
    }

    public static final float BODY_PART_SCALE = 0.0625F;

    private static float clamp(float value, float min, float max)
    {
        return value < min ? min : (value > max ? max : value);
    }

    private static Matrix4f toVecmath(org.joml.Matrix4f m)
    {
        return new Matrix4f(
            m.m00(), m.m10(), m.m20(), m.m30(),
            m.m01(), m.m11(), m.m21(), m.m31(),
            m.m02(), m.m12(), m.m22(), m.m32(),
            m.m03(), m.m13(), m.m23(), m.m33());
    }
}
