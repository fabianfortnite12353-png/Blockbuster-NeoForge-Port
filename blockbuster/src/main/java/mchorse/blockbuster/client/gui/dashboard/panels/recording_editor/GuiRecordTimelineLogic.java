package mchorse.blockbuster.client.gui.dashboard.panels.recording_editor;

import mchorse.blockbuster.network.server.recording.actions.ServerHandlerActionsChange;
import mchorse.blockbuster.recording.actions.Action;
import mchorse.blockbuster.recording.actions.ActionRegistry;
import mchorse.blockbuster.recording.actions.MorphAction;
import mchorse.blockbuster.recording.data.Record;
import mchorse.blockbuster_pack.morphs.SequencerMorph;
import mchorse.mclib.utils.ICopy;
import mchorse.mclib.utils.MathUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.utils.Animation;
import mchorse.metamorph.api.morphs.utils.IAnimationProvider;
import mchorse.metamorph.bodypart.BodyPart;
import mchorse.metamorph.bodypart.BodyPartManager;
import mchorse.metamorph.bodypart.IBodyPartProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

public class GuiRecordTimelineLogic
{
    public Record record;

    public Action current;

    public final List<List<Action>> selection = new ArrayList<>();

    /**
     * The tick where the selection begins.
     */
    public int fromTick = -1;

    public Selection currentTick = new Selection(-1, -1);

    public CompoundTag buffer;

    public Runnable saveHook;

    public Consumer<Action> selectHook;

    public Runnable verticalHook;

    public GuiRecordTimelineLogic()
    {}

    public GuiRecordTimelineLogic(Record record)
    {
        this.record = record;
    }

    /* ===================================================================== *
     *  Selection model
     * ===================================================================== */

    public boolean isFrameEmpty(List<Action> frame)
    {
        boolean empty = true;

        if (frame != null && !frame.isEmpty())
        {
            for (int a = 0; a < frame.size(); a++)
            {
                if (frame.get(a) != null)
                {
                    empty = false;
                }
            }
        }

        return empty;
    }

    public int trimSelectionBeginning(List<List<Action>> selection)
    {
        int shift = 0;

        for (int start = 0; start < selection.size(); start++)
        {
            if (this.isFrameEmpty(selection.get(start)))
            {
                selection.remove(start);

                start--;
                shift++;
            }
            else
            {
                break;
            }
        }

        return shift;
    }

    public int trimSelectionEnd(List<List<Action>> selection)
    {
        int shift = 0;

        for (int end = selection.size() - 1; end >= 0; end--)
        {
            if (this.isFrameEmpty(selection.get(end)))
            {
                selection.remove(end);

                shift++;
            }
            else
            {
                break;
            }
        }

        return shift;
    }

    public void selectTick(int tick)
    {
        int t = tick - this.fromTick;
        int start = (tick < this.fromTick) ? 0 : ((t >= this.selection.size()) ? this.selection.size() : 0);
        int end = (tick < this.fromTick) ? this.fromTick - tick : ((t >= this.selection.size()) ? t + 1 : 0);

        for (int i = start; i < end; i++)
        {
            this.selection.add(i, null);
        }

        if (tick < this.fromTick)
        {
            this.fromTick = tick;
        }
    }

    public void sortToOriginal(List<List<Action>> actions)
    {
        for (int tick = 0; tick < actions.size(); tick++)
        {
            if (actions.get(tick) != null && !actions.get(tick).isEmpty())
            {
                List<Action> frameList = new ArrayList<>();
                boolean added = false;

                for (int a = 0; a < actions.get(tick).size(); a++)
                {
                    int newIndex = this.record.getActionIndex(this.fromTick + tick, actions.get(tick).get(a));

                    if (newIndex != -1)
                    {
                        if (newIndex >= frameList.size())
                        {
                            frameList.addAll(Arrays.asList(new Action[newIndex - frameList.size() + 1]));
                        }

                        frameList.set(newIndex, actions.get(tick).get(a));

                        if (!added)
                        {
                            added = actions.get(tick).get(a) != null;
                        }
                    }
                }

                if (added)
                {
                    this.removeNulls(frameList);
                    actions.set(tick, frameList);
                }
            }
        }
    }

    private void removeNulls(List<Action> frame)
    {
        for (int s = 0, e = frame.size() - 1; s < frame.size() && e >= 0; s++, e--)
        {
            if (frame.get(e) == null)
            {
                frame.remove(e);
                e--;
            }

            if (frame.get(s) == null)
            {
                frame.remove(s);
                s--;
                e--;
            }

            if (s >= e) break;
        }
    }

