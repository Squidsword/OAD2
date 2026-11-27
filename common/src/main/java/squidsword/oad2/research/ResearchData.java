package squidsword.oad2.research;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import squidsword.oad2.Oad2Tier;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record ResearchData(Set<Oad2Tier> discovered, Map<Oad2Tier, Map<ResearchUpgrade, Integer>> levels, Map<Oad2Tier, Integer> mined) {

    public static final ResearchData EMPTY = new ResearchData(Set.of(), Map.of(), Map.of());
    public static final MapCodec<ResearchData> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Oad2Tier.CODEC.listOf().<Set<Oad2Tier>>xmap(Set::copyOf, List::copyOf).optionalFieldOf("discovered", Set.of()).forGetter(ResearchData::discovered),
            Codec.unboundedMap(Oad2Tier.CODEC, Codec.unboundedMap(ResearchUpgrade.CODEC, Codec.INT)).optionalFieldOf("levels", Map.of()).forGetter(ResearchData::levels),
            Codec.unboundedMap(Oad2Tier.CODEC, Codec.INT).optionalFieldOf("mined", Map.of()).forGetter(ResearchData::mined)
    ).apply(instance, ResearchData::new));
    public static final Codec<ResearchData> CODEC = MAP_CODEC.codec();

    public boolean isDiscovered(Oad2Tier tier) {
        return discovered.contains(tier);
    }

    public int level(Oad2Tier tier, ResearchUpgrade upgrade) {
        return levels.getOrDefault(tier, Map.of()).getOrDefault(upgrade, 0);
    }

    public ResearchData discover(Oad2Tier tier) {
        Set<Oad2Tier> updated = discovered.isEmpty() ? EnumSet.noneOf(Oad2Tier.class) : EnumSet.copyOf(discovered);
        updated.add(tier);
        return new ResearchData(Set.copyOf(updated), levels, mined);
    }

    public ResearchData upgrade(Oad2Tier tier, ResearchUpgrade upgrade) {
        Map<Oad2Tier, Map<ResearchUpgrade, Integer>> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(levels);
        Map<ResearchUpgrade, Integer> tierLevels = new EnumMap<>(ResearchUpgrade.class);
        tierLevels.putAll(levels.getOrDefault(tier, Map.of()));
        tierLevels.put(upgrade, level(tier, upgrade) + 1);
        updated.put(tier, Map.copyOf(tierLevels));
        return new ResearchData(discovered, Map.copyOf(updated), mined);
    }

    /** Natural ores of the previous tier broken, which feeds this tier's Discovery. */
    public int mined(Oad2Tier tier) {
        return mined.getOrDefault(tier, 0);
    }

    public ResearchData mine(Oad2Tier tier) {
        Map<Oad2Tier, Integer> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(mined);
        updated.merge(tier, 1, Integer::sum);
        return new ResearchData(discovered, levels, Map.copyOf(updated));
    }
}
