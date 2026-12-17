package mchorse.metamorph.client.gui.creative;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiContextMenu;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.Area;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.ColorUtils;
import mchorse.mclib.utils.Keys;
import mchorse.metamorph.api.creative.MorphFilter;
import mchorse.metamorph.api.creative.categories.MorphCategory;
import mchorse.metamorph.api.creative.categories.UserCategory;
import mchorse.metamorph.api.creative.sections.MorphSection;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.MorphRenderUtils;
import net.minecraft.client.Minecraft;
import java.util.function.Consumer;

public class GuiMorphSection extends GuiElement
{
    public static final int HEADER_HEIGHT = MorphPickerLayout.HEADER_HEIGHT;
    public static final int CATEGORY_HEIGHT = MorphPickerLayout.CATEGORY_HEIGHT;

    public interface IMorphPickerParent
    {
        Runnable showGlobalMorphs(AbstractMorph morph);

        void enterEditMorph(AbstractMorph morph);
    }

    public GuiElement parent;
    public MorphSection section;
    public Consumer<GuiMorphSection> callback;

    public int cellWidth = MorphPickerLayout.CELL_WIDTH;
    public int cellHeight = MorphPickerLayout.CELL_HEIGHT;
    public boolean last;

    public AbstractMorph morph;
    public MorphCategory category;

    protected AbstractMorph hoverMorph;
    protected MorphCategory hoverCategory;

    public int height;

    public MorphFilter filter = new MorphFilter();

    protected MorphContextActions.Clipboard clipboard = GuiUtils::setClipboardString;

    private boolean consumedClick;

    public static String getMorphCommand(AbstractMorph morph)
    {
        return MorphFilter.getMorphCommand(morph);
    }

    public GuiMorphSection(Minecraft mc, GuiElement parent, MorphSection section, Consumer<GuiMorphSection> callback)
    {
        super(mc);

        this.parent = parent;
        this.section = section;
        this.callback = callback;
    }

    public GuiMorphSection size(int w, int h)
    {
        this.cellWidth = w;
        this.cellHeight = h;

        return this;
    }

    public void set(AbstractMorph morph, MorphCategory category)
    {
        this.morph = morph;
        this.category = category;
    }

    public void pick(AbstractMorph morph, MorphCategory category)
    {
        this.set(morph, category);

        if (this.callback != null)
        {
            this.callback.accept(this);
        }
    }

    public void reset()
    {
        this.set(null, null);
    }

    /* Searching methods */

    public void setFilter(String filter)
    {
        this.filter.setFilter(filter);
    }

    public void setFavorite(boolean favorite)
    {
        this.filter.favorite = favorite;
    }

    public boolean isFavorite()
    {
        return this.filter.favorite;
    }

    public boolean noFilter()
    {
        return this.filter.noFilter();
    }

    public boolean isMatching(AbstractMorph morph)
    {
        return this.filter.isMatching(morph);
    }

    public int getY(AbstractMorph selected)
    {
        if (this.section.categories.isEmpty())
        {
            return 0;
        }

        int y = HEADER_HEIGHT;
        int row = this.getPerRow();

        for (MorphCategory category : this.section.categories)
        {
            int count = this.getMorphsSize(category);

            if (category.isHidden() || (count == 0 && !this.noFilter()))
            {
                continue;
            }

            y += CATEGORY_HEIGHT + 5;

            for (int i = 0, j = 0; i < category.getMorphs().size(); i ++)
            {
                AbstractMorph morph = category.getMorphs().get(i);

                if (!this.isMatching(morph))
                {
                    continue;
                }

                if (j != 0 && j % row == 0)
                {
                    y += this.cellHeight;
                }

                if (morph == selected)
                {
                    return y;
                }

                j ++;
            }

            y += this.cellHeight + 5;
        }

        return -1;
    }

    /* Calculation methods */

    public int getMorphsSize(MorphCategory category)
    {
        if (this.noFilter())
        {
            return category.getMorphs().size();
        }

        int count = 0;

        for (AbstractMorph morph : category.getMorphs())
        {
            count += this.isMatching(morph) ? 1 : 0;
        }

        return count;
    }

    public int getPerRow()
    {
        return Math.max(this.area.w / this.cellWidth, 1);
    }

    public int getCategoryHeight(MorphCategory category)
    {
        return this.getCategoryHeight(this.getMorphsSize(category));
    }

    public int getCategoryHeight(int given)
    {
        int size = Math.max(given, 1);

        return (int) Math.ceil(size / (float) this.getPerRow()) * this.cellHeight;
    }

    public int getFullHeight()
    {
        int h = HEADER_HEIGHT + (this.last ? MorphPickerLayout.LAST_SECTION_TAIL : 0);

        if (!this.section.hidden)
        {
            int visibleCategories = 0;

            for (MorphCategory category : this.section.categories)
            {
                int count = this.getMorphsSize(category);

                h += CATEGORY_HEIGHT + 5;

                if (category.isHidden() || (count == 0 && !this.noFilter()))
                {
                    continue;
                }

                h += this.getCategoryHeight(category) + 5;
                visibleCategories += 1;
            }

            if (visibleCategories > 0)
            {
                h -= 5;
            }
        }

        return h;
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        boolean result = this.handleClick(context.mouseX, context.mouseY, context.mouseButton);

        if (this.consumedClick)
        {
            this.consumedClick = false;

            return true;
        }

        return super.mouseClicked(context) || result;
    }

