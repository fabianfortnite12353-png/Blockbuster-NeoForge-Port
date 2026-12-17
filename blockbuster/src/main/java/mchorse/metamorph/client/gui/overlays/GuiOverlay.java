package mchorse.metamorph.client.gui.overlays;

import mchorse.metamorph.api.morphs.AbstractMorph;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GuiOverlay
{
    /**
     * List of acquired morphs currently animating.
     */
    public List<AcquiredMorph> morphs = new ArrayList<AcquiredMorph>();

    public final int cap = 60;

    public void add(AbstractMorph acquired)
    {
        for (AcquiredMorph morph : this.morphs)
        {
            if (morph.timer > this.cap)
            {
                morph.timer = this.cap;
            }
        }

        this.morphs.add(new AcquiredMorph(acquired));
    }

    public void tick()
    {
        Iterator<AcquiredMorph> iterator = this.morphs.iterator();

        while (iterator.hasNext())
        {
            AcquiredMorph morph = iterator.next();

            morph.timer--;

            if (morph.timer <= 0)
            {
                iterator.remove();
            }
        }
    }

    /**
     * Whether the toast with the given timer is in its fade-out phase.
     */
    public boolean disappearing(int timer)
    {
        return timer <= this.cap;
    }

    public int alpha(int timer)
    {
        return 255 * timer / this.cap;
    }

    public float renderAlpha(int timer)
    {
        return (float) this.alpha(timer) / 255F;
    }

    public int y(int timer, int height)
    {
        boolean disappear = this.disappearing(timer);
        int progress = this.cap - timer;

        return height - 10 + (disappear ? (int) (40 * (float) progress / this.cap) : 0);
    }

    public int color(int timer)
    {
        return this.disappearing(timer) ? 0x00ffffff + (this.alpha(timer) << 24) : 0xffffffff;
    }

    public static class AcquiredMorph
    {
        public AbstractMorph morph;
        public int timer = 240;

        public AcquiredMorph(AbstractMorph morph)
        {
            this.morph = morph;
        }
    }
}
