package squidsword.oad2.research;

import net.minecraft.util.StringRepresentable;
import java.util.HashMap;
import java.util.HashSet;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import squidsword.oad2.Oad2Tier;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import squidsword.oad2.config.Oad2Config;

public record ResearchData(Set<Oad2Tier> discovered, Map<Oad2Tier, Map<ResearchUpgrade, Integer>> levels, Map<Oad2Tier, Integer> mined, Map<Oad2Tier, Integer> consumed, int consumedDiamond, Set<String> seen) {

    public static final ResearchData EMPTY = new ResearchData(Set.of(), Map.of(), Map.of(), Map.of(), 0, Set.of());
    public static final MapCodec<ResearchData> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.listOf().<Set<Oad2Tier>>xmap(names -> Set.copyOf(lenientKeys(Oad2Tier.CODEC, names)),
                    tiers -> tiers.stream().map(Oad2Tier::getSerializedName).toList()).optionalFieldOf("discovered", Set.of()).forGetter(ResearchData::discovered),
            lenientMap(Oad2Tier.CODEC, lenientMap(ResearchUpgrade.CODEC, Codec.INT)).optionalFieldOf("levels", Map.of()).forGetter(ResearchData::levels),
            lenientMap(Oad2Tier.CODEC, Codec.INT).optionalFieldOf("mined", Map.of()).forGetter(ResearchData::mined),
            lenientMap(Oad2Tier.CODEC, Codec.INT).optionalFieldOf("consumed", Map.of()).forGetter(ResearchData::consumed),
            Codec.INT.optionalFieldOf("consumed_diamond", 0).forGetter(ResearchData::consumedDiamond),
            Codec.STRING.listOf().<Set<String>>xmap(Set::copyOf, seen -> seen.stream().sorted().toList()).optionalFieldOf("seen", Set.of()).forGetter(ResearchData::seen)
    ).apply(instance, ResearchData::new));
    public static final Codec<ResearchData> CODEC = MAP_CODEC.codec();
    public static final StreamCodec<RegistryFriendlyByteBuf, ResearchData> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);

    /** Keys named by an upgrade or tier that no longer exists are dropped, so removing one doesn't wipe a player's research. */
    private static <K extends StringRepresentable, V> Codec<Map<K, V>> lenientMap(Codec<K> keys, Codec<V> values) {
        return Codec.unboundedMap(Codec.STRING, values).xmap(raw -> {
            Map<K, V> known = new HashMap<>();
            raw.forEach((name, value) -> keys.parse(JavaOps.INSTANCE, name).result().ifPresent(key -> known.put(key, value)));
            return Map.copyOf(known);
        }, map -> {
            Map<String, V> named = new HashMap<>();
            map.forEach((key, value) -> named.put(key.getSerializedName(), value));
            return named;
        });
    }

    private static <K> List<K> lenientKeys(Codec<K> keys, List<String> names) {
        return names.stream().flatMap(name -> keys.parse(JavaOps.INSTANCE, name).result().stream()).toList();
    }

    /** Any tier discovered or upgrade researched. */
    public boolean hasProgress() {
        return !discovered.isEmpty() || levels.values().stream().anyMatch(tier -> tier.values().stream().anyMatch(level -> level > 0));
    }

    public boolean isDiscovered(Oad2Tier tier) {
        return discovered.contains(tier);
    }

    /** Saved levels stay as they are, but a disabled upgrade reads as unresearched and a shortened one as maxed. */
    public int level(Oad2Tier tier, ResearchUpgrade upgrade) {
        return upgrade.enabled() ? Math.min(upgrade.maxLevel(), levels.getOrDefault(tier, Map.of()).getOrDefault(upgrade, 0)) : 0;
    }

    public ResearchData discover(Oad2Tier tier) {
        Set<Oad2Tier> updated = discovered.isEmpty() ? EnumSet.noneOf(Oad2Tier.class) : EnumSet.copyOf(discovered);
        updated.add(tier);
        return new ResearchData(Set.copyOf(updated), levels, mined, consumed, consumedDiamond, seen);
    }

    public ResearchData upgrade(Oad2Tier tier, ResearchUpgrade upgrade) {
        Map<Oad2Tier, Map<ResearchUpgrade, Integer>> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(levels);
        Map<ResearchUpgrade, Integer> tierLevels = new EnumMap<>(ResearchUpgrade.class);
        tierLevels.putAll(levels.getOrDefault(tier, Map.of()));
        tierLevels.put(upgrade, level(tier, upgrade) + 1);
        updated.put(tier, Map.copyOf(tierLevels));
        return new ResearchData(discovered, Map.copyOf(updated), mined, consumed, consumedDiamond, seen);
    }

    /** Natural ores of the previous tier broken, which feeds this tier's Discovery. */
    public int mined(Oad2Tier tier) {
        return Math.min(Oad2Config.MINED_CAP.get(), mined.getOrDefault(tier, 0));
    }

    public ResearchData mine(Oad2Tier tier) {
        Map<Oad2Tier, Integer> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(mined);
        updated.put(tier, Math.min(Oad2Config.MINED_CAP.get(), mined(tier) + 1));
        return new ResearchData(discovered, levels, Map.copyOf(updated), consumed, consumedDiamond, seen);
    }

    /**
     * The value of one of an upgrade's effects, in its own units (damage, percent, and so on), boosted by the Singularity. Only research up
     * to an item's own tier counts: research from higher tiers doesn't reach lower gear.
     */
    public double value(ResearchUpgrade upgrade, int effect, Oad2Tier upTo) {
        return upgrade.effects().get(effect).step() * completed(upgrade, upTo) * singularityMultiplier(upgrade);
    }

    /** Levels of this upgrade completed on every tier up to this one. */
    public int completed(ResearchUpgrade upgrade, Oad2Tier upTo) {
        int levels = 0;
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (tier.ordinal() <= upTo.ordinal()) {
                levels += level(tier, upgrade);
            }
        }
        return levels;
    }

    /** Final Damage Reduction is exempt from the Singularity: scaled, it could reach 100%. */
    public double singularityMultiplier(ResearchUpgrade upgrade) {
        return upgrade == ResearchUpgrade.DAMAGE_REDUCTION ? 1 : 1 + singularityBonus() / 100;
    }

    public boolean isMaxed(Oad2Tier tier) {
        for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
            if (upgrade.appliesTo(tier) && level(tier, upgrade) < upgrade.maxLevel()) {
                return false;
            }
        }
        return true;
    }

    /** Every upgrade at every tier is maxed. The Singularity doesn't count. */
    public boolean isFullyResearched() {
        return Arrays.stream(Oad2Tier.values()).allMatch(this::isMaxed);
    }

    public boolean isUnlockable(Oad2Tier tier) {
        return !isDiscovered(tier) && tier.previous().map(this::isMaxed).orElse(true);
    }

    /** Each Singularity material unveils once the tier above it is mastered. Eternium, the last, unveils once it's mastered itself. */
    public static Oad2Tier unveiledBy(Oad2Tier tier) {
        return tier == null ? Oad2Tier.values()[0] : tier.next().orElse(tier);
    }

    public boolean isUnveiled(Oad2Tier tier) {
        return isMaxed(unveiledBy(tier));
    }

    /** The Singularity opens with its first material, Diamond. */
    public boolean isSingularityOpen() {
        return isUnveiled(null);
    }

    public boolean has(ResearchUpgrade unique, Oad2Tier tier) {
        return level(tier, unique) > 0;
    }

    /** Diamond is null, since it isn't a tier. */
    public int consumed(Oad2Tier tier) {
        return tier == null ? consumedDiamond : consumed.getOrDefault(tier, 0);
    }

    public ResearchData consume(Oad2Tier tier, int count) {
        if (tier == null) {
            return new ResearchData(discovered, levels, mined, consumed, consumedDiamond + count, seen);
        }
        Map<Oad2Tier, Integer> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(consumed);
        updated.merge(tier, count, Integer::sum);
        return new ResearchData(discovered, levels, mined, Map.copyOf(updated), consumedDiamond, seen);
    }

    /** Percent added to every research bonus, summed across Diamond and every tier. */
    public double singularityBonus() {
        double total = singularityBonus(null, consumedDiamond);
        for (Oad2Tier tier : Oad2Tier.values()) {
            total += singularityBonus(tier, consumed(tier));
        }
        return total;
    }

    /** By default 0.5 * (weight * n)^0.4 %, where the weight doubles every two materials: 1 for Diamond up to 8 for Eternium. */
    public static double singularityBonus(Oad2Tier tier, int count) {
        int index = tier == null ? 0 : tier.ordinal() + 1;
        return Oad2Config.SINGULARITY_SCALE.get() * Math.pow(Math.pow(Oad2Config.SINGULARITY_WEIGHT_GROWTH.get(), index) * count, Oad2Config.SINGULARITY_EXPONENT.get());
    }

    public ResearchData withMined(Oad2Tier tier, int count) {
        Map<Oad2Tier, Integer> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(mined);
        updated.put(tier, count);
        return new ResearchData(discovered, levels, Map.copyOf(updated), consumed, consumedDiamond, seen);
    }

    /** Whether the player has seen this tutorial, so it opens by itself only once. */
    public boolean hasSeen(String tutorial) {
        return seen.contains(tutorial);
    }

    public ResearchData withSeen(String tutorial) {
        Set<String> updated = new HashSet<>(seen);
        updated.add(tutorial);
        return new ResearchData(discovered, levels, mined, consumed, consumedDiamond, Set.copyOf(updated));
    }

    public ResearchData withMaxedUpgrades(Oad2Tier tier) {
        ResearchData research = this;
        for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
            while (upgrade.appliesTo(tier) && research.level(tier, upgrade) < upgrade.maxLevel()) {
                research = research.upgrade(tier, upgrade);
            }
        }
        return research;
    }
}