    protected boolean handleClick(int mouseX, int mouseY, int mouseButton)
    {
        boolean result = false;

        this.consumedClick = false;

        if (this.area.isInside(mouseX, mouseY) && !this.section.categories.isEmpty())
        {
            if (mouseY - this.area.y < HEADER_HEIGHT && mouseButton == 0)
            {
                this.section.hidden = !this.section.hidden;
                this.consumedClick = true;

                return true;
            }

            int x = mouseX - this.area.x;
            int y = mouseY - this.area.y - HEADER_HEIGHT;
            int row = this.getPerRow();

            category:
            for (MorphCategory category : this.section.categories)
            {
                int count = this.getMorphsSize(category);

                if (y < CATEGORY_HEIGHT && mouseButton == 0)
                {
                    category.hidden = !category.hidden;
                    this.consumedClick = true;

                    return true;
                }

                y -= CATEGORY_HEIGHT + 5;

                if (category.isHidden() || (count == 0 && !this.noFilter()))
                {
                    continue;
                }

                int ix = (int) (x / (this.area.w / (float) row));
                int iy = y / this.cellHeight;
                int i = ix + (y < 0 ? -1 : iy) * row;

                if (i >= 0 && i < count)
                {
                    int real = category.getMorphs().size();

                    if (count == real)
                    {
                        this.pick(category.getMorphs().get(i), category);

                        result = true;

                        break;
                    }
                    else
                    {
                        for (int j = 0, k = -1; j < real; j ++)
                        {
                            AbstractMorph morph = category.getMorphs().get(j);

                            if (this.isMatching(morph))
                            {
                                k ++;
                            }

                            if (i == k)
                            {
                                this.pick(morph, category);

                                result = true;
                                break category;
                            }
                        }
                    }
                }

                y -= this.getCategoryHeight(count) + 5;
            }

            if (!result)
            {
                this.pick(null, null);
            }
        }

        return result;
    }

    @Override
    public GuiContextMenu createContextMenu(GuiContext context)
    {
        if (this.parent == null)
        {
            return super.createContextMenu(context);
        }

        GuiSimpleContextMenu contextMenu = new GuiSimpleContextMenu(this.mc);
        AbstractMorph morph = this.hoverMorph;
        IMorphPickerParent picker = this.picker();

        if (morph != null)
        {
            if (picker != null && !(this.hoverCategory instanceof UserCategory))
            {
                Runnable runnable = picker.showGlobalMorphs(morph);

                if (runnable != null)
                {
                    contextMenu.action(Icons.UPLOAD, IKey.lang("metamorph.gui.creative.context.add_global"), runnable);
                }
            }

            if (picker != null)
            {
                contextMenu.action(Icons.EDIT, IKey.lang("metamorph.gui.creative.context.edit"), () -> picker.enterEditMorph(morph));
            }

            contextMenu.action(Icons.COPY, IKey.lang("metamorph.gui.creative.context.copy_command"), () -> MorphContextActions.copyCommand(morph, this.clipboard));
            contextMenu.action(Icons.COPY, IKey.lang("metamorph.gui.creative.context.copy"), () -> MorphContextActions.copyNbt(morph, this.clipboard));
        }

        return contextMenu;
    }

    /** The picker capability of {@link #parent}, or {@code null}. */
    protected IMorphPickerParent picker()
    {
        return this.parent instanceof IMorphPickerParent ? (IMorphPickerParent) this.parent : null;
    }

    /* Hovering (exposed for the picker's tooltip/context-menu plumbing) */

    public AbstractMorph getHoverMorph()
    {
        return this.hoverMorph;
    }

    public MorphCategory getHoverCategory()
    {
        return this.hoverCategory;
    }

    @Override
    public void draw(GuiContext context)
    {
        this.drawMorphs(context);

        int h = this.getFullHeight();

        if (this.area.h != h)
        {
            this.flex().h(h);

            GuiElement treeParent = this.getParent();
            GuiElement grandparent = treeParent == null ? null : treeParent.getParent();

            if (grandparent != null)
            {
                grandparent.resize();
            }
        }

        super.draw(context);
    }

