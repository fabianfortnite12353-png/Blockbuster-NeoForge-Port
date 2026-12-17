package mchorse.blockbuster.events;

import mchorse.blockbuster.client.KeyboardHandler;
import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.item.GunState;
import mchorse.blockbuster.common.item.ItemGun;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.guns.PacketGunInteract;
import mchorse.blockbuster.network.common.guns.PacketGunReloading;
import mchorse.blockbuster.utils.NBTUtils;
import mchorse.blockbuster.fabric.ClientTickEvents;
import mchorse.blockbuster.fabric.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.platform.InputConstants;

public class GunShootHandler
{
    public static final int BLOCKED_ATTACK_COOLDOWN = 10000;

    private static GunShootHandler instance;

    private boolean canBeShotPress = true;
    private boolean canBeReloaded = true;

    public static void install()
    {
        if (instance != null)
        {
            return;
        }

        instance = new GunShootHandler();

        ClientTickEvents.END_CLIENT_TICK.register(instance::onTick);
    }

    /** The installed handler, or {@code null} before {@link #install()}. */
    public static GunShootHandler get()
    {
        return instance;
    }

    public void onTick(Minecraft mc)
    {
        if (mc == null || mc.player == null)
        {
            return;
        }

        /* Unconditional, and before the gun gate: the slot has to belong to the
         * attack bind whether or not a gun is held, or punching and mining stay
         * dead everywhere. */
        yieldAttackKeySlot(mc);

        ItemStack stack = mc.player.getMainHandItem();

        if (stack.getItem() instanceof ItemGun)
        {
            this.blockLeftClick(mc);
            this.handleShootKey(mc, stack);
            this.handleReloading(mc, stack);
        }
    }

    private void handleShootKey(Minecraft mc, ItemStack stack)
    {
        GunProps props = NBTUtils.getGunProps(stack);

        if (props == null)
        {
            return;
        }

        if (shootDown(mc))
        {
            if (this.canBeShotPress && props.storedShotDelay == 0 && props.state == GunState.READY_TO_SHOOT)
            {
                Dispatcher.sendToServer(new PacketGunInteract(stack, mc.player.getId()));

                this.canBeShotPress = false;

                return;
            }

            if (props.storedShotDelay == 0 && props.shootWhenHeld)
            {
                this.canBeShotPress = true;
            }
        }
        else
        {
            this.canBeShotPress = true;
        }
    }

    private void handleReloading(Minecraft mc, ItemStack stack)
    {
        GunProps props = NBTUtils.getGunProps(stack);

        if (props == null)
        {
            return;
        }

        if (down(KeyboardHandler.gunReload) && this.canBeReloaded && props.state == GunState.READY_TO_SHOOT)
        {
            Dispatcher.sendToServer(new PacketGunReloading(stack, mc.player.getId()));

            this.canBeReloaded = false;
        }
        else
        {
            this.canBeReloaded = true;
        }
    }

    private void blockLeftClick(Minecraft mc)
    {
        if (conflicts(KeyboardHandler.gunShoot, mc.options == null ? null : mc.options.keyAttack))
        {
            mc.missTime = BLOCKED_ATTACK_COOLDOWN;
        }
    }

    public static boolean conflicts(KeyMapping shoot, KeyMapping attack)
    {
        return shoot != null && attack != null && shoot.same(attack);
    }

    private static void yieldAttackKeySlot(Minecraft mc)
    {
        KeyMapping shoot = KeyboardHandler.gunShoot;
        KeyMapping attack = mc.options == null ? null : mc.options.keyAttack;

        if (!conflicts(shoot, attack))
        {
            return;
        }

        InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(attack);

        /* Both unbound also compares equal above; that shared slot is inert
         * (nothing ever presses the unknown key), so leave it alone. */
        if (key == null || key.equals(InputConstants.UNKNOWN))
        {
            return;
        }

        /* NeoForge: KeyMapping.MAP is a KeyMappingLookup that keeps and presses
         * EVERY mapping bound to a key (conflict-context filtered), so there is no
         * one-binding-per-key starvation to undo here any more. Nothing to yield. */
    }

    private static boolean shootDown(Minecraft mc)
    {
        KeyMapping shoot = KeyboardHandler.gunShoot;
        KeyMapping attack = mc.options == null ? null : mc.options.keyAttack;

        return conflicts(shoot, attack) ? down(shoot) || down(attack) : down(shoot);
    }

    private static boolean down(KeyMapping binding)
    {
        return binding != null && binding.isDown();
    }
}
