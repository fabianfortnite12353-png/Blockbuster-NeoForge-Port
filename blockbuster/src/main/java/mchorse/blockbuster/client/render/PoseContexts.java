package mchorse.blockbuster.client.render;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.KeyboardHandler;
import mchorse.blockbuster.client.model.PoseContext;
import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.blockbuster.utils.NBTUtils;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class PoseContexts
{
    private PoseContexts()
    {}

    public static PoseContext fromEntity(LivingEntity entity, float partialTicks)
    {
        PoseContext context = new PoseContext();

        if (entity == null)
        {
            return context;
        }

        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float headYaw = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);

        context.limbSwing = entity.walkAnimation.position(partialTicks);
        context.limbSwingAmount = entity.walkAnimation.speed(partialTicks);
        context.ageInTicks = entity.tickCount + partialTicks;
        context.netHeadYaw = headYaw - bodyYaw;
        context.headPitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        context.swingProgress = entity.getAttackAnim(partialTicks);

        context.living = true;
        context.bodyYaw = bodyYaw;

        context.ticksElytraFlying = entity.getFallFlyingTicks();

        context.roll = EntityUtils.getRoll(entity, context.ageInTicks % 1);

        Vec3 velocity = entity.getDeltaMovement();

        context.motionX = velocity.x;
        context.motionY = velocity.y;
        context.motionZ = velocity.z;

        context.onGround = entity.onGround();
        context.inWater = entity.isInWater();

        context.distanceWalked = Mth.lerp(partialTicks, entity.walkDistO, entity.walkDist);

        if (entity instanceof Player)
        {
            Player player = (Player) entity;

            context.cameraYaw = Mth.lerp(partialTicks, player.oBob, player.bob);
        }

        applyHands(context, entity);

        return context;
    }

    private static void applyHands(PoseContext context, LivingEntity entity)
    {
        ItemStack right = entity.getMainHandItem();
        ItemStack left = entity.getOffhandItem();

        context.rightItemPresent = right != null && !right.isEmpty();
        context.leftItemPresent = left != null && !left.isEmpty();
        context.itemInUseCount = entity.getUseItemRemainingTicks();

        if (context.rightItemPresent)
        {
            context.rightUseAction = right.getUseAnimation();
        }

        if (context.leftItemPresent)
        {
            context.leftUseAction = left.getUseAnimation();
        }

        if (context.rightItemPresent && right.getItem() == Blockbuster.GUN)
        {
            GunProps props = NBTUtils.getGunProps(right);

            if (props != null)
            {
                context.rightItemIsGun = true;
                context.gunAlwaysArmsShootingPose = props.alwaysArmsShootingPose;
                context.gunEnableArmsShootingPose = props.enableArmsShootingPose;
                context.gunShoot = () -> KeyboardHandler.gunShoot != null && KeyboardHandler.gunShoot.isDown();
            }
        }
    }

    public static void applyCape(PoseContext context, LivingEntity entity, float partialTicks,
        double prevCapeX, double capeX, double prevCapeY, double capeY, double prevCapeZ, double capeZ)
    {
        if (context == null || entity == null)
        {
            return;
        }

        context.capeActive = true;
        context.capeDX = Mth.lerp(partialTicks, prevCapeX, capeX) - Mth.lerp(partialTicks, entity.xo, entity.getX());
        context.capeDY = Mth.lerp(partialTicks, prevCapeY, capeY) - Mth.lerp(partialTicks, entity.yo, entity.getY());
        context.capeDZ = Mth.lerp(partialTicks, prevCapeZ, capeZ) - Mth.lerp(partialTicks, entity.zo, entity.getZ());
    }
}
