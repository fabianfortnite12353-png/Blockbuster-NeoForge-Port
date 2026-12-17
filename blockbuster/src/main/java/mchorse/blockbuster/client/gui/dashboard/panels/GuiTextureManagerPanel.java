package mchorse.blockbuster.client.gui.dashboard.panels;

import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.blockbuster.client.gui.dashboard.GuiBlockbusterPanel;
import mchorse.blockbuster.client.textures.MipmapTexture;
import mchorse.blockbuster.utils.BlockbusterPaths;
import mchorse.blockbuster.utils.TextureUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiListElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiResourceLocationListElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiSearchListElement;
import mchorse.mclib.client.gui.framework.elements.modals.GuiMessageModal;
import mchorse.mclib.client.gui.framework.elements.modals.GuiModal;
import mchorse.mclib.client.gui.framework.elements.modals.GuiPromptModal;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.mclib.GuiDashboard;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.Direction;
import mchorse.mclib.utils.ReflectionUtils;
import mchorse.mclib.utils.resources.RLUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import org.apache.commons.io.FilenameUtils;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.io.File;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class GuiTextureManagerPanel extends GuiBlockbusterPanel
{
    public GuiSearchResourceLocationList textures;
    public GuiToggleElement linear;
    public GuiToggleElement mipmap;
    public GuiButtonElement remove;
    public GuiButtonElement replace;
    public GuiButtonElement export;
    public GuiIconElement copy;

    private ResourceLocation rl;
    private IKey title = IKey.lang("blockbuster.gui.texture.title");
    private IKey subtitle = IKey.lang("blockbuster.gui.texture.subtitle");

    public GuiTextureManagerPanel(Minecraft mc, GuiDashboard dashboard)
    {
        super(mc, dashboard);

        this.textures = new GuiSearchResourceLocationList(mc, (rl) -> this.pickRL(rl.get(0)));
        this.textures.list.background();
        this.linear = new GuiToggleElement(mc, IKey.lang("blockbuster.gui.texture.linear"), false, (b) -> this.setLinear(b.isToggled()));
        this.linear.tooltip(IKey.lang("blockbuster.gui.texture.linear_tooltip"), Direction.LEFT);
        this.mipmap = new GuiToggleElement(mc, IKey.lang("blockbuster.gui.texture.mipmap"), false, (b) -> this.setMipmap(b.isToggled()));
        this.mipmap.tooltip(IKey.lang("blockbuster.gui.texture.mipmap_tooltip"), Direction.LEFT);
        this.remove = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.remove"), (b) -> this.remove());
        this.replace = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.texture.replace"), (b) -> this.replace());
        this.export = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.texture.export"), (b) -> this.export());
        this.copy = new GuiIconElement(mc, Icons.COPY, (b) -> this.copy());
        this.copy.tooltip(IKey.lang("blockbuster.gui.texture.copy"), Direction.TOP).flex().wh(20, 20);

        GuiElement element = new GuiElement(mc);

        element.flex().relative(this).xy(1F, 1F).w(148).anchor(1F, 1F).column(5).vertical().stretch().padding(10);
        this.textures.flex().relative(this.area).set(10, 50, 0, 0).w(1, -30 - 128).h(1, -60);

        element.add(Elements.row(mc, 5, 0, this.export, this.copy));
        element.add(this.replace, this.remove, this.linear, this.mipmap);
        this.add(this.textures, element);
    }

    @Override
    public boolean isClientSideOnly()
    {
        return true;
    }

    private Map<net.minecraft.resources.ResourceLocation, AbstractTexture> map()
    {
        return ReflectionUtils.getTextures(this.mc.getTextureManager());
    }

    private AbstractTexture bind(net.minecraft.resources.ResourceLocation id)
    {
        AbstractTexture texture = this.map().get(id);

        if (texture == null)
        {
            return null;
        }

        RenderSystem.setShaderTexture(0, id);
        RenderSystem.bindTexture(texture.getId());

        return texture;
    }

    private void copy()
    {
        ResourceLocation location = this.textures.list.getCurrentFirst();

        if (location == null)
        {
            return;
        }

        GuiUtils.setClipboardString(location.toString());
    }

    private void export()
    {
        ResourceLocation location = this.textures.list.getCurrentFirst();

        if (location == null)
        {
            return;
        }

        String name = FilenameUtils.getBaseName(location.getResourcePath());
        File folder = BlockbusterPaths.configRoot().resolve("export").toFile();
        File file = TextureUtils.getFirstAvailableFile(folder, name);

        folder.mkdirs();

        if (this.bind(TextureManagerLogic.toIdentifier(location)) == null)
        {
            return;
        }

        int w = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int h = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        ByteBuffer buffer = ByteBuffer.allocateDirect(w * h * 4);

        GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);

        byte[] rgba = new byte[w * h * 4];
        buffer.get(rgba);

        try
        {
            ImageIO.write(TextureUtils.imageFromRgba(rgba, w, h), "png", file);
            GuiModal.addFullModal(this, () ->
            {
                GuiMessageModal modal = new GuiMessageModal(this.mc, IKey.format("blockbuster.gui.texture.export_modal", file.getName()));
                GuiButtonElement open = new GuiButtonElement(this.mc, IKey.lang("blockbuster.gui.texture.open_folder"), (b) ->
                {
                    modal.removeFromParent();
                    GuiUtils.openFolder(BlockbusterPaths.configRoot().resolve("export").toFile().getAbsolutePath());
                });

                modal.bar.add(open);

                return modal;
            });
        }
        catch (Exception e)
        {
            e.printStackTrace();
            GuiModal.addFullModal(this, () -> new GuiMessageModal(this.mc, IKey.lang("blockbuster.gui.texture.export_error")));
        }
    }

    private void pickRL(ResourceLocation rl)
    {
        if (this.rl == null)
        {
            this.linear.toggled(false);
            this.mipmap.toggled(false);
            this.rl = rl;
        }
        else
        {
            try
            {
                net.minecraft.resources.ResourceLocation id = TextureManagerLogic.toIdentifier(rl);
                AbstractTexture texture = this.bind(id);

                int filter = GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER);

                boolean mipmap = texture instanceof MipmapTexture;
                boolean linear = TextureManagerLogic.isLinear(filter);

                this.linear.toggled(linear);
                this.mipmap.toggled(mipmap);
                this.rl = rl;
            }
            catch (Exception e)
            {}
        }
    }

    private void setLinear(boolean linear)
    {
        if (this.rl == null)
        {
            return;
        }

        this.bind(TextureManagerLogic.toIdentifier(this.rl));

        boolean mipmap = this.mipmap.isToggled();

        int min = TextureManagerLogic.minFilter(linear, mipmap);
        int mag = TextureManagerLogic.magFilter(linear);

        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, min);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, mag);
    }

    private void setMipmap(boolean mipmap)
    {
        if (this.rl == null)
        {
            return;
        }

        Map<net.minecraft.resources.ResourceLocation, AbstractTexture> map = this.map();
        net.minecraft.resources.ResourceLocation id = TextureManagerLogic.toIdentifier(this.rl);
        AbstractTexture tex = map.get(id);

        boolean mipmapped = tex instanceof MipmapTexture;

        /* Add or remove mipmap */
        if (mipmap && !mipmapped)
        {
            AbstractTexture removed = map.remove(id);

            if (removed != null)
            {
                TextureUtil.releaseTextureId(removed.getId());
            }

            try
            {
                /* Load texture manually */
                MipmapTexture mip = new MipmapTexture(id);
                mip.load(this.mc.getResourceManager());

                map.put(id, mip);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }
        else if (!mipmap && mipmapped)
        {
            AbstractTexture removed = map.remove(id);

            if (removed != null)
            {
                TextureUtil.releaseTextureId(removed.getId());
            }
        }
    }

    private void remove()
    {
        if (this.rl == null)
        {
            return;
        }

        Map<net.minecraft.resources.ResourceLocation, AbstractTexture> map = this.map();
        AbstractTexture removed = map.remove(TextureManagerLogic.toIdentifier(this.rl));

        if (removed != null)
        {
            TextureUtil.releaseTextureId(removed.getId());
        }

        this.pickRL(TextureManagerLogic.removeAndReindex(this.textures.list, this.rl));
    }

    private void replace()
    {
        if (this.rl == null || GuiModal.hasModal(this))
        {
            return;
        }

        GuiModal.addModal(this, () ->
        {
            GuiPromptModal modal = new GuiPromptModal(this.mc, IKey.lang("blockbuster.gui.texture.replace_modal"), this::replace);

            modal.text.field.setMaxStringLength(2000);
            modal.setValue(this.rl.toString());
            modal.flex().relative(this.area).set(10, 50, 0, 0).w(1, -30 - 128).h(1, -60);

            return modal;
        });
    }

    private void replace(String string)
    {
        if (this.rl.toString().equals(string))
        {
            return;
        }

        net.minecraft.resources.ResourceLocation current = TextureManagerLogic.toIdentifier(this.rl);
        net.minecraft.resources.ResourceLocation other = TextureManagerLogic.toIdentifier(RLUtils.create(string));

        TextureManagerLogic.alias(this.map(), current, other);
    }

    @Override
    public void open()
    {
        TextureManagerLogic.fill(this.textures.list, this.map().keySet());

        this.pickRL(this.rl);
        this.textures.list.setCurrent(this.rl);
    }

    @Override
    public void draw(GuiContext context)
    {
        GuiDraw.drawString(this.font, this.title.get(), this.area.x + 10, this.area.y + 10, 0xffffff);
        GuiDraw.drawMultiText(this.font, this.subtitle.get(), this.area.x + 10, this.area.y + 26, 0xcccccc, this.area.w - 158);

        /* Draw preview */
        if (this.rl != null)
        {
            net.minecraft.resources.ResourceLocation id = TextureManagerLogic.toIdentifier(this.rl);

            if (this.bind(id) != null)
            {
                int w = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
                int h = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);

                int x = this.area.ex();
                int y = this.area.y + 10;
                int fw = w;
                int fh = h;

                if (fw > 128 || fh > 128)
                {
                    fw = fh = 128;

                    if (w > h)
                    {
                        fh = (int) ((h / (float) w) * fw);
                    }
                    else if (h > w)
                    {
                        fw = (int) ((w / (float) h) * fh);
                    }
                }

                x -= fw + 10;

                GuiDraw.resetColor();
                Icons.CHECKBOARD.renderArea(x, y, fw, fh);

                this.bind(id);
                GuiDraw.drawBillboard(x, y, 0, 0, fw, fh, fw, fh);
            }
        }

        super.draw(context);
    }

    public static class GuiSearchResourceLocationList extends GuiSearchListElement<ResourceLocation>
    {
        public GuiSearchResourceLocationList(Minecraft mc, Consumer<List<ResourceLocation>> callback)
        {
            super(mc, callback);
        }

        @Override
        protected GuiListElement<ResourceLocation> createList(Minecraft mc, Consumer<List<ResourceLocation>> callback)
        {
            return new GuiResourceLocationListElement(mc, callback);
        }
    }
}
