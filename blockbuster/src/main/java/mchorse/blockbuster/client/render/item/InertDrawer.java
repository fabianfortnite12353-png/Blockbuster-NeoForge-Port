package mchorse.blockbuster.client.render.item;

import mchorse.blockbuster.Blockbuster;

public final class InertDrawer implements ItemStackDrawer
{
    public static final InertDrawer INSTANCE = new InertDrawer();

    private boolean warned;

    private InertDrawer()
    {}

    @Override
    public void draw(ItemRenderContext context)
    {
        if (!this.warned)
        {
            this.warned = true;

            Blockbuster.LOGGER.debug("Blockbuster item render seam is inert (morph/gun render lands in S8/S17); item renders empty for now.");
        }
    }
}
