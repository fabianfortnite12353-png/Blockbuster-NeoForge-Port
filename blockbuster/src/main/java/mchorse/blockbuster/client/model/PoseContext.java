package mchorse.blockbuster.client.model;

import java.util.function.BooleanSupplier;
import net.minecraft.world.item.UseAnim;

public class PoseContext
{
    /* ----- Core animation drivers (vanilla setRotationAngles args) ------- */

    /** Walk cycle phase. Vanilla {@code LimbAnimator.getPos(tickDelta)}. */
    public float limbSwing;
    /** Walk cycle amplitude (0 = still). Vanilla {@code LimbAnimator.getSpeed}. */
    public float limbSwingAmount;
    /** {@code entity.age + tickDelta}. Drives idle/wing oscillation. */
    public float ageInTicks;
    /** Head yaw relative to body, degrees. */
    public float netHeadYaw;
    /** Head pitch, degrees. */
    public float headPitch;
    /** Hand-swing (swiping) progress in [0, 1]; vanilla {@code getHandSwingProgress}. */
    public float swingProgress;

    /* ----- Entity classification --------------------------------------- */

    public boolean living = true;

    /* ----- Swinging (elytra damping) ----------------------------------- */

    public int ticksElytraFlying;
    public double motionX;
    public double motionY;
    public double motionZ;

    /* ----- Roll (Aperture / actor) ------------------------------------- */

    public float roll;

    /* ----- Cape physics ------------------------------------------------ */

    public boolean capeActive;
    /** Lerped cape-anchor minus lerped entity position, world space. */
    public double capeDX;
    public double capeDY;
    public double capeDZ;
    /** Lerped render yaw offset (body yaw), degrees. */
    public float bodyYaw;
    public float cameraYaw;
    /** Lerped walk distance ({@code distanceWalkedModified}). */
    public float distanceWalked;

    /** Ground contact (chicken flap gate, squid). */
    public boolean onGround = true;
    /** In-water flag (squid tentacle animation). */
    public boolean inWater;

    /* ----- setHands inputs --------------------------------------------- */

    public boolean rightItemPresent;
    public boolean leftItemPresent;
    public int itemInUseCount;
    public UseAnim rightUseAction = UseAnim.NONE;
    /** Off-hand item use action. */
    public UseAnim leftUseAction = UseAnim.NONE;

    public boolean rightItemIsGun;
    public boolean gunAlwaysArmsShootingPose;
    public boolean gunEnableArmsShootingPose;
    public BooleanSupplier gunShoot = () -> false;

    public PoseContext()
    {}

    public PoseContext(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch)
    {
        this.limbSwing = limbSwing;
        this.limbSwingAmount = limbSwingAmount;
        this.ageInTicks = ageInTicks;
        this.netHeadYaw = netHeadYaw;
        this.headPitch = headPitch;
    }
}
