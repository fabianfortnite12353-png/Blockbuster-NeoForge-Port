package mchorse.blockbuster.legacy;

import mchorse.blockbuster.Blockbuster;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class LegacyParticleTypes
{
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    public static final Set<String> PLACEHOLDERS;

    private static final Map<String, ParticleType<?>> MAP = new LinkedHashMap<String, ParticleType<?>>();

    static
    {
        /* Simple (no-argument) particles */
        MAP.put("explode", ParticleTypes.POOF);
        MAP.put("largeexplode", ParticleTypes.EXPLOSION);
        MAP.put("hugeexplosion", ParticleTypes.EXPLOSION_EMITTER);
        MAP.put("fireworksSpark", ParticleTypes.FIREWORK);
        MAP.put("bubble", ParticleTypes.BUBBLE);
        MAP.put("splash", ParticleTypes.SPLASH);
        MAP.put("wake", ParticleTypes.FISHING);
        MAP.put("suspended", ParticleTypes.UNDERWATER);
        MAP.put("depthsuspend", ParticleTypes.UNDERWATER);
        MAP.put("crit", ParticleTypes.CRIT);
        MAP.put("magicCrit", ParticleTypes.ENCHANTED_HIT);
        MAP.put("smoke", ParticleTypes.SMOKE);
        MAP.put("largesmoke", ParticleTypes.LARGE_SMOKE);
        MAP.put("spell", ParticleTypes.EFFECT);
        MAP.put("instantSpell", ParticleTypes.INSTANT_EFFECT);
        MAP.put("mobSpell", ParticleTypes.ENTITY_EFFECT);
        MAP.put("mobSpellAmbient", ParticleTypes.ENTITY_EFFECT);
        MAP.put("witchMagic", ParticleTypes.WITCH);
        MAP.put("dripWater", ParticleTypes.DRIPPING_WATER);
        MAP.put("dripLava", ParticleTypes.DRIPPING_LAVA);
        MAP.put("angryVillager", ParticleTypes.ANGRY_VILLAGER);
        MAP.put("happyVillager", ParticleTypes.HAPPY_VILLAGER);
        MAP.put("townaura", ParticleTypes.MYCELIUM);
        MAP.put("note", ParticleTypes.NOTE);
        MAP.put("portal", ParticleTypes.PORTAL);
        MAP.put("enchantmenttable", ParticleTypes.ENCHANT);
        MAP.put("flame", ParticleTypes.FLAME);
        MAP.put("lava", ParticleTypes.LAVA);
        MAP.put("cloud", ParticleTypes.CLOUD);
        MAP.put("snowballpoof", ParticleTypes.ITEM_SNOWBALL);
        MAP.put("slime", ParticleTypes.ITEM_SLIME);
        MAP.put("heart", ParticleTypes.HEART);
        MAP.put("droplet", ParticleTypes.RAIN);
        MAP.put("mobappearance", ParticleTypes.ELDER_GUARDIAN);
        MAP.put("dragonbreath", ParticleTypes.DRAGON_BREATH);
        MAP.put("endRod", ParticleTypes.END_ROD);
        MAP.put("damageIndicator", ParticleTypes.DAMAGE_INDICATOR);
        MAP.put("sweepAttack", ParticleTypes.SWEEP_ATTACK);
        MAP.put("totem", ParticleTypes.TOTEM_OF_UNDYING);
        MAP.put("spit", ParticleTypes.SPIT);

        MAP.put("reddust", ParticleTypes.DUST);
        MAP.put("iconcrack", ParticleTypes.ITEM);
        MAP.put("blockcrack", ParticleTypes.BLOCK);
        MAP.put("blockdust", ParticleTypes.BLOCK);
        MAP.put("fallingdust", ParticleTypes.FALLING_DUST);

        Set<String> placeholders = new LinkedHashSet<String>();

        /* Removed in the 1.13 flattening; intentionally emit nothing */
        placeholders.add("footstep");
        placeholders.add("snowshovel");
        placeholders.add("barrier");
        placeholders.add("take");

        PLACEHOLDERS = Collections.unmodifiableSet(placeholders);
    }

    private LegacyParticleTypes()
    {}

    public static Set<String> legacyNames()
    {
        return Collections.unmodifiableSet(MAP.keySet());
    }

    public static ParticleType<?> type(String legacyName)
    {
        return MAP.get(legacyName);
    }

    public static ParticleOptions create(String legacyName, int[] args)
    {
        if (legacyName == null || PLACEHOLDERS.contains(legacyName))
        {
            return null;
        }

        ParticleType<?> type = MAP.get(legacyName);

        if (type == null)
        {
            warn(legacyName);

            return null;
        }

        if (type == ParticleTypes.ITEM)
        {
            int id = args != null && args.length > 0 ? args[0] : 1;
            int meta = args != null && args.length > 1 ? args[1] : 0;
            Item item = LegacyIdMap.item(id, meta);

            return new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(item));
        }

        if (type == ParticleTypes.BLOCK || type == ParticleTypes.FALLING_DUST)
        {
            int stateId = args != null && args.length > 0 ? args[0] : 0;
            BlockState state = LegacyIdMap.blockState(stateId & 4095, stateId >>> 12);

            @SuppressWarnings("unchecked")
            ParticleType<BlockParticleOption> blockType = (ParticleType<BlockParticleOption>) type;

            return new BlockParticleOption(blockType, state);
        }

        if (type == ParticleTypes.DUST)
        {
            return new DustParticleOptions(DustParticleOptions.REDSTONE_PARTICLE_COLOR, 1.0F);
        }

        return (ParticleOptions) type;
    }

    private static void warn(String legacyName)
    {
        if (WARNED.add(legacyName))
        {
            Blockbuster.LOGGER.warn("No modern particle mapping for legacy particle name '{}'; skipping emission", legacyName);
        }
    }
}
