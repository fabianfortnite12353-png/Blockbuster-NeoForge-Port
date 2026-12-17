package mchorse.blockbuster.mixin.client;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.KeyboardHandler;
import mchorse.blockbuster.client.render.GunArmPose;
import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.utils.NBTUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerRenderer.class)
public class PlayerEntityRendererArmPoseMixin
{
    @Inject(method = "getArmPose", at = @At("RETURN"), cancellable = true)
    private static void blockbuster$onGetArmPose(AbstractClientPlayer player, InteractionHand hand, CallbackInfoReturnable<HumanoidModel.ArmPose> info)
    {
        ItemStack stack = player.getItemInHand(hand);

        if (stack.getItem() != Blockbuster.GUN)
        {
            return;
        }

        GunProps props = NBTUtils.getGunProps(stack);

        if (props == null)
        {
            return;
        }

        boolean shootKeyDown = KeyboardHandler.gunShoot != null && KeyboardHandler.gunShoot.isDown();

        if (GunArmPose.shouldUseShootingPose(props.alwaysArmsShootingPose, props.enableArmsShootingPose, shootKeyDown))
        {
            info.setReturnValue(HumanoidModel.ArmPose.BOW_AND_ARROW);
        }
    }
}