    public boolean isActive()
    {
        return !(this.selection.isEmpty() || (this.selection.size() == 1 && this.isFrameEmpty(this.selection.get(0))));
    }

    public boolean isInSelection(int tick, int index)
    {
        if (tick < this.fromTick || this.selection.isEmpty() || this.fromTick == -1)
        {
            return false;
        }

        Action action = this.record.getAction(tick, index);
        int t = tick - this.fromTick;

        if (action == null || t >= this.selection.size())
        {
            return false;
        }

        return this.selection.get(t) != null ? this.selection.get(t).contains(action) : false;
    }

    public boolean isActionInSelection(Action action)
    {
        return this.selection.stream().anyMatch((frame) ->
        {
            if (frame != null && !frame.isEmpty())
            {
                return frame.stream().anyMatch((actionTest) -> actionTest == action);
            }

            return false;
        });
    }

    public void addToSelection(int tick, List<List<Action>> actions)
    {
        if (actions.isEmpty() || this.record.actions.size() <= tick || tick < 0)
        {
            return;
        }

        this.selectTick(tick);
        this.selectTick(tick + actions.size() - 1);

        int start = tick - this.fromTick;

        for (int i = start, c = 0; i < this.selection.size() && c < actions.size(); i++, c++)
        {
            if (this.selection.get(i) == null && actions.get(c) != null)
            {
                this.selection.set(i, new ArrayList<>(actions.get(c)));
            }
            else if (this.selection.get(i) != null && actions.get(c) != null)
            {
                this.selection.get(i).removeAll(actions.get(c));

                this.selection.get(i).addAll(actions.get(c));
            }
        }
    }

    public void removeFromSelection(int tick, int index)
    {
        if (tick < this.fromTick)
        {
            return;
        }

        int t = tick - this.fromTick;

        Action remove = this.record.getAction(tick, index);

        if (remove == null || t >= this.selection.size())
        {
            return;
        }

        if (this.selection.get(t) != null)
        {
            this.selection.get(t).remove(remove);
        }

        if (t == this.selection.size() - 1)
        {
            this.trimSelectionEnd(this.selection);
        }
        else if (t == 0)
        {
            this.fromTick += this.trimSelectionBeginning(this.selection);
        }
        else if (this.selection.get(t).isEmpty())
        {
            this.selection.set(t, null);
        }

        if (this.current == remove)
        {
            this.selectCurrentSaveOld(-1, -1);
        }
    }

    public void deselect()
    {
        this.selection.clear();
        this.selectCurrentSaveOld(this.currentTick.getTick(), -1);
    }

    public void selectAll()
    {
        this.selection.clear();
        this.addToSelection(0, this.record.getActions(0, this.record.actions.size() - 1));
        this.selectCurrentSaveOld(this.currentTick.getTick(), this.currentTick.getIndex());
    }

    public void selectCurrent(int tick, int index)
    {
        Action selected = this.record.getAction(tick, index);

        if (selected != null)
        {
            if (this.fromTick == -1 || this.selection.isEmpty())
            {
                this.selection.clear();

                this.fromTick = tick;
                this.selection.add(null);
            }
            else
            {
                this.selectTick(tick);
            }

            int t = tick - this.fromTick;

            if (this.selection.get(t) != null)
            {
                if (!this.selection.get(t).contains(selected))
                {
                    this.selection.get(t).add(selected);
                }
            }
            else
            {
                this.selection.set(t, new ArrayList<>(Arrays.asList(selected)));
            }
        }
        else if (this.fromTick == -1 || this.selection.isEmpty())
        {
            this.selection.clear();

            this.fromTick = tick;
            this.selection.add(null);
        }

        this.current = selected;
        this.currentTick.set(tick, index);

        if (this.selectHook != null)
        {
            this.selectHook.accept(this.current);
        }
    }

    public void selectCurrentSaveOld(int tick, int index)
    {
        this.saveAction();

        this.selectCurrent(tick, index);
    }

    public void saveAction()
    {
        if (this.saveHook != null)
        {
            this.saveHook.run();
        }
    }

    public void reset()
    {
        if (this.record != null)
        {
            this.selection.clear();
            this.selectCurrent(MathUtils.clamp(this.fromTick, 0, this.record.actions.size() - 1), -1);
        }
    }

    public int verticalSize()
    {
        int max = 0;

        if (this.record != null)
        {
            for (List<Action> actions : this.record.actions)
            {
                if (actions != null && actions.size() > max)
                {
                    max = actions.size();
                }
            }

            max += 1;
        }

        return max;
    }

