package mchorse.vanilla_pack.editors;

import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.Label;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.EntityMorph;
import mchorse.metamorph.bodypart.GuiBodyPartEditor;
import mchorse.metamorph.client.gui.editor.GuiAbstractMorph;
import mchorse.metamorph.client.gui.editor.GuiMorphPanel;
import mchorse.metamorph.client.render.EntityMorphLimbNames;
import mchorse.metamorph.client.render.EntityMorphRenderer;
import mchorse.vanilla_pack.editors.panels.GuiEntityPanel;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.entity.LivingEntity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class GuiEntityMorph extends GuiAbstractMorph<EntityMorph>
{
    public static final List<String> animals = Arrays.asList("minecraft:pig", "minecraft:chicken", "minecraft:cow", "minecraft:mooshroom", "minecraft:polar_bear", "minecraft:sheep", "minecraft:ocelot");

    public static final String[] CAT_VARIANTS = {"minecraft:black", "minecraft:red", "minecraft:siamese"};

    public GuiEntityPanel entityPanel;
    public GuiBodyPartEditor bodyPart;

    public GuiEntityMorph(Minecraft mc)
    {
        super(mc);

        this.bodyPart = new GuiBodyPartEditor(mc, this);
        this.entityPanel = new GuiEntityPanel(mc, this);

        this.registerPanel(this.bodyPart, IKey.lang("metamorph.gui.body_parts.parts"), Icons.LIMB);
        this.registerPanel(this.entityPanel, IKey.lang("metamorph.gui.editor.entity"), Icons.POSE);
        this.defaultPanel = this.entityPanel;
    }

    @Override
    protected boolean wantsBodyPartKey(GuiMorphPanel panel)
    {
        return panel instanceof GuiBodyPartEditor;
    }

    @Override
    public boolean canEdit(AbstractMorph morph)
    {
        return morph instanceof EntityMorph;
    }

    @Override
    public void startEdit(EntityMorph morph)
    {
        if (morph.getEntity() == null && this.mc != null)
        {
            morph.setupEntity(this.mc.level);
        }

        morph.parts.reinitBodyParts();
        this.bodyPart.setLimbs(this.limbsOf(morph));

        super.startEdit(morph);
    }

    protected Collection<String> limbsOf(EntityMorph morph)
    {
        LivingEntity entity = morph.getEntity();

        if (this.mc == null || entity == null)
        {
            return Collections.emptyList();
        }

        return EntityMorphLimbNames.names(EntityMorphRenderer.modelOf(this.mc.getEntityRenderDispatcher(), entity));
    }

    @Override
    public List<Label<CompoundTag>> getPresets(EntityMorph morph)
    {
        List<Label<CompoundTag>> presets = new ArrayList<Label<CompoundTag>>();
        String name = morph.name;

        if (animals.contains(name))
        {
            this.addPreset(morph, presets, "Baby", "{Age:-1}");
        }

        if (name.equals("minecraft:sheep"))
        {
            this.addPreset(morph, presets, "Sheared", "{Sheared:1b}");
            this.addPreset(morph, presets, "Sheared (baby)", "{Age:-1,Sheared:1b}");

            for (int i = 1; i < 16; i++)
            {
                this.addPreset(morph, presets, "Colored sheep #" + i, "{Color:" + i + "}");
            }

            this.addPreset(morph, presets, "Jeb", "{CustomName:'\"jeb_\"'}");
            this.addPreset(morph, presets, "Baby Jeb", "{Age:-1,CustomName:'\"jeb_\"'}");
        }

        if (name.equals("minecraft:slime") || name.equals("minecraft:magma_cube"))
        {
            this.addPreset(morph, presets, "Medium", "{Size:1}");
            this.addPreset(morph, presets, "Big", "{Size:2}");
        }

        if (name.equals("minecraft:cat"))
        {
            this.addPreset(morph, presets, "Baby", "{Age:-1}");

            for (int i = 1; i < 4; i++)
            {
                this.addPreset(morph, presets, "Cat #" + i, "{variant:\"" + CAT_VARIANTS[i - 1] + "\"}");
                this.addPreset(morph, presets, "Cat #" + i + " (baby)", "{variant:\"" + CAT_VARIANTS[i - 1] + "\",Age:-1}");
            }
        }

        if (name.equals("minecraft:parrot"))
        {
            for (int i = 1; i <= 4; i++)
            {
                this.addPreset(morph, presets, "Parrot #" + i, "{Variant:" + i + "}");
            }
        }

        if (name.equals("minecraft:horse"))
        {
            for (int i = 1; i <= 6; i++)
            {
                this.addPreset(morph, presets, "Horse #" + i, "{Variant:" + i + "}");
            }
        }

        if (name.equals("minecraft:llama"))
        {
            for (int i = 1; i < 4; i++)
            {
                this.addPreset(morph, presets, "Llama #" + i, "{Variant:" + i + "}");
            }
        }

        if (name.equals("minecraft:bat"))
        {
            this.addPreset(morph, presets, "Flying", "{BatFlags:2}");
        }

        if (name.equals("minecraft:rabbit"))
        {
            for (int i = 1; i < 6; i++)
            {
                this.addPreset(morph, presets, "Rabbit #" + i, "{RabbitType:" + i + "}");
            }

            this.addPreset(morph, presets, "Toast", "{CustomName:'\"Toast\"'}");
        }

        if (name.equals("minecraft:zombie"))
        {
            this.addPreset(morph, presets, "Baby", "{IsBaby:1b}");
        }

        if (name.equals("minecraft:villager") || name.equals("minecraft:zombie_villager"))
        {
            this.addPreset(morph, presets, "Librarian", villagerData("minecraft:librarian"));
            this.addPreset(morph, presets, "Priest", villagerData("minecraft:cleric"));
            this.addPreset(morph, presets, "Smith", villagerData("minecraft:armorer"));
            this.addPreset(morph, presets, "Butcher", villagerData("minecraft:butcher"));
            this.addPreset(morph, presets, "Nitwit", villagerData("minecraft:nitwit"));
        }

        return presets;
    }

    public static String villagerData(String profession)
    {
        return "{VillagerData:{type:\"minecraft:plains\",profession:\"" + profession + "\",level:1}}";
    }

    @Override
    protected void addPreset(AbstractMorph morph, List<Label<CompoundTag>> list, String label, String json)
    {
        try
        {
            CompoundTag tag = morph.toNBT();
            CompoundTag entity = new CompoundTag();

            tag.remove("EntityData");
            entity.put("EntityData", TagParser.parseTag(json));
            tag.merge(entity);
            list.add(new Label<CompoundTag>(IKey.str(label), tag));
        }
        catch (Exception e)
        {}
    }
}
