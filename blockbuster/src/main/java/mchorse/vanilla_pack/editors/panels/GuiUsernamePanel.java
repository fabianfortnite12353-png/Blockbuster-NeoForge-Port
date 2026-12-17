package mchorse.vanilla_pack.editors.panels;

import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.metamorph.api.morphs.EntityMorph;
import mchorse.metamorph.client.gui.editor.GuiMorphPanel;
import mchorse.vanilla_pack.editors.GuiPlayerMorph;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;

public class GuiUsernamePanel extends GuiMorphPanel<EntityMorph, GuiPlayerMorph>
{
    public GuiTextElement username;

    public GuiToggleElement slim;

    public int counter = -1;

    public GuiUsernamePanel(Minecraft mc, GuiPlayerMorph editor)
    {
        super(mc, editor);

        this.username = new GuiTextElement(mc, 120, (str) -> this.editUsername(str));
        this.username.flex().relative(this).set(10, 10, 0, 20).w(1, -20).y(1, -30);

        this.slim = new GuiToggleElement(mc, IKey.lang("metamorph.gui.panels.slim"), false, (b) -> this.editSlim(b.isToggled()));
        this.slim.flex().relative(this.username).set(0, -30, 0, 20).w(1F);

        this.add(this.username, this.slim);
    }

    private void editSlim(boolean value)
    {
        this.morph.slim = value;
        this.morph.resetEntity();
    }

    private void editUsername(String str)
    {
        if (str.isEmpty())
        {
            return;
        }

        this.counter = 15;
    }

    @Override
    public void fillData(EntityMorph morph)
    {
        super.fillData(morph);

        this.username.setText(morph.profile == null ? "" : morph.profile.getName());
        this.slim.toggled(morph.slim);
    }

    public boolean updateCounter()
    {
        if (this.counter < 0)
        {
            return false;
        }

        if (this.counter == 0 && !this.username.field.getText().isEmpty())
        {
            EntityMorph morph = this.morph;

            morph.resetEntity();
            morph.setProfile(this.username.field.getText());
        }

        this.counter--;

        return true;
    }

    @Override
    public void draw(GuiContext context)
    {
        if (this.updateCounter())
        {
            String updating = I18n.get("metamorph.gui.panels.updating");
            int w = this.font.width(updating);

            GuiDraw.drawStringWithShadow(this.font, updating, this.username.area.ex() - w, this.username.area.y - 12, 0xaaaaaa);
        }

        super.draw(context);

        if (this.username.isVisible())
        {
            GuiDraw.drawStringWithShadow(this.font, I18n.get("metamorph.gui.panels.username"), this.username.area.x, this.username.area.y - 12, 0xffffff);
        }
    }
}