    /**
     * Draw morphs
     */
    protected void drawMorphs(GuiContext context)
    {
        if (this.section.categories.isEmpty())
        {
            return;
        }

        /* Draw header */
        Icon toggleIcon = this.section.hidden ? Icons.MOVE_DOWN : Icons.MOVE_UP;
        int fontHeight = GuiDraw.fontHeight(this.font);

        GuiDraw.drawRect(this.area.x, this.area.y, this.area.ex(), this.area.y + HEADER_HEIGHT, 0xbb000000);

        GuiDraw.drawStringWithShadow(this.font, this.section.getTitle(), this.area.x + 7, this.area.y + 10 - fontHeight / 2, 0xffffff);
        toggleIcon.render(this.area.ex() - 18 - 3, this.area.y + 10 + (this.section.hidden ? 1 : -1), 0, 0.5F);

        /* Draw categories */
        int y = HEADER_HEIGHT;

        this.hoverMorph = null;
        this.hoverCategory = null;

        if (this.section.hidden)
        {
            return;
        }

        Area viewport = context.getViewport();
        int row = this.getPerRow();

        category:
        for (MorphCategory category : this.section.categories)
        {
            int count = this.getMorphsSize(category);

            GuiDraw.drawTextBackground(this.font, category.getTitle(), this.area.x + 7, this.area.y + y + 8 - fontHeight / 2, 0xeeeeee, ColorUtils.HALF_BLACK, 2);

            (category.hidden ? Icons.MOVE_DOWN : Icons.MOVE_UP).render(this.area.ex() - 18 - 3, this.area.y + y + CATEGORY_HEIGHT / 2 + (category.hidden ? 1 : -1), 0, 0.5F);

            Area.SHARED.copy(this.area);
            Area.SHARED.y = this.area.y + y;
            Area.SHARED.h = CATEGORY_HEIGHT + this.getCategoryHeight(category);

            if (Area.SHARED.isInside(context.mouseX, context.mouseY))
            {
                this.hoverCategory = category;
            }

            float x = 0;
            y += CATEGORY_HEIGHT + 5;

            if (category.isHidden() || (count == 0 && !this.noFilter()))
            {
                continue;
            }

            for (int i = 0, j = 0; i < category.getMorphs().size(); i ++)
            {
                AbstractMorph morph = category.getMorphs().get(i);

                if (!this.isMatching(morph))
                {
                    continue;
                }

                if (j != 0 && j % row == 0)
                {
                    x = 0;
                    y += this.cellHeight;
                }

                int mx = this.area.x + Math.round(x);
                int my = this.area.y + y;

                x += this.area.w / (float) row;
                int w = Math.round(x - (mx - this.area.x));

                Area.SHARED.set(mx, my, w, this.cellHeight);

                if (Area.SHARED.isInside(context.mouseX, context.mouseY))
                {
                    this.hoverMorph = morph;
                }

                if (Area.SHARED.intersects(viewport))
                {
                    GuiDraw.scissor(mx, my, w, this.cellHeight, context);
                    this.drawMorph(context, morph, mx, my, w, this.cellHeight, this.hoverMorph == morph, this.morph == morph);
                    GuiDraw.unscissor(context);
                }

                if (Area.SHARED.y > viewport.ey())
                {
                    break category;
                }

                j ++;
            }

            y += this.cellHeight + 5;
        }
    }

    /**
     * Draw individual morph
     */
    protected void drawMorph(GuiContext context, AbstractMorph morph, int x, int y, int w, int h, boolean hover, boolean selected)
    {
        if (selected && !morph.errorRendering)
        {
            GuiDraw.drawRect(x, y, x + w, y + h, 0xaa000000 + McLib.primaryColor.get());
        }
        else if (hover)
        {
            GuiDraw.drawRect(x, y, x + w, y + h, 0x66000000);
        }

        int spot = (int) (w * 0.4F);
        int spotX = x + w / 2;
        int spotY = y + h / 2;

        GuiDraw.drawDropCircleShadow(spotX, spotY, spot, (int) (spot * 0.65F), 10, 0x44000000, 0);

        if (morph.errorRendering)
        {
            GuiDraw.drawOutline(x, y, x + w, y + h, 0x88ff0000, 4);
            GuiDraw.drawOutline(x, y, x + w, y + h, 0xffff0000, 2);

            return;
        }

        if (!this.renderMorphOnScreen(morph, x + w / 2, y + (int) (h * 0.7F), w * 0.4F, 1))
        {
            return;
        }

        if (selected)
        {
            GuiDraw.drawOutline(x, y, x + w, y + h, 0xff000000 + McLib.primaryColor.get(), 2);
        }

        if (morph.keybind != -1)
        {
            String key = Keys.getKeyName(morph.keybind);
            int fontHeight = GuiDraw.fontHeight(this.font);
            int kw = GuiDraw.textWidth(this.font, key);
            int kx = x + w - 6 - kw;
            int ky = y + h - 6 - fontHeight;

            GuiDraw.drawRect(kx - 3, ky - 2, kx + kw + 3, ky + fontHeight + 2, 0xff000000);
            GuiDraw.drawStringWithShadow(this.font, key, kx, ky, 0xffffff);
        }

        if (morph.favorite)
        {
            /* Stupid hack because the morph seems to change the blend function or something */
            RenderSystem.defaultBlendFunc();
            GuiDraw.drawOutlinedIcon(Icons.FAVORITE, x + 2, y + 2, 0xffffffff);
        }
    }

    protected boolean renderMorphOnScreen(AbstractMorph morph, int x, int y, float scale, float alpha)
    {
        return MorphRenderUtils.renderOnScreen(morph, this.mc == null ? null : this.mc.player, x, y, scale, alpha);
    }
}
