package mchorse.mclib.client.gui.framework.elements.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiSlotElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.utils.Area;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.ScrollArea;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.lwjgl.opengl.GL11;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

public class GuiInventoryElement extends GuiElement
{
    private static final Logger LOGGER = LoggerFactory.getLogger("mclib");

    public static NonNullList<ItemStack> container;

    public static Function<String, List<ItemStack>> searchProvider;

    public GuiTrackpadElement count;
    public GuiIconElement toggle;
    public GuiTextElement search;

    public GuiSlotElement slot;
    protected ScrollArea inventory = new ScrollArea(20);
    protected Area hotbar = new Area();

    private ItemStack active = ItemStack.EMPTY;
    private boolean searching;

    public static void drawItemStack(ItemStack stack, int x, int y, String altText)
    {
        drawItemStack(stack, x, y, 200, altText);
    }

    public static void drawItemStack(ItemStack stack, int x, int y, int z, String altText)
    {
        GuiGraphics context = GuiDraw.getDrawContext();
        Minecraft mc = Minecraft.getInstance();

        if (context == null || mc == null || stack == null || stack.isEmpty())
        {
            return;
        }

        boolean offset = z != 200;

        if (offset)
        {
            context.pose().pushPose();
            context.pose().translate(0, 0, z - 200);
        }

        context.renderItem(stack, x, y);
        context.renderItemDecorations(mc.font, stack, x, y, altText);

        if (offset)
        {
            context.pose().popPose();
        }
    }

    public static void drawItemTooltip(ItemStack stack, Player player, Font font, int x, int y)
    {
        GuiGraphics context = GuiDraw.getDrawContext();
        Minecraft mc = Minecraft.getInstance();

        if (context == null || mc == null || font == null || stack == null || stack.isEmpty())
        {
            return;
        }

        TooltipFlag flag = mc.options.advancedItemTooltips ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL;

        context.renderTooltip(font, stack.getTooltipLines(mc.level == null ? Item.TooltipContext.EMPTY : Item.TooltipContext.of(mc.level), player, flag), Optional.empty(), x, y);
    }

    public GuiInventoryElement(Minecraft mc, GuiSlotElement slot)
    {
        super(mc);

        this.count = new GuiTrackpadElement(mc, (v) -> this.setCount(v.intValue()));
        this.count.limit(1).integer();
        this.toggle = new GuiIconElement(mc, Icons.SEARCH, this::toggleList);
        this.search = new GuiTextElement(mc, (t) -> this.updateList());
        this.search.setVisible(false);

        this.slot = slot;
        this.flex().wh(10 * 20, 7 * 20);

        this.count.flex().relative(this).x(10).y(10).w(1F, -40);
        this.search.flex().relative(this).x(10).y(10).w(1F, -40);
        this.toggle.flex().relative(this).x(1F, -30).y(10);

        this.add(this.count, this.toggle, this.search);

        this.inventory.scrollSpeed = 20;
    }

    private void setCount(int count)
    {
        ItemStack stack = this.slot.getStack().copy();

        stack.setCount(count);
        this.slot.acceptStack(stack, this.slot.lastSlot);
    }

    private void toggleList(GuiIconElement element)
    {
        this.searching = !this.searching;

        this.updateElements();
        this.updateList();
    }

    private void updateElements()
    {
        this.count.setVisible(!this.searching && !this.slot.getStack().isEmpty());
        this.search.setVisible(this.searching);
        this.inventory.h = this.searching ? 100 : 60;
    }

    private void updateList()
    {
        if (container == null)
        {
            container = NonNullList.create();
        }

        container.clear();
        container.addAll(this.searchItems(this.search.field.getText().toLowerCase(Locale.ROOT)));

        this.inventory.scroll = 0;
        this.inventory.scrollSize = (int) (Math.ceil(container.size() / 9D) * this.inventory.scrollItemSize);
    }

