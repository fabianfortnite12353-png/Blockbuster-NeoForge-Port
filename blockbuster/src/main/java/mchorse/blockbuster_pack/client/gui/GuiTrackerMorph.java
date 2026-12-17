package mchorse.blockbuster_pack.client.gui;

import java.util.HashMap;
import java.util.List;

import com.google.common.collect.ImmutableList;

import mchorse.blockbuster.utils.mclib.BBIcons;
import mchorse.blockbuster_pack.client.gui.trackers.GuiBaseTracker;
import mchorse.blockbuster_pack.client.gui.trackers.GuiMorphTracking;
import mchorse.blockbuster_pack.morphs.TrackerMorph;
import mchorse.blockbuster_pack.trackers.ApertureCamera;
import mchorse.blockbuster_pack.trackers.BaseTracker;
import mchorse.blockbuster_pack.trackers.MorphTracker;
import mchorse.blockbuster_pack.trackers.TrackerRegistry;
import mchorse.mclib.client.gui.framework.elements.GuiDelegateElement;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiCirculateElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.gui.editor.GuiAbstractMorph;
import mchorse.metamorph.client.gui.editor.GuiMorphPanel;
import net.minecraft.client.Minecraft;

public class GuiTrackerMorph extends GuiAbstractMorph<TrackerMorph>
{
    public GuiTrackerMorphPanel panel;

    public GuiTrackerMorph(Minecraft mc)
    {
        super(mc);

        this.panel = new GuiTrackerMorphPanel(mc, this);

        this.registerPanel(this.defaultPanel = this.panel, IKey.lang("metamorph.gui.edit"), BBIcons.EDITOR);
    }

    @Override
    public boolean canEdit(AbstractMorph morph)
    {
        return morph instanceof TrackerMorph;
    }

    public static void registerClientTrackers(Minecraft mc)
    {
        TrackerRegistry.CLIENT = new HashMap<Class<? extends BaseTracker>, Object>();
        TrackerRegistry.CLIENT.put(MorphTracker.class, new GuiMorphTracking(mc));
        TrackerRegistry.CLIENT.put(ApertureCamera.class, new GuiBaseTracker<>(mc));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static class GuiTrackerMorphPanel extends GuiMorphPanel<TrackerMorph, GuiTrackerMorph>
    {
        public GuiCirculateElement type;
        public GuiToggleElement hidden;
        public GuiDelegateElement<GuiBaseTracker> trackerPanel;

        private List<String> trackers;

        public GuiTrackerMorphPanel(Minecraft mc, GuiTrackerMorph editor)
        {
            super(mc, editor);

            this.type = new GuiCirculateElement(mc, (element) ->
            {
                BaseTracker tracker = this.morph.tracker;
                Class<? extends BaseTracker> clazz = TrackerRegistry.ID_TO_CLASS.get(this.trackers.get(element.getValue()));

                if (clazz != null)
                {
                    try
                    {
                        this.morph.tracker = clazz.getDeclaredConstructor().newInstance();
                        this.morph.tracker.copy(tracker);
                    }
                    catch (ReflectiveOperationException e)
                    {
                        e.printStackTrace();
                    }
                }

                this.updateTracker();
            });

            this.trackers = ImmutableList.copyOf(TrackerRegistry.ID_TO_CLASS.keySet());

            for (String tracker : this.trackers)
            {
                this.type.addLabel(IKey.lang("blockbuster.gui.tracker_morph.type." + tracker));
            }

            this.hidden = new GuiToggleElement(mc, IKey.lang("blockbuster.gui.tracker_morph.hidden"), element ->
            {
                this.morph.hidden = element.isToggled();
            });

            GuiElement elements = Elements.column(mc, 10, 10, Elements.label(IKey.lang("blockbuster.gui.tracker_morph.type.title")), this.type, this.hidden);
            elements.flex().relative(this).xy(0, 0).w(170);

            this.trackerPanel = new GuiDelegateElement<GuiBaseTracker>(mc, null);
            this.trackerPanel.flex().relative(elements).x(0).y(1F).wTo(this.area, 1F).hTo(this.area, 1F);

            this.add(elements, this.trackerPanel);
        }

        @Override
        public void fillData(TrackerMorph morph)
        {
            super.fillData(morph);

            this.hidden.toggled(morph.hidden);
            this.updateTracker();
        }

        private void updateTracker()
        {
            this.trackerPanel.setDelegate(null);
            this.type.setValue(0);

            if (this.morph.tracker == null)
            {
                this.morph.tracker = new MorphTracker();
            }

            if (TrackerRegistry.CLIENT == null)
            {
                registerClientTrackers(this.mc);
            }

            this.type.setValue(this.trackers.indexOf(TrackerRegistry.CLASS_TO_ID.get(this.morph.tracker.getClass())));
            this.trackerPanel.setDelegate((GuiBaseTracker) TrackerRegistry.CLIENT.get(this.morph.tracker.getClass()));

            if (this.trackerPanel.delegate != null)
            {
                this.trackerPanel.delegate.fill(this.morph.tracker);
            }
        }
    }
}