    public void addActions(int tick, int index, List<List<Action>> actions)
    {
        if (index < 0)
        {
            ServerHandlerActionsChange.addActions(actions, this.record, tick);
        }
        else
        {
            ServerHandlerActionsChange.addActions(actions, this.record, tick, index);
        }

        this.recalculateVertical();
    }

    public void recalculateVertical()
    {
        if (this.verticalHook != null)
        {
            this.verticalHook.run();
        }
    }

    public void removeActions()
    {
        if (this.fromTick == -1 || this.selection.isEmpty())
        {
            return;
        }

        List<List<Action>> selectionCopy = new ArrayList<>(this.selection);

        int startShift = this.trimSelectionBeginning(selectionCopy);
        this.trimSelectionEnd(selectionCopy);

        if (selectionCopy.isEmpty())
        {
            return;
        }

        int from = this.fromTick + startShift;

        List<List<Boolean>> deletionMask = this.record.getActionsMask(from, selectionCopy);

        this.saveAction();
        ServerHandlerActionsChange.deleteActions(this.record, from, deletionMask);

        /* deselect without saving previous action */
        this.selection.clear();
        this.selectCurrent(this.currentTick.getTick(), -1);

        this.recalculateVertical();
    }

    public void cutActions()
    {
        if (this.fromTick == -1 || this.selection.isEmpty())
        {
            return;
        }

        this.copyActions();
        this.removeActions();
    }

    public void pasteActions()
    {
        if (this.buffer == null || !this.buffer.contains("Actions") || this.currentTick.getTick() == -1)
        {
            return;
        }

        List<List<Action>> copied = this.parsePaste(this.buffer);

        if (copied.isEmpty())
        {
            return;
        }

        this.saveAction();

        if (this.currentTick.getIndex() < 0 || this.current == null)
        {
            this.addActions(this.currentTick.getTick(), -1, copied);
        }
        else
        {
            this.addActions(this.currentTick.getTick(), this.currentTick.getIndex(), copied);
        }

        this.selection.clear();
        this.selection.addAll(copied);
        this.selectCurrent(this.currentTick.getTick(), -1);
    }