    protected List<ItemStack> searchItems(String query)
    {
        if (searchProvider != null)
        {
            return searchProvider.apply(query);
        }

        try
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc != null)
            {
                primeItemSearch(mc);

                ClientPacketListener connection = mc.getConnection();

                if (connection != null)
                {
                    return connection.searchTrees().creativeNameSearch().search(query);
                }
            }
        }
        catch (Exception e)
        {
            LOGGER.warn("Item search for '{}' failed; the picker will show no results", query, e);
        }

        return Collections.emptyList();
    }

    private static void primeItemSearch(Minecraft mc)
    {
        Player player = mc.player;

        if (player == null || mc.options == null)
        {
            return;
        }

        boolean rebuilt = CreativeModeTabs.tryRebuildTabContents(
            player.level().enabledFeatures(),
            player.canUseGameMasterBlocks() && mc.options.operatorItemsTab().get(),
            player.level().registryAccess());
        ClientPacketListener connection = mc.getConnection();

        if (connection == null)
        {
            return;
        }

        SessionSearchTrees trees = connection.searchTrees();

        if (rebuilt || primedTrees != trees)
        {
            primedTrees = trees;

            trees.updateCreativeTooltips(player.level().registryAccess(), List.copyOf(CreativeModeTabs.searchTab().getDisplayItems()));
        }
    }

    private static SessionSearchTrees primedTrees;

    private void setStack(ItemStack stack, int slot)
    {
        this.slot.acceptStack(stack, slot);

        this.updateElements();
        this.fillStack(this.slot.getStack());
    }

    public void updateInventory()
    {
        this.inventory.scroll = 0;

        this.searching = false;
        this.fillStack(this.slot.getStack());
        this.updateElements();
    }

    private void fillStack(ItemStack stack)
    {
        this.count.setVisible(!stack.isEmpty());
        this.count.limit(1, stack.getMaxStackSize());
        this.count.setValue(stack.getCount());
    }

    protected static int searchScrollOffset(int scroll, int scrollSize, int containerSize)
    {
        if (containerSize <= 45)
        {
            return 0;
        }

        int rows = (int) Math.ceil(containerSize / 9F);
        float factor = scroll / (float) scrollSize;
        int result = (int) (factor * rows);

        return result * 9;
    }

    protected static int gridIndex(Area area, int mouseX, int mouseY, boolean inventoryArea, boolean searching, int inventoryH)
    {
        int x = (mouseX - area.x - 2) / 20;
        int y = (mouseY - area.y - 2) / 20;

        if (inventoryArea && !searching)
        {
            y += 1;
        }

        if (x >= 9 || y >= (inventoryH / 20) + 1 || x < 0 || y < 0)
        {
            return -1;
        }

        return x + y * 9;
    }

    @Override
    public void resize()
    {
        super.resize();

        int tile = 20;
        int row = 9 * tile;
        int fourth = this.area.h / 4;

        this.inventory.set(this.area.mx(row), this.area.ey() - (fourth + tile) / 2 - tile * 4, row, (this.searching ? 5 : 3) * tile);
        this.hotbar.set(this.area.mx(row), this.area.ey() - (fourth + tile) / 2, row, tile);
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (super.mouseClicked(context))
        {
            return true;
        }

        if (!this.area.isInside(context))
        {
            this.removeFromParent();

            return false;
        }

        if (this.searching && this.inventory.mouseClicked(context))
        {
            return true;
        }

        boolean inventory = this.inventory.isInside(context);
        boolean hotbar = this.hotbar.isInside(context);

        if ((inventory || hotbar) && context.mouseButton == 0)
        {
            Area area = inventory ? this.inventory : this.hotbar;
            int index = gridIndex(area, context.mouseX, context.mouseY, inventory, this.searching, this.inventory.h);

            if (index == -1 || !this.isVisible())
            {
                return true;
            }

            if (this.slot != null)
            {
                List<ItemStack> items = this.searching ? container : this.playerInventory();

                if (this.searching)
                {
                    index += this.inventory.scroll / 20 * 9;
                }

                if (items != null && index < items.size())
                {
                    this.setStack(items.get(index), this.searching ? -1 : index);
                    this.removeFromParent();
                }

                return true;
            }
        }

        return false;
    }

    private NonNullList<ItemStack> playerInventory()
    {
        return this.mc != null && this.mc.player != null ? this.mc.player.getInventory().items : null;
    }

    @Override
    public boolean mouseScrolled(GuiContext context)
    {
        return super.mouseScrolled(context) || (this.searching && this.inventory.mouseScroll(context));
    }

    @Override
    public void mouseReleased(GuiContext context)
    {
        super.mouseReleased(context);

        this.inventory.mouseReleased(context);
    }

    @Override
    public void draw(GuiContext context)
    {
        this.active = null;

        /* Background rendering */
        if (GuiDraw.getDrawContext() != null)
        {
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        }

        int border = 0xffffffff;
        int fourth = this.area.y(0.75F);

        if (McLib.enableBorders.get())
        {
            GuiDraw.drawRect(this.area.x + 1, this.area.y, this.area.ex() - 1, this.area.ey(), 0xff000000);
            GuiDraw.drawRect(this.area.x, this.area.y + 1, this.area.ex(), this.area.ey() - 1, 0xff000000);
            GuiDraw.drawRect(this.area.x + 1, this.area.y + 1, this.area.ex() - 1, this.area.ey() - 1, border);
            GuiDraw.drawRect(this.area.x + 2, this.area.y + 2, this.area.ex() - 2, this.area.ey() - 2, 0xffc6c6c6);

            if (!this.searching)
            {
                GuiDraw.drawRect(this.area.x + 1, fourth, this.area.ex() - 1, this.area.ey() - 1, 0xff222222);
            }
        }
        else
        {
            GuiDraw.drawRect(this.area.x, this.area.y, this.area.ex(), this.area.ey(), border);
            GuiDraw.drawRect(this.area.x + 1, this.area.y + 1, this.area.ex() - 1, this.area.ey() - 1, 0xffc6c6c6);

            if (!this.searching)
            {
                GuiDraw.drawRect(this.area.x, fourth, this.area.ex(), this.area.ey(), 0xff222222);
            }
        }

        GuiDraw.drawDropCircleShadow(this.toggle.area.mx(), this.toggle.area.my(), 10, 4, 8, 0x18000000, 0);

        if (this.searching)
        {
            if (container != null)
            {
                int scroll = searchScrollOffset(this.inventory.scroll, this.inventory.scrollSize, container.size());
                int index = this.drawGrid(context, this.inventory, container, -1, scroll, scroll + this.inventory.h / 20 * 9);

                if (index != -1)
                {
                    this.active = container.get(index);
                }
            }
        }
        else
        {
            NonNullList<ItemStack> inventory = this.playerInventory();

            if (inventory != null)
            {
                int index = this.drawGrid(context, this.inventory, inventory, -1, 9, inventory.size());
                index = this.drawGrid(context, this.hotbar, inventory, index, 0, 9);

                if (index != -1)
                {
                    this.active = inventory.get(index);
                }
            }
        }

        if (this.active != null)
        {
            context.tooltip.set(context, this);
        }

        GuiDraw.drawLockedArea(this, McLib.enableBorders.get() ? 1 : 0);

        if (this.searching)
        {
            this.inventory.drag(context);

            GuiDraw.scissor(this.inventory.x, this.inventory.y, this.inventory.w, this.inventory.h, context);
            this.inventory.drawScrollbar();
            GuiDraw.unscissor(context);
        }

        super.draw(context);
    }

    private int drawGrid(GuiContext context, Area area, List<ItemStack> inventory, int index, int i, int c)
    {
        for (int j = 0; j < c - i; j++)
        {
            int k = i + j;

            if (k >= inventory.size())
            {
                return index;
            }

            ItemStack stack = inventory.get(k);

            int x = j % 9;
            int y = j / 9;

            x = area.x + 2 + 20 * x;
            y = area.y + 2 + 20 * y;

            int diffX = context.mouseX - x;
            int diffY = context.mouseY - y;

            boolean hover = diffX >= 0 && diffX < 18 && diffY >= 0 && diffY < 18;

            GuiDraw.drawRect(x - 1, y - 1, x + 17, y + 17, area == this.hotbar ? 0xaa000000 : 0x44000000);

            drawItemStack(stack, x, y, null);

            if (hover)
            {
                GuiDraw.drawRect(x - 2, y - 2, x + 18, y + 18, 0xcc000000 + McLib.primaryColor.get());
                index = k;
            }
        }

        return index;
    }

    @Override
    public void drawTooltip(GuiContext context, Area area)
    {
        super.drawTooltip(context, area);

        GuiInventoryElement.drawItemTooltip(this.active, this.mc != null ? this.mc.player : null, this.font, context.mouseX, context.mouseY);
    }
}
