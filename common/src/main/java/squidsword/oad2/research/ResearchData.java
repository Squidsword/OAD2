package squidsword.oad2.research;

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

public record ResearchData(Set<Oad2Tier> discovered, Map<Oad2Tier, Map<ResearchUpgrade, Integer>> levels, Map<Oad2Tier, Integer> mined, Map<Oad2Tier, Integer> archived) {

    public static final ResearchData EMPTY = new ResearchData(Set.of(), Map.of(), Map.of(), Map.of());
    public static final MapCodec<ResearchData> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Oad2Tier.CODEC.listOf().<Set<Oad2Tier>>xmap(Set::copyOf, List::copyOf).optionalFieldOf("discovered", Set.of()).forGetter(ResearchData::discovered),
            Codec.unboundedMap(Oad2Tier.CODEC, Codec.unboundedMap(ResearchUpgrade.CODEC, Codec.INT)).optionalFieldOf("levels", Map.of()).forGetter(ResearchData::levels),
            Codec.unboundedMap(Oad2Tier.CODEC, Codec.INT).optionalFieldOf("mined", Map.of()).forGetter(ResearchData::mined),
            Codec.unboundedMap(Oad2Tier.CODEC, Codec.INT).optionalFieldOf("archived", Map.of()).forGetter(ResearchData::archived)
    ).apply(instance, ResearchData::new));
    public static final Codec<ResearchData> CODEC = MAP_CODEC.codec();
    public static final StreamCodec<RegistryFriendlyByteBuf, ResearchData> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public boolean isDiscovered(Oad2Tier tier) {
        return discovered.contains(tier);
    }

    public int level(Oad2Tier tier, ResearchUpgrade upgrade) {
        return levels.getOrDefault(tier, Map.of()).getOrDefault(upgrade, 0);
    }

    public ResearchData discover(Oad2Tier tier) {
        Set<Oad2Tier> updated = discovered.isEmpty() ? EnumSet.noneOf(Oad2Tier.class) : EnumSet.copyOf(discovered);
        updated.add(tier);
        return new ResearchData(Set.copyOf(updated), levels, mined, archived);
    }

    public ResearchData upgrade(Oad2Tier tier, ResearchUpgrade upgrade) {
        Map<Oad2Tier, Map<ResearchUpgrade, Integer>> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(levels);
        Map<ResearchUpgrade, Integer> tierLevels = new EnumMap<>(ResearchUpgrade.class);
        tierLevels.putAll(levels.getOrDefault(tier, Map.of()));
        tierLevels.put(upgrade, level(tier, upgrade) + 1);
        updated.put(tier, Map.copyOf(tierLevels));
        return new ResearchData(discovered, Map.copyOf(updated), mined, archived);
    }

    /** Natural ores of the previous tier broken, which feeds this tier's Discovery. */
    public int mined(Oad2Tier tier) {
        return mined.getOrDefault(tier, 0);
    }

    public ResearchData mine(Oad2Tier tier) {
        Map<Oad2Tier, Integer> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(mined);
        updated.merge(tier, 1, Integer::sum);
        return new ResearchData(discovered, levels, Map.copyOf(updated), archived);
    }

    /** Levels of this upgrade completed across every tier. Each tier continues where the last left off. */
    public int completed(ResearchUpgrade upgrade) {
        int total = 0;
        for (Oad2Tier tier : Oad2Tier.values()) {
            total += level(tier, upgrade);
        }
        return total;
    }

    /** The current value of one of an upgrade's effects, in its own units (damage, percent, and so on), boosted by the Archive. */
    public double value(ResearchUpgrade upgrade, int effect) {
        return upgrade.effects().get(effect).step() * completed(upgrade) * (1 + archiveBonus() / 100);
    }

    /** Like {@link #value}, but only counting research up to an item's own tier. Research from higher tiers doesn't reach lower gear. */
    public double value(ResearchUpgrade upgrade, int effect, Oad2Tier upTo) {
        int levels = 0;
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (tier.ordinal() <= upTo.ordinal()) {
                levels += level(tier, upgrade);
            }
        }
        return upgrade.effects().get(effect).step() * levels * (1 + archiveBonus() / 100);
    }

    public boolean has(ResearchUpgrade unique, Oad2Tier tier) {
        return level(tier, unique) > 0;
    }

    public int archived(Oad2Tier tier) {
        return archived.getOrDefault(tier, 0);
    }

    public ResearchData archive(Oad2Tier tier, int count) {
        Map<Oad2Tier, Integer> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(archived);
        updated.merge(tier, count, Integer::sum);
        return new ResearchData(discovered, levels, mined, Map.copyOf(updated));
    }

    /** Percent added to every research bonus. Each ore's archive gives sqrt(n) / 4 %, so 16 is 1% and every 4x doubles it. */
    public double archiveBonus() {
        double total = 0;
        for (int count : archived.values()) {
            total += archiveBonus(count);
        }
        return total;
    }

    public static double archiveBonus(int count) {
        return Math.sqrt(count) / 4;
    }

    public ResearchData withMined(Oad2Tier tier, int count) {
        Map<Oad2Tier, Integer> updated = new EnumMap<>(Oad2Tier.class);
        updated.putAll(mined);
        updated.put(tier, count);
        return new ResearchData(discovered, levels, Map.copyOf(updated), archived);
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
