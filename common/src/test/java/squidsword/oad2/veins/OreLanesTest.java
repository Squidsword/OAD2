package squidsword.oad2.veins;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import org.junit.jupiter.api.Test;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.research.ResearchDiscovery;

import java.util.Optional;
import java.util.PrimitiveIterator;
import java.util.function.DoubleSupplier;
import java.util.stream.IntStream;
import squidsword.oad2.config.Oad2Config;

/** Draws vein numbers and checks each tier lands at 1 / (its rarity against diamond) per real diamond vein. */
class OreLanesTest {

    static {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static final Oad2Tier[] TIERS = Oad2Tier.values();
    /** Draws enough for the rarest tier to expect this many hits, which catches a 10% error in that tier alone about 98% of the time. */
    private static final int RAREST_HITS = 5000;

    @Test
    void fullResearchMatchesTheDesignDoc() {
        ResearchData research = research(512, 512, 512, 512, 512, 512);
        double root2 = Math.sqrt(2);
        assertShares(research, new double[]{root2, 2, 2 * root2, 4, 4 * root2, 8}, uniform(1));
    }

    @Test
    void firstDiscoveryIsEightTimesRarerThanDiamond() {
        ResearchData research = ResearchData.EMPTY.discover(Oad2Tier.PINK_SAPPHIRE);
        double never = Double.POSITIVE_INFINITY;
        assertShares(research, new double[]{8, never, never, never, never, never}, uniform(2));
    }

    @Test
    void mixedResearchMultipliesEachTiersRarity() {
        int[] mined = {4, 300, 128, 256, 512, 512};
        ResearchData research = research(mined);
        double[] rarity = new double[TIERS.length];
        double product = 1;
        for (int i = 0; i < TIERS.length; i++) {
            product *= ResearchDiscovery.rarity(mined[i]);
            rarity[i] = product;
        }
        assertShares(research, rarity, uniform(3));
    }

    /**
     * The same split, drawn from the numbers real chunks give their veins, so with 128 mined in every tier, each tier is that many times rarer
     * than the one before.
     */
    @Test
    void generatedVeinsCompoundEachTiersRarity() {
        int[] mined = {128, 128, 128, 128, 128, 128};
        double[] rarity = new double[TIERS.length];
        for (int i = 0; i < TIERS.length; i++) {
            rarity[i] = Math.pow(ResearchDiscovery.rarity(128), i + 1);
        }
        assertShares(research(mined), rarity, generatedVeins(4));
    }

    private static DoubleSupplier generatedVeins(long stream) {
        PrimitiveIterator.OfDouble numbers = IntStream.iterate(0, chunk -> chunk + 1).boxed()
                .flatMap(chunk -> OreVeins.generate(Stats.SEED + stream, chunk % 1000, chunk / 1000, -64).stream())
                .mapToDouble(OreVeins.Vein::u).iterator();
        return numbers::nextDouble;
    }

    private static ResearchData research(int... mined) {
        ResearchData research = ResearchData.EMPTY;
        for (Oad2Tier tier : TIERS) {
            research = research.discover(tier).withMined(tier, mined[tier.ordinal()]);
        }
        return research;
    }

    private static DoubleSupplier uniform(long stream) {
        return new XoroshiroRandomSource(Stats.SEED + stream)::nextDouble;
    }

    private static void assertShares(ResearchData research, double[] rarityAgainstDiamond, DoubleSupplier numbers) {
        double rarest = 1;
        for (double rarity : rarityAgainstDiamond) {
            if (Double.isFinite(rarity)) {
                rarest = Math.max(rarest, rarity);
            }
        }
        int draws = (int) (RAREST_HITS * rarest * Oad2Config.ORE_DENSITY.get());

        long[] observed = new long[TIERS.length + 1];
        for (int i = 0; i < draws; i++) {
            double u = numbers.getAsDouble();
            Optional<Oad2Tier> lane = OreLanes.lane(u);
            boolean ore = lane.isPresent() && OreLanes.covers(research, lane.get(), u);
            observed[ore ? lane.get().ordinal() : TIERS.length]++;
        }

        String[] names = new String[TIERS.length + 1];
        double[] expected = new double[TIERS.length + 1];
        double ores = 0;
        for (Oad2Tier tier : TIERS) {
            names[tier.ordinal()] = tier.id();
            expected[tier.ordinal()] = draws / rarityAgainstDiamond[tier.ordinal()] / Oad2Config.ORE_DENSITY.get();
            ores += expected[tier.ordinal()];
        }
        names[TIERS.length] = "stone";
        expected[TIERS.length] = draws - ores;
        Stats.assertFits("Tier shares", names, observed, expected);
    }
}
