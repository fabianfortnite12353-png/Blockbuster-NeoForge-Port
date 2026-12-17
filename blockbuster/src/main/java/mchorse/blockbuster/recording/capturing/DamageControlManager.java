package mchorse.blockbuster.recording.capturing;

import java.util.HashMap;
import java.util.Map;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class DamageControlManager
{
    /**
     * Damage control objects
     */
    public Map<Object, DamageControl> damage = new HashMap<Object, DamageControl>();

    public void reset()
    {
        this.damage.clear();
    }

    /**
     * Start observing damage made to terrain
     */
    public void addDamageControl(Object object, LivingEntity player)
    {
        if (Blockbuster.damageControl.get())
        {
            int dist = Blockbuster.damageControlDistance.get();

            this.damage.put(object, new DamageControl(player, dist));
        }
    }

    /**
     * Restore made damage
     */
    public void restoreDamageControl(Object object, Level world)
    {
        DamageControl control = this.damage.remove(object);

        if (control != null)
        {
            control.apply(world);
        }
    }

    /**
     * Add an entity to track
     */
    public void addEntity(Entity entity)
    {
        for (DamageControl damage : this.damage.values())
        {
            damage.entities.add(entity);
        }
    }

    public void addBlock(BlockPos pos, BlockState oldState, Level worldIn)
    {
        for (DamageControl damage : CommonProxy.damage.damage.values())
        {
            damage.addBlock(pos.immutable(), oldState, worldIn);
        }
    }
}
