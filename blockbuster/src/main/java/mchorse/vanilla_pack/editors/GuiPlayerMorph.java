package mchorse.vanilla_pack.editors;

import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.EntityMorph;
import mchorse.metamorph.util.MMIcons;
import mchorse.vanilla_pack.editors.panels.GuiUsernamePanel;
import net.minecraft.client.Minecraft;

public class GuiPlayerMorph extends GuiEntityMorph
{
    public GuiUsernamePanel username;

    public GuiPlayerMorph(Minecraft mc)
    {
        super(mc);

        this.username = new GuiUsernamePanel(mc, this);
        this.registerPanel(this.username, IKey.lang("metamorph.gui.panels.username"), MMIcons.USER);

        this.defaultPanel = this.username;
    }

    @Override
    public boolean canEdit(AbstractMorph morph)
    {
        return morph instanceof EntityMorph entity && entity.isPlayer();
    }
}
