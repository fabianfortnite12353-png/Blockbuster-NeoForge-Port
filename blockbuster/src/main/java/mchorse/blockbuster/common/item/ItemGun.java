package mchorse.blockbuster.common.item;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.common.entity.EntityGunProjectile;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.guns.PacketGunInfo;
import mchorse.blockbuster.network.common.guns.PacketGunShot;
import mchorse.blockbuster.recording.actions.Action;
import mchorse.blockbuster.recording.actions.ShootGunAction;
import mchorse.blockbuster.utils.NBTUtils;
import mchorse.blockbuster_pack.morphs.SequencerMorph;
import mchorse.mclib.utils.Interpolation;
import mchorse.mclib.utils.OpHelper;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ItemGun extends Item implements IGunItem
{
    @Override
    public String getDescriptionId()
    {
        return "item.blockbuster.gun.name";
    }

    public interface CommandSink
    {
        void execute(Object sender, String command);
    }

    public static BiConsumer<ItemStack, ItemStack> cacheMigrator;

    public static CommandSink commandSink = (sender, command) ->
    {
        if (command == null || command.isEmpty())
        {
            return;
        }

        MinecraftServer server = null;
        CommandSourceStack source = null;

        if (sender instanceof ServerPlayer)
        {
            server = ((ServerPlayer) sender).getServer();
            source = ((ServerPlayer) sender).createCommandSourceStack();
        }
        else if (sender instanceof Entity)
        {
            server = ((Entity) sender).getServer();
            source = ((Entity) sender).createCommandSourceStack();
        }

        if (server != null && source != null)
        {
            server.getCommands().performPrefixedCommand(source, command);
        }
    };

    public static float getRandom(float a, float b)
    {
        return (float) Math.random() * (a - b) + b;
    }

    public static AbstractMorph pickProjectileMorph(GunProps props, AbstractMorph base, int i)
    {
        if (props.sequencer && base instanceof SequencerMorph)
        {
            SequencerMorph seq = (SequencerMorph) base;

            if (!seq.morphs.isEmpty())
            {
                return props.random ? seq.getRandom() : seq.get(i % seq.morphs.size());
            }
        }

        return base;
    }

    public ItemGun()
    {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack)
    {
        return UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity)
    {
        return 0;
    }

    /* ---------------------------------------------------------------------
     * Per-tick state machine (driven from PlayerHandler, START phase)
     * --------------------------------------------------------------------- */

    public static void tickHeldGun(ItemStack stack, Player player)
    {
        decreaseReload(stack, player);
        decreaseTime(stack, player);
        checkGunState(stack, player);
        checkGunReload(stack, player);
    }

    public static void decreaseTime(ItemStack stack, Player player)
    {
        GunProps props = NBTUtils.getGunProps(stack);

        if (props == null)
        {
            return;
        }

        if (props.storedShotDelay > 0)
        {
            props.storedShotDelay = Math.max(props.storedShotDelay - 1, 0);

            NBTUtils.saveGunProps(stack, props.toNBT());

            syncToSelfAndTracked(player, props);
        }
    }

    private void resetTime(ItemStack stack, Player player)
    {
        GunProps props = NBTUtils.getGunProps(stack);

        if (props == null)
        {
            return;
        }

        props.storedShotDelay = props.shotDelay;

        NBTUtils.saveGunProps(stack, props.toNBT());
    }

    public static void decreaseReload(ItemStack stack, Player player)
    {
        GunProps props = NBTUtils.getGunProps(stack);

        if (props == null)
        {
            return;
        }

        if (props.state == GunState.RELOADING)
        {
            props.storedReloadingTime = props.storedReloadingTime - 1;

            if (props.storedReloadingTime <= 0)
            {
                props.storedReloadingTime = 0;
                props.state = GunState.READY_TO_SHOOT;
            }

            NBTUtils.saveGunProps(stack, props.toNBT());

            syncToSelfAndTracked(player, props);
        }
    }

    public static void checkGunState(ItemStack stack, Player player)
    {
        GunProps props = NBTUtils.getGunProps(stack);

        if (props == null)
        {
            return;
        }

        if (props.storedAmmo <= 0 && props.useReloading && props.state == GunState.READY_TO_SHOOT)
        {
            props.state = GunState.NEED_TO_BE_RELOAD;
        }

        if (props.ammoStack.isEmpty())
        {
            return;
        }

        NBTUtils.saveGunProps(player == null ? stack : player.getMainHandItem(), props.toNBT());

        syncToSelfAndTracked(player, props);
    }

    public static void checkGunReload(ItemStack stack, Player player)
    {
        if (player != null && !player.level().isClientSide)
        {
            GunProps props = NBTUtils.getGunProps(stack);

            if (props != null && props.state == GunState.NEED_TO_BE_RELOAD && props.storedShotDelay == 0)
            {
                ItemGun gun = (ItemGun) stack.getItem();

                gun.reload(player, stack);
            }
        }
    }

    private static void syncToSelfAndTracked(Player player, GunProps props)
    {
        if (player instanceof ServerPlayer && !player.level().isClientSide)
        {
            Dispatcher.sendTo(new PacketGunInfo(props.toNBT(), player.getId()), (ServerPlayer) player);
            Dispatcher.sendToTracked(player, new PacketGunInfo(props.toNBT(), player.getId()));
        }
    }

    /* ---------------------------------------------------------------------
     * Durability / ammo
     * --------------------------------------------------------------------- */

    public void decreaseDurability(GunProps props, ItemStack stack, Player player)
    {
        if (props == null)
        {
            return;
        }

        if (props.durability != 0)
        {
            int val = props.storedDurability - 1;

            if (val <= 0)
            {
                commandSink.execute(player, props.destroyCommand);

                player.getMainHandItem().setCount(0);
            }

            props.storedDurability = val;

            if (NBTUtils.saveGunProps(stack, props.toNBT()))
            {
                synchronize(player, props.toNBT());
                syncToSelfAndTracked(player, props);
            }
        }
    }

    private void synchronize(Player player, CompoundTag tag)
    {
        if (!(player instanceof ServerPlayer) || !OpHelper.isPlayerOp((ServerPlayer) player))
        {
            return;
        }

        ItemStack stack = player.getMainHandItem();

        if (NBTUtils.saveGunProps(stack, tag))
        {
            PacketGunInfo packet = new PacketGunInfo(tag, player.getId());

            Dispatcher.sendTo(packet, (ServerPlayer) player);
            Dispatcher.sendToTracked(player, packet);
        }
    }

    private boolean consumeInnerAmmo(ItemStack stack, Player player)
    {
        GunProps props = NBTUtils.getGunProps(stack);

        if (props == null)
        {
            return false;
        }

        int ammo = props.storedAmmo;

        if (ammo <= 0)
        {
            if (props.useReloading)
            {
                return false;
            }
            else
            {
                props.storedAmmo = props.ammo;

                NBTUtils.saveGunProps(player.getMainHandItem(), props.toNBT());

                if (!player.getAbilities().instabuild && !props.ammoStack.isEmpty())
                {
                    return this.consumeAmmoStack(player, props.ammoStack, props.ammoStack.getCount()) >= 0;
                }
                else
                {
                    return true;
                }
            }
        }

        this.consumeAmmo(stack, player);

        return true;
    }

    private void consumeAmmo(ItemStack stack, Player player)
    {
        GunProps props = NBTUtils.getGunProps(stack);

        if (props == null)
        {
            return;
        }

        props.storedAmmo -= 1;

        NBTUtils.saveGunProps(player.getMainHandItem(), props.toNBT());
    }

    public int consumeAmmoStack(Player player, ItemStack ammo, int count)
    {
        return clearMatchingItems(player, ammo, count);
    }

    /** NBT-exact inventory removal (see {@link #consumeAmmoStack}). */
    public static int clearMatchingItems(Player player, ItemStack ammo, int count)
    {
        int removed = 0;
        List<ItemStack> main = player.getInventory().items;

        for (int i = 0; i < main.size() && removed < count; i++)
        {
            ItemStack stack = main.get(i);

            if (stack.isEmpty() || stack.getItem() != ammo.getItem())
            {
                continue;
            }

            if (!Objects.equals(mchorse.blockbuster.utils.StackNBT.get(stack), mchorse.blockbuster.utils.StackNBT.get(ammo)))
            {
                continue;
            }

            int take = Math.min(stack.getCount(), count - removed);

            stack.shrink(take);
            removed += take;
        }

        return removed;
    }

    public void reload(Player player, ItemStack stack)
    {
        GunProps props = NBTUtils.getGunProps(stack);

        if (props == null)
        {
            return;
        }

        int count;

        if (!player.getAbilities().instabuild && !props.ammoStack.isEmpty())
        {
            count = this.consumeAmmoStack(player, props.ammoStack, props.ammo - props.storedAmmo);
        }
        else
        {
            count = props.ammo - props.storedAmmo;
        }

        if (count > 0)
        {
            props.state = GunState.RELOADING;
            props.storedAmmo += count;
            props.storedReloadingTime = props.reloadingTime;

            commandSink.execute(player, props.reloadCommand);

            NBTUtils.saveGunProps(stack, props.toNBT());
            syncToSelfAndTracked(player, props);
        }
    }

    /* ---------------------------------------------------------------------
     * Shooting
     * --------------------------------------------------------------------- */

    public void shootIt(ItemStack stack, Player player, Level world)
    {
        this.resetTime(stack, player);

        GunProps props = NBTUtils.getGunProps(stack);

        if (world.isClientSide && props != null)
        {
            if (props.staticRecoil)
            {
                player.setXRot(player.getXRot() + Interpolation.QUINT_IN.interpolate(player.xRotO, player.xRotO + props.recoilXMin, 1F) - player.xRotO);
                player.setYRot(player.getYRot() + Interpolation.QUINT_IN.interpolate(player.yRotO, player.yRotO + props.recoilYMin, 1F) - player.yRotO);
            }
            else
            {
                player.setXRot(player.getXRot() + Interpolation.SINE_IN.interpolate(player.xRotO, player.xRotO + getRandom(props.recoilXMin, props.recoilXMax), 1F) - player.xRotO);
                player.setYRot(player.getYRot() + Interpolation.SINE_IN.interpolate(player.yRotO, player.yRotO + getRandom(props.recoilYMin, props.recoilYMax), 1F) - player.yRotO);
            }

            if (props.launch)
            {
                float pitch = player.getXRot() + (float) ((Math.random() - 0.5) * props.scatterY);
                float yaw = player.getYRot() + (float) ((Math.random() - 0.5) * props.scatterX);

                player.setDeltaMovement(setThrowableHeading(pitch, yaw, 0, props.speed));
            }
        }

        this.shoot(stack, props, player, world);
    }

    public boolean shoot(ItemStack stack, GunProps props, Player player, Level world)
    {
        if (props == null)
        {
            return false;
        }

        if (props.launch)
        {
            float pitch = player.getXRot() + (float) ((Math.random() - 0.5) * props.scatterY);
            float yaw = player.getYRot() + (float) ((Math.random() - 0.5) * props.scatterX);

            player.setDeltaMovement(setThrowableHeading(pitch, yaw, 0, props.speed));

            commandSink.execute(player, props.fireCommand);
        }
        else
        {
            if (!this.consumeInnerAmmo(stack, player))
            {
                return false;
            }

            EntityGunProjectile last = null;
            AbstractMorph base = MorphManager.INSTANCE.morphFromNBT(props.projectileMorph);

            for (int i = 0; i < Math.max(props.projectiles, 1); i++)
            {
                AbstractMorph morph = MorphUtils.copy(pickProjectileMorph(props, base, i));

                EntityGunProjectile projectile = new EntityGunProjectile(world, props, morph);

                float pitch = player.getXRot() + (float) ((Math.random() - 0.5) * props.scatterY);
                float yaw = player.getYRot() + (float) ((Math.random() - 0.5) * props.scatterX);
                double x = player.getX();
                double y = player.getEyeY();
                double z = player.getZ();
                float[] vector = rotate(props.shootingOffsetX, props.shootingOffsetY, props.shootingOffsetZ, player.getYRot(), player.getXRot());

                x += vector[0];
                y += vector[1];
                z += vector[2];

                projectile.setPos(x, y, z);
                projectile.shootFrom(player);
                projectile.shootFromRotation(player, pitch, yaw, 0, props.speed, 0);
                projectile.setInitialMotion();

                if (props.projectiles > 0 && !world.isClientSide)
                {
                    world.addFreshEntity(projectile);
                }

                last = projectile;
            }

            if (last != null)
            {
                commandSink.execute(last, props.fireCommand);
            }
        }

        if (!world.isClientSide)
        {
            Entity entity = player instanceof EntityActor.EntityFakePlayer fake && fake.actor != null ? fake.actor : player;
            int id = entity.getId();

            if (player instanceof ServerPlayer)
            {
                Dispatcher.sendTo(new PacketGunShot(id), (ServerPlayer) player);
            }

            Dispatcher.sendToTracked(entity, new PacketGunShot(id));

            List<Action> events = CommonProxy.manager.getActions(player);

            if (events != null)
            {
                events.add(new ShootGunAction(mchorse.blockbuster.utils.StackNBT.saveStack(stack, mchorse.blockbuster.utils.RegistryHelper.provider())));
            }

            this.decreaseDurability(NBTUtils.getGunProps(stack), stack, player);

            if (player instanceof ServerPlayer)
            {
                GunProps p = NBTUtils.getGunProps(stack);

                NBTUtils.saveGunProps(stack, p.toNBT());
                Dispatcher.sendTo(new PacketGunInfo(p.toNBT(), entity.getId()), (ServerPlayer) player);
                Dispatcher.sendToTracked(player, new PacketGunInfo(p.toNBT(), entity.getId()));
            }
        }

        return true;
    }

    public static Vec3 setThrowableHeading(float rotationPitch, float rotationYaw, float pitchOffset, float velocity)
    {
        float f = -Mth.sin(rotationYaw * 0.017453292F) * Mth.cos(rotationPitch * 0.017453292F);
        float f1 = -Mth.sin((rotationPitch + pitchOffset) * 0.017453292F);
        float f2 = Mth.cos(rotationYaw * 0.017453292F) * Mth.cos(rotationPitch * 0.017453292F);

        double x = f;
        double y = f1;
        double z = f2;
        double distance = Math.sqrt(x * x + y * y + z * z);

        return new Vec3(x / distance * velocity, y / distance * velocity, z / distance * velocity);
    }

    public static float[] rotate(float vx, float vy, float vz, float yaw, float pitch)
    {
        float ay = (180F - yaw) / 180F * (float) Math.PI;
        float ax = -pitch / 180F * (float) Math.PI;

        float cy = (float) Math.cos(ay);
        float sy = (float) Math.sin(ay);
        float cx = (float) Math.cos(ax);
        float sx = (float) Math.sin(ax);

        /* rotY(ay) = [[cy,0,sy],[0,1,0],[-sy,0,cy]] */
        float[][] a = {
            {cy, 0F, sy},
            {0F, 1F, 0F},
            {-sy, 0F, cy}
        };
        /* rotX(ax) = [[1,0,0],[0,cx,-sx],[0,sx,cx]] */
        float[][] b = {
            {1F, 0F, 0F},
            {0F, cx, -sx},
            {0F, sx, cx}
        };

        /* a = a * b */
        float[][] m = new float[3][3];

        for (int r = 0; r < 3; r++)
        {
            for (int c = 0; c < 3; c++)
            {
                m[r][c] = a[r][0] * b[0][c] + a[r][1] * b[1][c] + a[r][2] * b[2][c];
            }
        }

        /* transform(vector) = m * vector */
        float rx = m[0][0] * vx + m[0][1] * vy + m[0][2] * vz;
        float ry = m[1][0] * vx + m[1][1] * vy + m[1][2] * vz;
        float rz = m[2][0] * vx + m[2][1] * vy + m[2][2] * vz;

        return new float[] {rx, ry, rz};
    }

    /* ---------------------------------------------------------------------
     * Melee
     * --------------------------------------------------------------------- */

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker)
    {
        GunProps props = NBTUtils.getGunProps(stack);

        if (props == null)
        {
            return super.hurtEnemy(stack, target, attacker);
        }

        if (!props.meleeCommand.isEmpty() && attacker instanceof ServerPlayer)
        {
            commandSink.execute(attacker, props.meleeCommand);
        }

        /* Armor/invulnerability-bypassing melee (that is the feature). */
        target.setHealth(target.getHealth() - props.meleeDamage);

        return false;
    }

    @Override
    public boolean isBarVisible(ItemStack stack)
    {
        GunProps props = NBTUtils.getGunProps(stack);

        if (props != null)
        {
            return props.state == GunState.RELOADING || props.ammo > 1 || props.durability > 0;
        }

        return super.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack)
    {
        return Math.round(13F * (1F - (float) getDurabilityRatio(stack)));
    }

    public static double getDurabilityRatio(ItemStack stack)
    {
        GunProps props = NBTUtils.getGunProps(stack);

        if (props != null)
        {
            if (props.state != GunState.READY_TO_SHOOT)
            {
                if (props.state == GunState.RELOADING && props.reloadingTime > 0)
                {
                    return (double) props.storedReloadingTime / props.reloadingTime;
                }
                else
                {
                    return 1.0;
                }
            }
            else if (props.ammo > 1)
            {
                return 1.0 - ((double) props.storedAmmo / props.ammo);
            }
            else if (props.durability > 0)
            {
                return 1.0 - ((double) props.storedDurability / props.durability);
            }
        }

        return 0.0;
    }

    @Override
    public int getBarColor(ItemStack stack)
    {
        GunProps props = NBTUtils.getGunProps(stack);

        if (props != null)
        {
            if (props.state != GunState.READY_TO_SHOOT)
            {
                return 0xFF0000;
            }
            else if (props.ammo > 1)
            {
                return 0x2FC0FF;
            }
        }

        return super.getBarColor(stack);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged)
    {
        if (!slotChanged && newStack.getItem() instanceof ItemGun && oldStack.getItem() instanceof ItemGun)
        {
            GunProps oldProps = NBTUtils.getGunProps(oldStack);
            GunProps newProps = NBTUtils.getGunProps(newStack);

            boolean isSameModel = Objects.equals(oldProps.defaultMorph, newProps.defaultMorph)
                && Objects.equals(oldProps.firingMorph, newProps.firingMorph)
                && Objects.equals(oldProps.crosshairMorph, newProps.crosshairMorph)
                && Objects.equals(oldProps.handsMorph, newProps.handsMorph)
                && Objects.equals(oldProps.reloadMorph, newProps.reloadMorph)
                && Objects.equals(oldProps.zoomOverlayMorph, newProps.zoomOverlayMorph);

            if (isSameModel && cacheMigrator != null)
            {
                cacheMigrator.accept(oldStack, newStack);
            }

            return !isSameModel;
        }

        return true;
    }
}
