package mchorse.blockbuster.client.render;

import net.minecraft.world.item.ItemDisplayContext;

public final class GunItemContextRouter
{
    private GunItemContextRouter()
    {}

    /** Which of the four gun render calls fire for a given context. */
    public static final class Decision
    {
        public final boolean hands;
        public final boolean zoomOverlay;
        public final boolean gun;
        public final boolean inventory;

        public Decision(boolean hands, boolean zoomOverlay, boolean gun, boolean inventory)
        {
            this.hands = hands;
            this.zoomOverlay = zoomOverlay;
            this.gun = gun;
            this.inventory = inventory;
        }

        @Override
        public boolean equals(Object obj)
        {
            if (!(obj instanceof Decision))
            {
                return false;
            }

            Decision d = (Decision) obj;

            return this.hands == d.hands && this.zoomOverlay == d.zoomOverlay && this.gun == d.gun && this.inventory == d.inventory;
        }

        @Override
        public int hashCode()
        {
            return (this.hands ? 1 : 0) | (this.zoomOverlay ? 2 : 0) | (this.gun ? 4 : 0) | (this.inventory ? 8 : 0);
        }

        @Override
        public String toString()
        {
            return "Decision{hands=" + this.hands + ", zoomOverlay=" + this.zoomOverlay + ", gun=" + this.gun + ", inventory=" + this.inventory + "}";
        }
    }

    /** True for the two first-person hand transforms. */
    public static boolean isFirstPerson(ItemDisplayContext mode)
    {
        return mode == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
            || mode == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
    }

    public static boolean isFirstPersonLike(ItemDisplayContext mode)
    {
        return mode != ItemDisplayContext.GUI
            && mode != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
            && mode != ItemDisplayContext.THIRD_PERSON_LEFT_HAND
            && mode != ItemDisplayContext.FIXED
            && mode != ItemDisplayContext.GROUND;
    }

    public static Decision route(ItemDisplayContext mode, boolean zooming, boolean hideHandsOnZoom, boolean useZoomOverlayMorph, boolean useInventoryMorph, boolean inventoryMorphPresent)
    {
        boolean firstPerson = isFirstPerson(mode);
        boolean hands = false;
        boolean zoomOverlay = false;
        boolean gun = false;
        boolean inventory = false;

        if (isFirstPersonLike(mode))
        {
            if (!(zooming && hideHandsOnZoom))
            {
                hands = true;
            }

            if (useZoomOverlayMorph && zooming)
            {
                zoomOverlay = true;
            }
        }

        /* Branch 2: any non-GUI mode renders the gun morph, except first-person
         * while hiding the hands on zoom (the gun hides with the hands). */
        if (mode != ItemDisplayContext.GUI)
        {
            if (zooming && hideHandsOnZoom)
            {
                if (!firstPerson)
                {
                    gun = true;
                }
            }
            else
            {
                gun = true;
            }
        }

        /* Branch 3: GUI renders the inventory morph (or the gun as fallback). */
        if (mode == ItemDisplayContext.GUI)
        {
            if (useInventoryMorph && inventoryMorphPresent)
            {
                inventory = true;
            }
            else
            {
                gun = true;
            }
        }

        return new Decision(hands, zoomOverlay, gun, inventory);
    }
}
