package mchorse.blockbuster_pack.client.gui;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.api.ModelPose;
import mchorse.blockbuster.api.formats.obj.OBJMaterial;
import mchorse.blockbuster.client.gui.dashboard.panels.model_editor.utils.GuiBBModelRenderer;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.render.LayerBodyPart;
import mchorse.blockbuster.client.render.RenderCustomModel;
import mchorse.blockbuster_pack.morphs.CustomMorph;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTexturePicker;
import mchorse.mclib.client.gui.framework.elements.list.GuiStringListElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDrawable;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.Label;
import mchorse.mclib.client.gui.utils.LegacyKeyCodes;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.ColorUtils;
import mchorse.mclib.utils.Direction;
import mchorse.mclib.utils.files.entries.AbstractEntry;
import mchorse.mclib.utils.files.entries.FileEntry;
import mchorse.mclib.utils.files.entries.FolderEntry;
import mchorse.mclib.utils.resources.RLUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.bodypart.BodyPart;
import mchorse.metamorph.bodypart.GuiBodyPartEditor;
import mchorse.metamorph.client.gui.editor.GuiAbstractMorph;
import mchorse.metamorph.client.gui.editor.GuiMorphPanel;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class GuiCustomMorph extends GuiAbstractMorph<CustomMorph>
{
    public GuiPosePanel poseEditor;
    public GuiCustomBodyPartEditor bodyPart;
    public GuiMaterialsPanel materials;
    public GuiModelRendererBodyPart bbRenderer;

    public static void addSkins(AbstractMorph morph, List<Label<CompoundTag>> list, String name, FolderEntry entry)
    {
        if (entry == null)
        {
            return;
        }

        for (AbstractEntry childEntry : entry.getEntries())
        {
            if (childEntry instanceof FileEntry)
            {
                ResourceLocation location = ((FileEntry) childEntry).resource;
                String label = location.getResourcePath();
                int index = label.indexOf("/skins/");

                if (index != -1)
                {
                    label = label.substring(index + 7);
                }

                addPreset(morph, list, name, label, location);
            }
            else if (childEntry instanceof FolderEntry)
            {
                FolderEntry childFolder = (FolderEntry) childEntry;

                if (!childFolder.isTop())
                {
                    addSkins(morph, list, name, childFolder);
                }
            }
        }
    }

    public static void addPreset(AbstractMorph morph, List<Label<CompoundTag>> list, String name, String label, ResourceLocation skin)
    {
        try
        {
            CompoundTag tag = morph.toNBT();

            tag.putString(name, skin.toString());
            list.add(new Label<CompoundTag>(IKey.str(label), tag));
        }
        catch (Exception e)
        {}
    }

    public GuiCustomMorph(Minecraft mc)
    {
        super(mc);

        /* Nice shadow on bottom */
        this.prepend(new GuiDrawable((context) ->
        {
            GuiDraw.drawVerticalGradientRect(0, this.area.ey() - 30, this.area.w, this.area.ey(), 0, ColorUtils.HALF_BLACK);
        }));

        /* Morph panels */
        this.poseEditor = new GuiPosePanel(mc, this);
        this.bodyPart = new GuiCustomBodyPartEditor(mc, this);
        this.materials = new GuiMaterialsPanel(mc, this);

        this.defaultPanel = this.poseEditor;
        this.registerPanel(this.materials, IKey.lang("blockbuster.gui.builder.materials"), Icons.MATERIAL);
        this.registerPanel(this.bodyPart, IKey.lang("blockbuster.gui.builder.body_part"), Icons.LIMB);
        this.registerPanel(this.poseEditor, IKey.lang("blockbuster.gui.builder.pose_editor"), Icons.POSE);

        this.keys().register(IKey.lang("blockbuster.gui.builder.pick_skin"), LegacyKeyCodes.KEY_P, () ->
        {
            this.setPanel(this.materials);

            if (!this.materials.picker.hasParent())
            {
                this.materials.skin.clickItself(GuiBase.getCurrent());
            }
        }).held(LegacyKeyCodes.KEY_LSHIFT);

        this.keys().register(IKey.lang("blockbuster.gui.builder.pick_texture"), LegacyKeyCodes.KEY_E, () ->
        {
            this.setPanel(this.materials);

            if (!this.materials.picker.hasParent())
            {
                this.materials.texture.clickItself(GuiBase.getCurrent());
            }
        }).held(LegacyKeyCodes.KEY_LSHIFT);
    }

    @Override
    protected GuiModelRenderer createMorphRenderer(Minecraft mc)
    {
        this.bbRenderer = new GuiModelRendererBodyPart(mc);
        this.bbRenderer.looking = false;
        this.bbRenderer.origin = true;

        this.bbRenderer.pickLimbs(() -> this.view.delegate);

        return this.bbRenderer;
    }

    @Override
    protected void setupRenderer(CustomMorph morph)
    {
        super.setupRenderer(morph);

        ModelPose pose = morph.getCurrentPose();

        if (pose != null)
        {
            this.bbRenderer.setScale(1.25F + pose.size[0]);
            this.bbRenderer.setPosition(0, pose.size[1] / 2F, 0);
        }
    }

    @Override
    public void setPanel(GuiMorphPanel panel)
    {
        this.bbRenderer.limb = null;
        this.updateModelRenderer();

        super.setPanel(panel);
    }

    @Override
    protected boolean wantsBodyPartKey(GuiMorphPanel panel)
    {
        return panel instanceof GuiBodyPartEditor;
    }

    @Override
    public boolean canEdit(AbstractMorph morph)
    {
        return morph instanceof CustomMorph && ((CustomMorph) morph).model != null;
    }

    @Override
    public void startEdit(CustomMorph morph)
    {
        morph.parts.reinitBodyParts();

        this.bodyPart.setLimbs(morph.model.limbs.keySet());

        this.bbRenderer.morph = morph;
        this.bbRenderer.limb = null;

        super.startEdit(morph);

        this.updateModelRenderer();
    }

    @Override
    public List<Label<CompoundTag>> getPresets(CustomMorph morph)
    {
        List<Label<CompoundTag>> list = new ArrayList<Label<CompoundTag>>();

        /* Presets baked into the model.json (name -> SNBT fragment), merged over
         * the current morph NBT. */
        if (morph != null && morph.model != null)
        {
            for (Map.Entry<String, String> entry : morph.model.presets.entrySet())
            {
                this.addPreset(morph, list, entry.getKey(), entry.getValue());
            }
        }

        if (morph != null && morph.model != null)
        {
            addSkins(morph, list, "Skin", ClientProxy.skins(morph.getKey() + "/skins"));
            addSkins(morph, list, "Skin", ClientProxy.skins(morph.model.skins + "/skins"));
        }

        return list;
    }

    public void updateModelRenderer()
    {
        CustomMorph custom = this.morph;

        if (custom == null || this.bbRenderer == null || custom.model == null)
        {
            return;
        }

        ResourceLocation texture = custom.skin == null ? custom.model.defaultTexture : custom.skin;

        this.bbRenderer.materials = custom.materials;
        this.bbRenderer.model = ModelCustom.MODELS.get(custom.getKey());
        /* Both forms: the Identifier picks the render layer, the McLib location
         * is what an is3D limb extrudes from (see GuiBBModelRenderer.skin). */
        this.bbRenderer.skin = texture;
        this.bbRenderer.texture = texture == null ? null : texture.toIdentifier();
        this.bbRenderer.setPose(custom.getCurrentPose());
    }

    public static class GuiMaterialsPanel extends GuiMorphPanel<CustomMorph, GuiCustomMorph>
    {
        /* Materials */
        public GuiButtonElement skin;
        public GuiButtonElement texture;
        public GuiStringListElement materials;
        public GuiTexturePicker picker;
        public GuiToggleElement keying;

        public GuiMaterialsPanel(Minecraft mc, GuiCustomMorph editor)
        {
            super(mc, editor);

            Consumer<ResourceLocation> skin = (rl) ->
            {
                this.morph.skin = RLUtils.clone(rl);
                this.editor.updateModelRenderer();
            };

            Consumer<ResourceLocation> material = this::setCurrentMaterialRL;

            /* Materials view */
            this.skin = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.builder.pick_skin"), (b) ->
            {
                this.picker.refresh();
                this.picker.fill(this.morph.skin);
                this.picker.callback = skin;
                this.add(this.picker);
                this.picker.resize();
            });
            this.texture = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.builder.pick_texture"), (b) ->
            {
                ResourceLocation location = this.morph.materials.get(this.materials.getCurrentFirst());

                this.picker.refresh();
                this.picker.fill(location);
                this.picker.callback = material;
                this.add(this.picker);
                this.picker.resize();
            });
            this.materials = new GuiStringListElement(mc, (str) -> this.materials.setCurrent(str.get(0)));
            this.materials.background();
            this.keying = new GuiToggleElement(mc, IKey.lang("blockbuster.gui.image.keying"), false, (b) -> this.morph.keying = b.isToggled());
            this.keying.tooltip(IKey.lang("blockbuster.gui.image.keying_tooltip"), Direction.TOP);
            this.picker = new GuiTexturePicker(mc, skin);

            this.skin.flex().relative(this).set(10, 10, 110, 20);
            this.texture.flex().relative(this.skin).set(0, 25, 110, 20);
            this.materials.flex().relative(this.texture).set(0, 25, 110, 0).hTo(this.keying.flex(), -5);
            this.keying.flex().relative(this).x(10).w(110).y(1F, -24);
            this.picker.flex().relative(this).wh(1F, 1F);

            this.add(this.skin, this.texture, this.keying, this.materials);
        }

        void setCurrentMaterialRL(ResourceLocation rl)
        {
            String key = this.materials.getCurrentFirst();

            if (rl == null)
            {
                this.morph.materials.remove(key);
            }
            else
            {
                this.morph.materials.put(key, rl);
            }

            this.editor.updateModelRenderer();
        }

        @Override
        public void fillData(CustomMorph morph)
        {
            super.fillData(morph);

            this.materials.clear();

            for (Map.Entry<String, OBJMaterial> entry : morph.model.materials.entrySet())
            {
                if (entry.getValue().useTexture)
                {
                    this.materials.add(entry.getKey());
                }
            }

            this.materials.sort();
            this.picker.removeFromParent();

            boolean noMaterials = this.materials.getList().isEmpty();

            if (!noMaterials)
            {
                this.materials.setIndex(0);
            }

            this.materials.setVisible(!noMaterials);
            this.texture.setVisible(!noMaterials);
            this.keying.toggled(morph.keying);
        }

        @Override
        public void finishEditing()
        {
            this.picker.close();

            super.finishEditing();
        }

        @Override
        public void draw(GuiContext context)
        {
            if (this.materials.isVisible())
            {
                GuiDraw.drawStringWithShadow(this.font, I18n.get("blockbuster.gui.builder.obj_materials"), this.materials.area.x, this.materials.area.y - 12, 0xffffff);
            }

            super.draw(context);
        }
    }

    public static class GuiModelRendererBodyPart extends GuiBBModelRenderer
    {
        public CustomMorph morph;

        public GuiModelRendererBodyPart(Minecraft mc)
        {
            super(mc);
        }

        @Override
        protected float getScale()
        {
            return this.morph == null ? 1F : this.morph.scale;
        }

        @Override
        protected void renderModel(PoseStack matrices)
        {
            super.renderModel(matrices);

            if (this.morph == null || this.model == null || this.entity == null)
            {
                return;
            }

            try
            {
                MultiBufferSource.BufferSource consumers = this.mc == null
                    ? null
                    : this.mc.renderBuffers().bufferSource();

                MorphRenderContext.push(matrices, consumers, MorphRenderContext.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, this.partialTicks);

                try
                {
                    LayerBodyPart.renderBodyParts(this.entity, this.morph, this.morph.parts, this.model,
                        this.poseContext(), this.partialTicks, RenderCustomModel.BODY_PART_SCALE);

                    if (consumers != null)
                    {
                        consumers.endBatch();
                    }
                }
                finally
                {
                    MorphRenderContext.pop();
                }
            }
            catch (Exception e)
            {
                /* Total: a broken body part never takes the editor down. */
            }
        }
    }

    public static class GuiCustomBodyPartEditor extends GuiBodyPartEditor implements ILimbSelector
    {
        public GuiCustomBodyPartEditor(Minecraft mc, GuiAbstractMorph editor)
        {
            super(mc, editor);
        }

        @Override
        protected void setPart(BodyPart part)
        {
            super.setPart(part);

            if (part != null)
            {
                GuiCustomMorph parent = (GuiCustomMorph) this.editor;

                parent.bbRenderer.limb = parent.morph.model.limbs.get(part.limb);
            }
        }

        @Override
        protected void pickLimb(String limbName)
        {
            GuiCustomMorph parent = (GuiCustomMorph) this.editor;

            super.pickLimb(limbName);
            parent.bbRenderer.limb = parent.morph.model.limbs.get(limbName);
        }

        @Override
        public void setLimb(String limb)
        {
            try
            {
                this.pickLimb(limb);
                this.limbs.setCurrent(limb);
            }
            catch (Exception e) {}
        }
    }
}
