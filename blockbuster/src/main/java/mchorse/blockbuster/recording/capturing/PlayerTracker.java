package mchorse.blockbuster.recording.capturing;

import java.util.Arrays;
import java.util.List;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.recording.RecordRecorder;
import mchorse.blockbuster.recording.actions.AttackAction;
import mchorse.blockbuster.recording.actions.CloseContainerAction;
import mchorse.blockbuster.recording.actions.EquipAction;
import mchorse.blockbuster.recording.actions.HotbarChangeAction;
import mchorse.blockbuster.recording.actions.SwipeAction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class PlayerTracker
{
    /**
     * Record recorder to which tracked stuff are going to be added
     */
    public RecordRecorder recorder;

    /* Items to track (null-initialised: reference-compare + null semantics) */
    private ItemStack[] items = new ItemStack[6];
    private ItemStack[] hotbar = new ItemStack[9];

    /**
     * Runtime variable to track the complete hotbar for the fist frame
     */
    private boolean trackedHotbar = false;

    private AbstractContainerMenu container;

    public PlayerTracker(RecordRecorder recorder)
    {
        this.recorder = recorder;

        Arrays.fill(this.hotbar, ItemStack.EMPTY);
    }

    public void track(Player player)
    {
        this.trackSwing(player.swinging, player.attackAnim, player.isSleeping());
        this.trackHeldItem(player.getMainHandItem(), player.getOffhandItem(), player.getInventory().selected);
        this.trackHotBar(player.getInventory().items);
        this.trackArmor(player.getInventory().armor);
        this.trackContainerClose(player.containerMenu, player.inventoryMenu);
    }

    /**
     * Track armor inventory (feet..head map to slots 1..4).
     */
    void trackArmor(List<ItemStack> armor)
    {
        for (int i = 1; i < 5; i++)
        {
            this.trackItemToSlot(armor.get(i - 1), i);
        }
    }

    void trackHeldItem(ItemStack mainhand, ItemStack offhand, int currentItem)
    {
        this.trackItemToSlot(mainhand, 0, currentItem);
        this.trackItemToSlot(offhand, 5);
    }

    void trackHotBar(List<ItemStack> playerHotbar)
    {
        for (int i = 0; i < playerHotbar.size() && i < this.hotbar.length; i++)
        {
            if (!ItemStack.matches(this.hotbar[i], playerHotbar.get(i)) || !this.trackedHotbar)
            {
                this.recorder.actions.add(new HotbarChangeAction(i, playerHotbar.get(i).copy()));

                this.hotbar[i] = playerHotbar.get(i).copy();
            }
        }

        this.trackedHotbar = true;
    }

    boolean trackItemToSlot(ItemStack item, int slot)
    {
        return this.trackItemToSlot(item, slot, -1);
    }

    boolean trackItemToSlot(ItemStack item, int slot, int hotbarslot)
    {
        if (!item.isEmpty())
        {
            if (item != this.items[slot])
            {
                this.items[slot] = item;
                this.recorder.actions.add((hotbarslot != -1) ? new EquipAction((byte) slot, (byte) hotbarslot, item) : new EquipAction((byte) slot, item));

                return true;
            }
        }
        else if (this.items[slot] != null)
        {
            this.items[slot] = null;
            this.recorder.actions.add((hotbarslot != -1) ? new EquipAction((byte) slot, (byte) hotbarslot, null) : new EquipAction((byte) slot, null));

            return true;
        }

        return false;
    }

    void trackSwing(boolean handSwinging, float swingProgress, boolean sleeping)
    {
        if (handSwinging && swingProgress == 0 && !sleeping)
        {
            this.recorder.actions.add(new SwipeAction());

            if (Blockbuster.recordAttackOnSwipe.get())
            {
                this.recorder.actions.add(new AttackAction());
            }
        }
    }

    /**
     * Track whether player has closed a container.
     */
    void trackContainerClose(AbstractContainerMenu current, AbstractContainerMenu playerScreen)
    {
        if (this.container != null && current == playerScreen && this.container != current)
        {
            this.recorder.actions.add(new CloseContainerAction());
        }

        this.container = current;
    }
}
