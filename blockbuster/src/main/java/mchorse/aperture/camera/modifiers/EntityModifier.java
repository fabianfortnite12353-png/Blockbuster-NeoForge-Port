package mchorse.aperture.camera.modifiers;

import mchorse.aperture.camera.data.Point;
import mchorse.aperture.camera.data.Position;
import mchorse.aperture.camera.values.ValuePoint;
import mchorse.mclib.config.values.ValueString;
import net.minecraft.world.entity.Entity;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public abstract class EntityModifier extends AbstractModifier
{
    public static Function<String, List<Entity>> clientEntityFinder;

    public static Supplier<Entity> clientPlayer = () -> null;

    public Position position = new Position(0, 0, 0, 0, 0);

    /**
     * Target entity
     */
    public List<Entity> entities;

    public final ValueString selector = new ValueString("selector", "");
    public final ValuePoint offset = new ValuePoint("offset", new Point(0, 0, 0));

    public EntityModifier()
    {
        super();

        this.register(this.selector);
        this.register(this.offset);
    }

    /**
     * Try finding entity based on entity selector or target's UUID
     */
    public void tryFindingEntity()
    {
        this.entities = null;

        String selector = this.selector.get();

        if (selector != null && !selector.isEmpty() && clientEntityFinder != null)
        {
            this.tryFindingEntityClient(selector);
        }
    }

    private void tryFindingEntityClient(String selector)
    {
        if (!selector.contains("@"))
        {
            selector = "@e[name=" + selector + "]";
        }

        try
        {
            this.entities = clientEntityFinder.apply(selector);

            if (this.entities != null && this.entities.isEmpty())
            {
                this.entities = null;
            }
        }
        catch (Exception e)
        {
            this.entities = null;
        }
    }

    /**
     * Check for dead entities
     */
    protected boolean checkForDead()
    {
        if (this.entities == null)
        {
            return true;
        }

        Iterator<Entity> it = this.entities.iterator();

        while (it.hasNext())
        {
            Entity entity = it.next();

            if (entity.isRemoved() || entity == clientPlayer.get())
            {
                it.remove();
            }
        }

        if (this.entities.isEmpty())
        {
            this.entities = null;
        }

        return this.entities == null;
    }
}