    public void createAction(String str)
    {
        if (!ActionRegistry.NAME_TO_CLASS.containsKey(str)
            || this.currentTick.getTick() < 0 || this.currentTick.getTick() >= this.record.actions.size())
        {
            return;
        }

        try
        {
            Action action = ActionRegistry.fromName(str);
            int tick = this.currentTick.getTick();
            int index = this.currentTick.getIndex();

            List<List<Action>> insert = new ArrayList<>();
            insert.add(new ArrayList<>(Arrays.asList(action)));

            this.addActions(tick, index, insert);
            this.selection.clear();
            this.selectCurrentSaveOld(tick, this.record.getActionIndex(tick, action));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public void dupeActions()
    {
        if (this.fromTick < 0 || this.selection.isEmpty())
        {
            return;
        }

        int tick = this.fromTick;
        int index = this.currentTick.getIndex() == -1 ? 0 : (this.currentTick.getIndex() == -2 ? -1 : this.currentTick.getIndex());

        List<List<Action>> selectionCopy = new ArrayList<>(this.selection);

        if (selectionCopy.isEmpty())
        {
            return;
        }

        this.sortToOriginal(selectionCopy);
        int start = this.trimSelectionBeginning(selectionCopy);
        this.trimSelectionEnd(selectionCopy);

        Action newCurrent = this.cloneSelectionInPlace(selectionCopy);

        tick += start;

        this.addActions(tick, index, selectionCopy);

        this.selection.clear();
        this.addToSelection(tick, selectionCopy);
        this.selectCurrentSaveOld(this.currentTick.getTick(), this.record.getActionIndex(this.currentTick.getTick(), newCurrent));
    }

    public Action cloneSelectionInPlace(List<List<Action>> selectionCopy)
    {
        Action newCurrent = null;

        for (int t = 0; t < selectionCopy.size(); t++)
        {
            if (selectionCopy.get(t) != null && !selectionCopy.get(t).isEmpty())
            {
                for (int a = 0; a < selectionCopy.get(t).size(); a++)
                {
                    if (selectionCopy.get(t).get(a) == null) continue;

                    try
                    {
                        Action newAction = ActionRegistry.fromType(ActionRegistry.getType(selectionCopy.get(t).get(a)));
                        CompoundTag tag = new CompoundTag();

                        selectionCopy.get(t).get(a).toNBT(tag);
                        newAction.fromNBT(tag);

                        if (selectionCopy.get(t).get(a) == this.current)
                        {
                            newCurrent = newAction;
                        }

                        selectionCopy.get(t).set(a, newAction);
                    }
                    catch (Exception e)
                    {}
                }
            }
        }

        return newCurrent;
    }

    public void moveSelectionTo(int tick, int index, int lastClickedTick)
    {
        /* beyond start */
        if (tick == -1)
        {
            tick = 0;
        }
        /* beyond end */
        else if (tick == -2)
        {
            tick = this.record.actions.size() - this.selection.size();
        }
        else
        {
            tick = tick + this.fromTick - lastClickedTick;
        }

        if (index == -1)
        {
            index = 0;
        }
        else if (index == -2)
        {
            index = this.record.actions.get(tick) == null ? 0 : this.record.actions.get(tick).size() - 1;
        }

        List<List<Action>> selectionCopy = new ArrayList<>(this.selection);

        this.sortToOriginal(selectionCopy);

        int start = this.trimSelectionBeginning(selectionCopy);
        this.trimSelectionEnd(selectionCopy);

        if (selectionCopy.isEmpty())
        {
            return;
        }

        Action current = this.current;
        int dT = this.currentTick.getTick() - this.fromTick;
        this.removeActions();
        this.selection.clear();
        this.selection.addAll(selectionCopy);

        tick += start;

        /* move it back if outside of range */
        if (tick < 0)
        {
            tick = 0;
        }
        else if (tick + this.selection.size() - 1 >= this.record.actions.size())
        {
            tick -= tick + this.selection.size() - 1 - this.record.actions.size() + 1;
        }

        this.fromTick = tick;
        this.currentTick.set(tick + dT - start, this.currentTick.getIndex());

        this.addActions(tick, index, selectionCopy);
        this.selectCurrent(this.currentTick.getTick(), this.record.getActionIndex(this.currentTick.getTick(), current));
    }

    /* ===================================================================== *
     *  Morph action animation length (duration bars / time handles)
     * ===================================================================== */

    public static int getAnimationLength(AbstractMorph morph)
    {
        if (morph instanceof IAnimationProvider)
        {
            Animation animation = ((IAnimationProvider) morph).getAnimation();

            if (animation.animates)
            {
                return animation.duration;
            }
        }
        else if (morph instanceof SequencerMorph)
        {
            SequencerMorph sequencerMorph = (SequencerMorph) morph;

            return sequencerMorph.ignoreAnimationLengthUI ? 0 : (int) sequencerMorph.getDuration();
        }

        return 0;
    }

    public static AbstractMorph getMaxAnimationLengthMorph(AbstractMorph morph)
    {
        int ticks = getAnimationLength(morph);

        if (morph instanceof IBodyPartProvider)
        {
            BodyPartManager manager = ((IBodyPartProvider) morph).getBodyPart();

            for (BodyPart part : manager.parts)
            {
                if (!part.morph.isEmpty() && part.limb != null && !part.limb.isEmpty())
                {
                    AbstractMorph morph0 = getMaxAnimationLengthMorph(part.morph.get());
                    int ticks0 = getAnimationLength(morph0);

                    if (ticks0 > ticks)
                    {
                        ticks = ticks0;
                        morph = morph0;
                    }
                }
            }
        }

        return morph;
    }

    public static void addAnimationDuration(AbstractMorph morph, int delta)
    {
        if (morph instanceof IAnimationProvider)
        {
            Animation animation = ((IAnimationProvider) morph).getAnimation();

            if (animation.animates)
            {
                animation.duration = Math.max(0, animation.duration + delta);
            }
        }

        if (morph instanceof IBodyPartProvider)
        {
            BodyPartManager manager = ((IBodyPartProvider) morph).getBodyPart();

            for (BodyPart part : manager.parts)
            {
                if (!part.morph.isEmpty() && part.limb != null && !part.limb.isEmpty())
                {
                    addAnimationDuration(part.morph.get(), delta);
                }
            }
        }
    }

    public List<int[]> getMorphActionHandlesRange(int fromTick, int toTick, int fromIndex, int toIndex)
    {
        if (fromTick < 0 || toTick < 0 || fromIndex < 0 || toIndex < 0)
        {
            return new ArrayList<>();
        }

        int tick0 = Math.min(fromTick, toTick);
        int tick1 = Math.min(Math.max(fromTick, toTick), this.record.actions.size() - 1);
        int index0 = Math.min(fromIndex, toIndex);
        int index1 = Math.max(fromIndex, toIndex);
        List<int[]> tickHandles = new ArrayList<>();

        for (int t = tick1; t >= 0; t--)
        {
            List<Action> actions = this.record.actions.get(t);

            if (actions == null || actions.isEmpty()) continue;

            for (int i = index0; i < actions.size() && i <= index1; i++)
            {
                if (!(actions.get(i) instanceof MorphAction)) continue;

                int ticks = getAnimationLength(getMaxAnimationLengthMorph(((MorphAction) actions.get(i)).morph));

                if (ticks <= 1) continue;
                int animationEndTick = t + ticks - 1;

                if (animationEndTick >= tick0 && animationEndTick <= tick1)
                {
                    tickHandles.add(new int[]{t, i});
                }
            }
        }

        return tickHandles;
    }

    public void applyTimeHandleDelta(Collection<MorphAction> handles, int diff, boolean alt)
    {
        if (diff == 0)
        {
            return;
        }

        for (MorphAction action : handles)
        {
            if (action.morph == null) continue;

            /* only change the animation length of the morph with maximum
             * duration, as this is what renders slider */
            if (alt)
            {
                AbstractMorph morph = getMaxAnimationLengthMorph(action.morph);

                if (morph instanceof IAnimationProvider)
                {
                    Animation animation = ((IAnimationProvider) morph).getAnimation();

                    if (animation.animates)
                    {
                        animation.duration = Math.max(0, animation.duration + diff);
                    }
                }
            }
            else
            {
                /* add the diff onto every morph, even bodyparts etc. */
                addAnimationDuration(action.morph, diff);
            }

            int[] found = this.record.findAction(action);
            ServerHandlerActionsChange.editAction(action, this.record, found[0], found[1]);
        }
    }

    /* ===================================================================== *
     *  Clipboard codec
     * ===================================================================== */

    public CompoundTag copyActions()
    {
        if (this.fromTick == -1 || this.selection.isEmpty())
        {
            return null;
        }

        List<List<Action>> selectionCopy = new ArrayList<>(this.selection);

        this.sortToOriginal(selectionCopy);

        this.trimSelectionBeginning(selectionCopy);
        this.trimSelectionEnd(selectionCopy);

        if (selectionCopy.isEmpty())
        {
            return null;
        }

        ListTag list = new ListTag();

        for (List<Action> frame : selectionCopy)
        {
            ListTag frameNBT = new ListTag();

            if (frame != null)
            {
                for (Action action : frame)
                {
                    if (action == null) continue;

                    CompoundTag actionNBT = new CompoundTag();

                    actionNBT.putString("ActionType", ActionRegistry.NAME_TO_CLASS.inverse().get(action.getClass()));
                    action.toNBT(actionNBT);
                    frameNBT.add(actionNBT);
                }
            }

            list.add(frameNBT);
        }

        this.buffer = new CompoundTag();
        this.buffer.put("Actions", list);

        return this.buffer;
    }

    public List<List<Action>> parsePaste(CompoundTag buffer)
    {
        List<List<Action>> copied = new ArrayList<>();

        if (buffer == null || !buffer.contains("Actions"))
        {
            return copied;
        }

        Tag actions = buffer.get("Actions");

        if (actions instanceof ListTag)
        {
            ListTag nbtList = (ListTag) actions;

            for (int i = 0; i < nbtList.size(); i++)
            {
                Tag element = nbtList.get(i);

                if (!(element instanceof ListTag))
                {
                    copied.add(null);

                    continue;
                }

                List<Action> frame = null;

                ListTag frameNBT = (ListTag) element;

                for (int a = 0; a < frameNBT.size(); a++)
                {
                    Tag entry = frameNBT.get(a);

                    if (entry instanceof CompoundTag)
                    {
                        CompoundTag actionNBT = (CompoundTag) entry;

                        if (actionNBT.contains("ActionType"))
                        {
                            try
                            {
                                Action action = ActionRegistry.fromName(actionNBT.getString("ActionType"));

                                action.fromNBT(actionNBT);

                                if (frame == null)
                                {
                                    frame = new ArrayList<>();
                                }

                                frame.add(action);
                            }
                            catch (Exception e)
                            { }
                        }
                    }
                }

                copied.add(frame);
            }
        }

        this.trimSelectionBeginning(copied);
        this.trimSelectionEnd(copied);

        return copied;
    }

    /* ===================================================================== *
     *  Cursor tuple
     * ===================================================================== */

    public static class Selection implements ICopy<Selection>
    {
        private int tick;
        private int index;

        public Selection(int tick, int index)
        {
            this.set(tick, index);
        }

        public void set(int tick, int index)
        {
            this.tick = tick;
            this.index = index;
        }

        public int getTick()
        {
            return this.tick;
        }

        public int getIndex()
        {
            return this.index;
        }

        @Override
        public Selection copy()
        {
            return new Selection(this.tick, this.index);
        }
    }
}
