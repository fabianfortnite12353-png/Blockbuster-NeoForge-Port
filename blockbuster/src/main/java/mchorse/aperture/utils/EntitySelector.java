package mchorse.aperture.utils;

import com.google.common.base.Splitter;
import mchorse.aperture.Aperture;
import mchorse.blockbuster.legacy.LegacyIdMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Team;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EntitySelector
{
    /** This matches the at-tokens introduced for command blocks, including their arguments, if any. */
    private static final Pattern TOKEN_PATTERN = Pattern.compile("^@([pare])(?:\\[([^ ]*)\\])?$");
    private static final Splitter COMMA_SPLITTER = Splitter.on(',').omitEmptyStrings();
    private static final Splitter EQUAL_SPLITTER = Splitter.on('=').limit(2);
    private static final Set<String> VALID_ARGUMENTS = new HashSet<String>();

    static
    {
        for (String argument : new String[] {"r", "rm", "l", "lm", "x", "y", "z", "dx", "dy", "dz", "rx", "rxm", "ry", "rym", "c", "m", "team", "name", "type", "tag"})
        {
            VALID_ARGUMENTS.add(argument);
        }
    }

    /**
     * Whether the given string represents a selector.
     */
    public static boolean isSelector(String selectorStr)
    {
        return TOKEN_PATTERN.matcher(selectorStr).matches();
    }

    /**
     * Match entities in the sender's world (client-side entry point).
     */
    public static <T extends Entity> List<T> matchEntities(Player sender, String token, Class<? extends T> targetClass) throws Exception
    {
        List<Entity> candidates = new ArrayList<Entity>();

        if (sender.level() instanceof ClientLevel world)
        {
            for (Entity entity : world.entitiesForRendering())
            {
                candidates.add(entity);
            }
        }

        return matchEntities(sender, sender.position(), candidates, token, targetClass);
    }

    /**
     * Matcher core over an explicit candidate list.
     */
    public static <T extends Entity> List<T> matchEntities(Entity sender, Vec3 senderPos, Iterable<Entity> candidates, String token, Class<? extends T> targetClass) throws Exception
    {
        Matcher matcher = TOKEN_PATTERN.matcher(token);

        if (!matcher.matches())
        {
            return Collections.<T>emptyList();
        }

        Map<String, String> map = getArgumentMap(matcher.group(2));

        if (!isEntityTypeValid(map))
        {
            return Collections.<T>emptyList();
        }

        String type = matcher.group(1);
        BlockPos blockpos = getBlockPosFromArguments(map, senderPos == null ? BlockPos.ZERO : BlockPos.containing(senderPos));
        Vec3 pos = getPosFromArguments(map, senderPos == null ? Vec3.ZERO : senderPos);

        List<Predicate<Entity>> predicates = new ArrayList<Predicate<Entity>>();

        predicates.addAll(getTypePredicates(map, type));
        predicates.addAll(getXpLevelPredicates(map));
        predicates.addAll(getGamemodePredicates(map));
        predicates.addAll(getTeamPredicates(map));
        predicates.addAll(getNamePredicates(map));
        predicates.addAll(getTagPredicates(map));
        predicates.addAll(getRadiusPredicates(map, pos));
        predicates.addAll(getRotationsPredicates(map));

        List<T> matched = filterResults(map, targetClass, predicates, type, candidates, blockpos);

        return getEntitiesFromPredicates(matched, map, sender, targetClass, type, pos);
    }

    public static ResourceLocation resolveEntityType(String id)
    {
        if (id == null)
        {
            return null;
        }

        ResourceLocation direct = ResourceLocation.tryParse(id);

        if (direct != null && BuiltInRegistries.ENTITY_TYPE.containsKey(direct))
        {
            return direct;
        }

        EntityType<?> type = LegacyIdMap.entityType(id).orElse(null);

        return type == null ? null : BuiltInRegistries.ENTITY_TYPE.getKey(type);
    }

    private static boolean isEntityTypeValid(Map<String, String> params)
    {
        String s = params.get("type");

        if (s == null)
        {
            return true;
        }

        String id = s.startsWith("!") ? s.substring(1) : s;

        if (resolveEntityType(id) != null)
        {
            return true;
        }

        Aperture.LOGGER.warn("Invalid entity type in selector: '" + id + "'");

        return false;
    }

    private static List<Predicate<Entity>> getTypePredicates(Map<String, String> params, String type)
    {
        String s = params.get("type");

        if (s == null || !type.equals("e") && !type.equals("r"))
        {
            if (!type.equals("e"))
            {
                return Collections.<Predicate<Entity>>singletonList(entity -> entity instanceof Player);
            }

            return Collections.<Predicate<Entity>>emptyList();
        }

        final boolean flag = s.startsWith("!");
        final ResourceLocation id = resolveEntityType(flag ? s.substring(1) : s);

        if (id == null)
        {
            return Collections.<Predicate<Entity>>singletonList(entity -> false);
        }

        return Collections.<Predicate<Entity>>singletonList(entity ->
            entity != null && BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).equals(id) != flag);
    }

    private static List<Predicate<Entity>> getXpLevelPredicates(Map<String, String> params)
    {
        List<Predicate<Entity>> list = new ArrayList<Predicate<Entity>>();
        final int i = getInt(params, "lm", -1);
        final int j = getInt(params, "l", -1);

        if (i > -1 || j > -1)
        {
            list.add(entity ->
            {
                if (!(entity instanceof Player))
                {
                    return false;
                }

                int level = ((Player) entity).experienceLevel;

                return (i <= -1 || level >= i) && (j <= -1 || level <= j);
            });
        }

        return list;
    }

    private static List<Predicate<Entity>> getGamemodePredicates(Map<String, String> params)
    {
        List<Predicate<Entity>> list = new ArrayList<Predicate<Entity>>();
        String s = params.get("m");

        if (s != null)
        {
            list.add(entity -> false);
        }

        return list;
    }

    private static List<Predicate<Entity>> getTeamPredicates(Map<String, String> params)
    {
        List<Predicate<Entity>> list = new ArrayList<Predicate<Entity>>();
        String s = params.get("team");
        final boolean flag = s != null && s.startsWith("!");

        if (flag)
        {
            s = s.substring(1);
        }

        if (s != null)
        {
            final String s_f = s;

            list.add(entity ->
            {
                if (!(entity instanceof LivingEntity))
                {
                    return false;
                }

                Team team = ((LivingEntity) entity).getTeam();
                String name = team == null ? "" : team.getName();

                return name.equals(s_f) != flag;
            });
        }

        return list;
    }

    private static List<Predicate<Entity>> getNamePredicates(Map<String, String> params)
    {
        List<Predicate<Entity>> list = new ArrayList<Predicate<Entity>>();
        String s = params.get("name");
        final boolean flag = s != null && s.startsWith("!");

        if (flag)
        {
            s = s.substring(1);
        }

        if (s != null)
        {
            final String s_f = s;

            list.add(entity -> entity != null && entity.getName().getString().equals(s_f) != flag);
        }

        return list;
    }

    private static List<Predicate<Entity>> getTagPredicates(Map<String, String> params)
    {
        List<Predicate<Entity>> list = new ArrayList<Predicate<Entity>>();
        String s = params.get("tag");
        final boolean flag = s != null && s.startsWith("!");

        if (flag)
        {
            s = s.substring(1);
        }

        if (s != null)
        {
            final String s_f = s;

            list.add(entity -> entity == null ? false : ("".equals(s_f) ? entity.getTags().isEmpty() != flag : entity.getTags().contains(s_f) != flag));
        }

        return list;
    }

    private static List<Predicate<Entity>> getRadiusPredicates(Map<String, String> params, final Vec3 pos)
    {
        double d0 = getInt(params, "rm", -1);
        double d1 = getInt(params, "r", -1);
        final boolean flag = d0 < -0.5D;
        final boolean flag1 = d1 < -0.5D;

        if (flag && flag1)
        {
            return Collections.<Predicate<Entity>>emptyList();
        }

        double d2 = Math.max(d0, 1.0E-4D);
        final double d3 = d2 * d2;
        double d4 = Math.max(d1, 1.0E-4D);
        final double d5 = d4 * d4;

        return Collections.<Predicate<Entity>>singletonList(entity ->
        {
            if (entity == null)
            {
                return false;
            }

            double d6 = pos.distanceToSqr(entity.getX(), entity.getY(), entity.getZ());

            return (flag || d6 >= d3) && (flag1 || d6 <= d5);
        });
    }

    private static List<Predicate<Entity>> getRotationsPredicates(Map<String, String> params)
    {
        List<Predicate<Entity>> list = new ArrayList<Predicate<Entity>>();

        if (params.containsKey("rym") || params.containsKey("ry"))
        {
            final int i = Mth.wrapDegrees(getInt(params, "rym", 0));
            final int j = Mth.wrapDegrees(getInt(params, "ry", 359));

            list.add(entity ->
            {
                if (entity == null)
                {
                    return false;
                }

                int yaw = Mth.wrapDegrees(Mth.floor(entity.getYRot()));

                return i > j ? yaw >= i || yaw <= j : yaw >= i && yaw <= j;
            });
        }

        if (params.containsKey("rxm") || params.containsKey("rx"))
        {
            final int k = Mth.wrapDegrees(getInt(params, "rxm", 0));
            final int l = Mth.wrapDegrees(getInt(params, "rx", 359));

            list.add(entity ->
            {
                if (entity == null)
                {
                    return false;
                }

                int pitch = Mth.wrapDegrees(Mth.floor(entity.getXRot()));

                return k > l ? pitch >= k || pitch <= l : pitch >= k && pitch <= l;
            });
        }

        return list;
    }

    private static <T extends Entity> List<T> filterResults(Map<String, String> params, Class<? extends T> entityClass, List<Predicate<Entity>> inputList, String type, Iterable<Entity> candidates, BlockPos position)
    {
        List<T> list = new ArrayList<T>();
        boolean playersOnly = !type.equals("e");
        int i = getInt(params, "dx", 0);
        int j = getInt(params, "dy", 0);
        int k = getInt(params, "dz", 0);
        int l = getInt(params, "r", -1);

        AABB aabb = null;

        if (params.containsKey("dx") || params.containsKey("dy") || params.containsKey("dz"))
        {
            aabb = getAABB(position, i, j, k);
        }
        else if (l >= 0)
        {
            aabb = new AABB(position.getX() - l, position.getY() - l, position.getZ() - l, position.getX() + l + 1, position.getY() + l + 1, position.getZ() + l + 1);
        }

        for (Entity entity : candidates)
        {
            if (entity == null || !entityClass.isAssignableFrom(entity.getClass()))
            {
                continue;
            }

            if (playersOnly && !(entity instanceof Player))
            {
                continue;
            }

            if (!entity.isAlive())
            {
                continue;
            }

            if (aabb != null && !aabb.intersects(entity.getBoundingBox()))
            {
                continue;
            }

            boolean matched = true;

            for (Predicate<Entity> predicate : inputList)
            {
                if (!predicate.test(entity))
                {
                    matched = false;

                    break;
                }
            }

            if (matched)
            {
                list.add(entityClass.cast(entity));
            }
        }

        return list;
    }

    private static <T extends Entity> List<T> getEntitiesFromPredicates(List<T> matchingEntities, Map<String, String> params, Entity sender, Class<? extends T> targetClass, String type, final Vec3 pos)
    {
        int i = getInt(params, "c", !type.equals("a") && !type.equals("e") ? 1 : 0);

        if (!type.equals("p") && !type.equals("a") && !type.equals("e"))
        {
            if (type.equals("r"))
            {
                Collections.shuffle(matchingEntities);
            }
        }
        else
        {
            Collections.sort(matchingEntities, new Comparator<Entity>()
            {
                @Override
                public int compare(Entity a, Entity b)
                {
                    return Double.compare(a.distanceToSqr(pos.x, pos.y, pos.z), b.distanceToSqr(pos.x, pos.y, pos.z));
                }
            });
        }

        if (sender != null && targetClass.isAssignableFrom(sender.getClass()) && i == 1 && matchingEntities.contains(sender) && !"r".equals(type))
        {
            matchingEntities = new ArrayList<T>(Collections.singletonList(targetClass.cast(sender)));
        }

        if (i != 0)
        {
            if (i < 0)
            {
                Collections.reverse(matchingEntities);
            }

            matchingEntities = matchingEntities.subList(0, Math.min(Math.abs(i), matchingEntities.size()));
        }

        return matchingEntities;
    }

    private static AABB getAABB(BlockPos pos, int x, int y, int z)
    {
        boolean flag = x < 0;
        boolean flag1 = y < 0;
        boolean flag2 = z < 0;
        int i = pos.getX() + (flag ? x : 0);
        int j = pos.getY() + (flag1 ? y : 0);
        int k = pos.getZ() + (flag2 ? z : 0);
        int l = pos.getX() + (flag ? 0 : x) + 1;
        int i1 = pos.getY() + (flag1 ? 0 : y) + 1;
        int j1 = pos.getZ() + (flag2 ? 0 : z) + 1;

        return new AABB(i, j, k, l, i1, j1);
    }

    private static BlockPos getBlockPosFromArguments(Map<String, String> params, BlockPos pos)
    {
        return new BlockPos(getInt(params, "x", pos.getX()), getInt(params, "y", pos.getY()), getInt(params, "z", pos.getZ()));
    }

    private static Vec3 getPosFromArguments(Map<String, String> params, Vec3 pos)
    {
        return new Vec3(getCoordinate(params, "x", pos.x, true), getCoordinate(params, "y", pos.y, false), getCoordinate(params, "z", pos.z, true));
    }

    private static double getCoordinate(Map<String, String> params, String key, double defaultD, boolean offset)
    {
        return params.containsKey(key) ? parseInt(params.get(key), Mth.floor(defaultD)) + (offset ? 0.5D : 0.0D) : defaultD;
    }

    private static int getInt(Map<String, String> params, String key, int defaultI)
    {
        return params.containsKey(key) ? parseInt(params.get(key), defaultI) : defaultI;
    }

    private static int parseInt(String value, int defaultI)
    {
        try
        {
            return Integer.parseInt(value);
        }
        catch (Exception e)
        {
            return defaultI;
        }
    }

    private static Map<String, String> getArgumentMap(String argumentString) throws Exception
    {
        Map<String, String> map = new HashMap<String, String>();

        if (argumentString == null)
        {
            return map;
        }

        for (String s : COMMA_SPLITTER.split(argumentString))
        {
            Iterator<String> iterator = EQUAL_SPLITTER.split(s).iterator();
            String s1 = iterator.next();

            if (!isValidArgument(s1))
            {
                throw new Exception("Invalid selector argument: '" + s + "'");
            }

            map.put(s1, iterator.hasNext() ? iterator.next() : "");
        }

        return map;
    }

    private static boolean isValidArgument(String argument)
    {
        return argument != null && (VALID_ARGUMENTS.contains(argument) || argument.length() > "score_".length() && argument.startsWith("score_"));
    }
}
