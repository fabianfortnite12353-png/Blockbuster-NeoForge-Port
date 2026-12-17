package mchorse.blockbuster.events;

import java.util.function.Consumer;
import java.util.function.Predicate;

import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.item.ItemGun;
import mchorse.blockbuster.recording.scene.Scene;
import mchorse.blockbuster.utils.NBTUtils;
import mchorse.metamorph.api.MorphHandler;
import mchorse.blockbuster.fabric.ServerTickEvents;
import mchorse.blockbuster.fabric.AttackBlockCallback;
import mchorse.blockbuster.fabric.AttackEntityCallback;
import mchorse.blockbuster.fabric.UseBlockCallback;
import mchorse.blockbuster.fabric.UseEntityCallback;
import mchorse.blockbuster.fabric.UseItemCallback;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class PlayerHandler
{
    private static final Runnable NOOP = () -> {};

    public static final PlayerHandler INSTANCE = new PlayerHandler();

    public static final Predicate<GunProps> leftHandler = (props) -> props.preventLeftClick;

    public static final Predicate<GunProps> rightHandler = (props) -> props.preventRightClick;

    public static final Predicate<GunProps> attackHandler = (props) -> props.preventEntityAttack;

    /** 1. Model-block TEISR cache aging ({@code TileEntityModelItemStackRenderer.models}). */
    public static Runnable modelCachePump = NOOP;

    /** 2. Gun TEISR cache aging + {@code props.update()} ({@code TileEntityGunItemStackRenderer.models}). */
    public static Runnable gunCachePump = NOOP;

    /** 3. The 30-tick skins-folder rescan body ({@code SkinHandler.checkSkinsFolder()}). */
    public static Runnable skinsRescan = NOOP;

    /** 4. Snowstorm emitter simulation ({@code RenderingHandler.updateEmitters()}). */
    public static Runnable emitterPump = NOOP;

    /** 5. The GIF animation clock ({@code GifTexture.updateTick()}). */
    public static Runnable gifPump = NOOP;

    public static Consumer<Player> morphTick = MorphHandler::onPlayerTick;

    public static GunPump gunPump = ItemGun::tickHeldGun;

    /** The gun state pump signature (a {@code BiConsumer} with a name). */
    public interface GunPump
    {
        void pump(ItemStack stack, Player player);
    }

    private int timer;

    private int skinsTimer;

    public static void register()
    {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) ->
            prevented(player, attackHandler) ? InteractionResult.FAIL : InteractionResult.PASS);

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) ->
            prevented(player, leftHandler) ? InteractionResult.FAIL : InteractionResult.PASS);

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) ->
            prevented(player, rightHandler) ? InteractionResult.FAIL : InteractionResult.PASS);

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) ->
            prevented(player, rightHandler) ? InteractionResult.FAIL : InteractionResult.PASS);

        UseItemCallback.EVENT.register((player, world, hand) ->
            prevented(player, rightHandler)
                ? InteractionResultHolder.fail(player.getItemInHand(hand))
                : InteractionResultHolder.pass(player.getItemInHand(hand)));

        ServerTickEvents.START_SERVER_TICK.register(server ->
        {
            for (ServerPlayer player : server.getPlayerList().getPlayers())
            {
                INSTANCE.startTick(player);
            }
        });
    }

    public static boolean prevented(Player player, Predicate<GunProps> handler)
    {
        return player != null && prevented(player.getMainHandItem(), handler);
    }

    /** The stack-taking half of {@link #prevented(Player, Predicate)}. */
    public static boolean prevented(ItemStack stack, Predicate<GunProps> handler)
    {
        if (stack == null || !(stack.getItem() instanceof ItemGun))
        {
            return false;
        }

        GunProps props = NBTUtils.getGunProps(stack);

        return props != null && handler.test(props);
    }

    /* ------------------------------------------------------------------ *
     * PlayerTickEvent Phase.START                                          *
     * ------------------------------------------------------------------ */

    public void startTick(Player player)
    {
        if (player == null)
        {
            return;
        }

        this.startTick(player.getMainHandItem(), player);
    }

    public void startTick(Player player, boolean paused)
    {
        if (paused)
        {
            return;
        }

        this.startTick(player);
    }

    public void startTick(ItemStack stack, Player player)
    {
        if (stack != null && stack.getItem() instanceof ItemGun)
        {
            gunPump.pump(stack, player);
        }
    }

    /* ------------------------------------------------------------------ *
     * PlayerTickEvent Phase.END, client side                               *
     * ------------------------------------------------------------------ */

    public void endTickClient(Player player)
    {
        if (player == null)
        {
            return;
        }

        this.updateClient();

        morphTick.accept(player);
    }

    public void endTickClient(Player player, boolean paused)
    {
        if (paused)
        {
            return;
        }

        this.endTickClient(player);
    }

    public void endTickClientOtherPlayers(Player local, Iterable<? extends Player> players)
    {
        if (players == null)
        {
            return;
        }

        for (Player player : players)
        {
            if (player != null && player != local)
            {
                morphTick.accept(player);
            }
        }
    }

    public void endTickClientOtherPlayers(Player local, Iterable<? extends Player> players, boolean paused)
    {
        if (paused)
        {
            return;
        }

        this.endTickClientOtherPlayers(local, players);
    }

    public void updateClient()
    {
        /* 1. model blocks item update */
        modelCachePump.run();

        /* 2. gun itemstack update */
        gunCachePump.run();

        /* 3. skins folder rescan, every 30 ticks */
        if (this.skinsTimer++ >= 30)
        {
            skinsRescan.run();
            this.skinsTimer = 0;
        }

        /* 4. Snowstorm emitters */
        emitterPump.run();

        /* 5. GIF animation clock */
        gifPump.run();
    }

    public int getSkinsTimer()
    {
        return this.skinsTimer;
    }

    public void resetTimers()
    {
        this.skinsTimer = 0;
        this.timer = 0;
    }

    public static final int MAIN_INVENTORY_SIZE = 36;

    private static final NonNullList<ItemStack> mainInventoryBefore =
        NonNullList.withSize(MAIN_INVENTORY_SIZE, ItemStack.EMPTY);

    public static void beforeItemStackAdd(Inventory inventory)
    {
        if (inventory == null)
        {
            return;
        }

        snapshot(inventory.items, mainInventoryBefore);
    }

    public static void afterItemStackAdd(Inventory inventory)
    {
        preventItemPickUpScenePlayback(inventory);
    }

    public static void snapshot(NonNullList<ItemStack> main, NonNullList<ItemStack> before)
    {
        int size = Math.min(main.size(), before.size());

        for (int i = 0; i < size; i++)
        {
            before.set(i, main.get(i).copy());
        }
    }

    private static void preventItemPickUpScenePlayback(Inventory inventory)
    {
        if (inventory == null)
        {
            return;
        }

        Player player = inventory.player;

        if (player != null && player.getInventory() == inventory && isSuppressed(player))
        {
            preventItemPickUp(player);
        }
    }

    public static boolean isSuppressed(Player player)
    {
        if (player == null)
        {
            return false;
        }

        for (Scene scene : CommonProxy.scenes.getScenes().values())
        {
            if (scene.isPlayerTargetPlayback(player))
            {
                return true;
            }
        }

        return false;
    }

    public static void preventItemPickUp(Player player)
    {
        if (player == null)
        {
            return;
        }

        preventItemPickUp(player.getInventory().items, mainInventoryBefore);
    }

    public static void preventItemPickUp(NonNullList<ItemStack> main, NonNullList<ItemStack> before)
    {
        int size = Math.min(main.size(), before.size());

        for (int i = 0; i < size; i++)
        {
            ItemStack itemStackNow = main.get(i);
            ItemStack itemStackBefore = before.get(i);

            if (!ItemStack.matches(itemStackNow, itemStackBefore))
            {
                main.set(i, itemStackBefore);
            }
        }
    }

    public static NonNullList<ItemStack> getMainInventoryBefore()
    {
        return mainInventoryBefore;
    }
}
