package squidsword.oad2.research;

import net.minecraft.util.StringRepresentable;
import java.util.HashMap;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import squidsword.oad2.Oad2Tier;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record ResearchData(Set<Oad2Tier> discovered, Map<Oad2Tier, Map<ResearchUpgrade, Integer>> levels, Map<Oad2Tier, Integer> mined, Map<Oad2Tier, Integer> consumed, int consumedDiamond, boolean tutorialSeen, Set<Oad2Tier> announced, boolean masteryTutorialSeen) {

    private static final double SINGULARITY_EXPONENT = 0.4;
    public static final ResearchData EMPTY = new ResearchData(Set.of(), Map.of(), Map.of(), Map.of(), 0, false, Set.of(), false);
    public static final MapCodec<ResearchData> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.listOf().<Set<Oad2Tier>>xmap(names -> Set.copyOf(lenientKeys(Oad2Tier.CODEC, names)),
                    tiers -> tiers.stream().map(Oad2Tier::getSerializedName).toList()).optionalFieldOf("discovered", Set.of()).forGetter(ResearchData::discovered),
            lenientMap(Oad2Tier.CODEC, lenientMap(ResearchUpgrade.CODEC, Codec.INT)).optionalFieldOf("levels", Map.of()).forGetter(ResearchData::levels),
            lenientMap(Oad2Tier.CODEC, Codec.INT).optionalFieldOf("mined", Map.of()).forGetter(ResearchData::mined),
            lenientMap(Oad2Tier.CODEC, Codec.INT).optionalFieldOf("consumed", Map.of()).forGetter(ResearchData::consumed),
            Codec.INT.optionalFieldOf("consumed_diamond", 0).forGetter(ResearchData::consumedDiamond),
            Codec.BOOL.optionalFieldOf("tutorial_seen", false).forGetter(ResearchData::tutorialSeen),
            Codec.STRING.listOf().<Set<Oad2Tier>>xmap(names -> Set.copyOf(lenientKeys(Oad2Tier.CODEC, names)),
                    tiers -> tiers.stream().map(Oad2Tier::getSerializedName).toList()).optionalFieldOf("announced", Set.of()).forGetter(ResearchData::announced),
            Codec.BOOL.optionalFieldOf("mastery_tutorial_seen", false).forGetter(ResearchData::masteryTutorialSeen)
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

    public boolean isDiscovered(Oad2Tier tier) {
        return discovered.contains(tier);
    }

    public int level(Oad2Tier tier, ResearchUpgrade upgrade) {
        return levels.getOrDefault(tier, Map.of()).getOrDefault(upgrade, 0);
    }

    public ResearchData discover(Oad2Tier tier) {
        Set<Oad2Tier> updated = discovered.isEmpty() ? EnumSet.noneOf(Oad2Tier.class) : EnumSet.copyOf(discovered);
        updated.add(tier);
        return new ResearchData(Set.copyOf(updated), levels, mined, consumed, consumedDiamond, tutorialSeen, announced, masteryTutorialSeen);
    }

    public ResearchData upgrade(Oad2Tier tier, ResearchUpgrade upgrade) {
        Map<Oad2Tier, Map<ResearchUpgrade, Integer>> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(levels);
        Map<ResearchUpgrade, Integer> tierLevels = new EnumMap<>(ResearchUpgrade.class);
        tierLevels.putAll(levels.getOrDefault(tier, Map.of()));
        tierLevels.put(upgrade, level(tier, upgrade) + 1);
        updated.put(tier, Map.copyOf(tierLevels));
        return new ResearchData(discovered, Map.copyOf(updated), mined, consumed, consumedDiamond, tutorialSeen, announced, masteryTutorialSeen);
    }

    /** Natural ores of the previous tier broken, which feeds this tier's Discovery. */
    public int mined(Oad2Tier tier) {
        return Math.min(ResearchDiscovery.MAX_MINED, mined.getOrDefault(tier, 0));
    }

    public ResearchData mine(Oad2Tier tier) {
        Map<Oad2Tier, Integer> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(mined);
        updated.put(tier, Math.min(ResearchDiscovery.MAX_MINED, mined(tier) + 1));
        return new ResearchData(discovered, levels, Map.copyOf(updated), consumed, consumedDiamond, tutorialSeen, announced, masteryTutorialSeen);
    }

    /** Levels of this upgrade completed across every tier. Each tier continues where the last left off. */
    public int completed(ResearchUpgrade upgrade) {
        int total = 0;
        for (Oad2Tier tier : Oad2Tier.values()) {
            total += level(tier, upgrade);
        }
        return total;
    }

    /** The current value of one of an upgrade's effects, in its own units (damage, percent, and so on), boosted by the Singularity. */
    public double value(ResearchUpgrade upgrade, int effect) {
        return upgrade.effects().get(effect).step() * completed(upgrade) * singularityMultiplier(upgrade);
    }

    /** Like {@link #value}, but only counting research up to an item's own tier. Research from higher tiers doesn't reach lower gear. */
    public double value(ResearchUpgrade upgrade, int effect, Oad2Tier upTo) {
        int levels = 0;
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (tier.ordinal() <= upTo.ordinal()) {
                levels += level(tier, upgrade);
            }
        }
        return upgrade.effects().get(effect).step() * levels * singularityMultiplier(upgrade);
    }

    /** Final Damage Reduction is exempt from the Singularity: scaled, it could reach 100%. */
    public double singularityMultiplier(ResearchUpgrade upgrade) {
        return singularityMultiplier(upgrade, singularityBonus());
    }

    public static double singularityMultiplier(ResearchUpgrade upgrade, double singularityBonus) {
        return upgrade == ResearchUpgrade.DAMAGE_REDUCTION ? 1 : 1 + singularityBonus / 100;
    }

    /** Every upgrade at every tier is maxed. The Singularity doesn't count. */
    public boolean isFullyResearched() {
        for (Oad2Tier tier : Oad2Tier.values()) {
            for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
                if (upgrade.appliesTo(tier) && level(tier, upgrade) < upgrade.maxLevel()) {
                    return false;
                }
            }
        }
        return true;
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
            return new ResearchData(discovered, levels, mined, consumed, consumedDiamond + count, tutorialSeen, announced, masteryTutorialSeen);
        }
        Map<Oad2Tier, Integer> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(consumed);
        updated.merge(tier, count, Integer::sum);
        return new ResearchData(discovered, levels, mined, Map.copyOf(updated), consumedDiamond, tutorialSeen, announced, masteryTutorialSeen);
    }

    /** Percent added to every research bonus, summed across Diamond and every tier. */
    public double singularityBonus() {
        double total = singularityBonus(null, consumedDiamond);
        for (Map.Entry<Oad2Tier, Integer> entry : consumed.entrySet()) {
            total += singularityBonus(entry.getKey(), entry.getValue());
        }
        return total;
    }

    /** 0.5 * (weight * n)^0.4 %, where the weight doubles every two materials: 1 for Diamond up to 8 for Eternium. */
    public static double singularityBonus(Oad2Tier tier, int count) {
        int index = tier == null ? 0 : tier.ordinal() + 1;
        return 0.5 * Math.pow(Math.pow(Math.sqrt(2), index) * count, SINGULARITY_EXPONENT);
    }

    public ResearchData withMined(Oad2Tier tier, int count) {
        Map<Oad2Tier, Integer> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(mined);
        updated.put(tier, count);
        return new ResearchData(discovered, levels, Map.copyOf(updated), consumed, consumedDiamond, tutorialSeen, announced, masteryTutorialSeen);
    }

    public ResearchData withTutorialSeen() {
        return new ResearchData(discovered, levels, mined, consumed, consumedDiamond, true, announced, masteryTutorialSeen);
    }

    /** Whether the player has seen the notice for discovering this tier. */
    public boolean isAnnounced(Oad2Tier tier) {
        return announced.contains(tier);
    }

    public ResearchData withAnnounced(Oad2Tier tier) {
        Set<Oad2Tier> updated = EnumSet.noneOf(Oad2Tier.class);
        updated.addAll(announced);
        updated.add(tier);
        return new ResearchData(discovered, levels, mined, consumed, consumedDiamond, tutorialSeen, Set.copyOf(updated), masteryTutorialSeen);
    }

    public ResearchData withMasteryTutorialSeen() {
        return new ResearchData(discovered, levels, mined, consumed, consumedDiamond, tutorialSeen, announced, true);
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
