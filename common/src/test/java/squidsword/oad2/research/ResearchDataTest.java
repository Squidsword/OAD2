package squidsword.oad2.research;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import squidsword.oad2.McBootstrap;
import squidsword.oad2.Oad2Tier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResearchDataTest {

    @BeforeAll
    static void bootstrap() {
        McBootstrap.init();
    }

    private static final double EPSILON = 1e-9;

    @Test
    void valueOnlyCountsResearchUpToTheItemsTier() {
        ResearchData research = ResearchData.EMPTY
                .upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT)
                .upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT)
                .upgrade(Oad2Tier.MYTHRIL, ResearchUpgrade.COMBAT);

        assertEquals(1.0, research.value(ResearchUpgrade.COMBAT, 0, Oad2Tier.BLACK_OPAL), EPSILON);
        assertEquals(1.5, research.value(ResearchUpgrade.COMBAT, 0, Oad2Tier.MYTHRIL), EPSILON);
        assertEquals(1.5, research.value(ResearchUpgrade.COMBAT, 0, Oad2Tier.ETERNIUM), EPSILON);
    }

    /** Each pick lands on a weighted count of 32, where 0.5 * 32^0.4 is exactly 2%. Weights are root 2 per material: 1, 2, 8. */
    @Test
    void singularityBonusWeighsEachMaterial() {
        assertEquals(2.0, ResearchData.singularityBonus(null, 32), EPSILON);
        assertEquals(2.0, ResearchData.singularityBonus(Oad2Tier.BLACK_OPAL, 16), EPSILON);
        assertEquals(2.0, ResearchData.singularityBonus(Oad2Tier.ETERNIUM, 4), EPSILON);
    }

    @Test
    void singularityBonusIsSummedAcrossMaterialsAndBoostsValues() {
        ResearchData research = ResearchData.EMPTY
                .upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT)
                .consume(null, 32)
                .consume(Oad2Tier.BLACK_OPAL, 16)
                .consume(Oad2Tier.ETERNIUM, 4);

        assertEquals(6.0, research.singularityBonus(), EPSILON);
        assertEquals(0.5 * 1.06, research.value(ResearchUpgrade.COMBAT, 0, Oad2Tier.ETERNIUM), EPSILON);
    }

    /** 12500 Eternium is a 50% Singularity: Toughness grows by half, Final Damage Reduction stays put. */
    @Test
    void finalDamageReductionIgnoresTheSingularity() {
        ResearchData research = ResearchData.EMPTY
                .upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.DAMAGE_REDUCTION)
                .upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.TOUGHNESS)
                .consume(Oad2Tier.ETERNIUM, 12_500);

        assertEquals(50.0, research.singularityBonus(), EPSILON);
        assertEquals(1.5, research.value(ResearchUpgrade.TOUGHNESS, 0, Oad2Tier.PINK_SAPPHIRE), EPSILON);
        assertEquals(1.0, research.value(ResearchUpgrade.DAMAGE_REDUCTION, 0, Oad2Tier.PINK_SAPPHIRE), EPSILON);
        assertEquals(1.0, research.value(ResearchUpgrade.DAMAGE_REDUCTION, 0, Oad2Tier.ETERNIUM), EPSILON);
    }

    /** Only Signatures count toward the collection, not levels of generic research. */
    @Test
    void signatureCollectionCountsOnlySignatures() {
        ResearchData research = ResearchData.EMPTY
                .upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.SIPHON)
                .upgrade(Oad2Tier.BLACK_OPAL, ResearchUpgrade.BLACKSMITH)
                .upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT);

        assertEquals(2, SignatureCollection.owned(research));
        assertEquals(2.0, SignatureCollection.percent(research), EPSILON);
    }

    /** The curve is concave, so consuming in batches must count the running total rather than add up each batch's bonus. */
    @Test
    void singularityBonusUsesTheRunningTotal() {
        ResearchData research = ResearchData.EMPTY.consume(Oad2Tier.ETERNIUM, 1).consume(Oad2Tier.ETERNIUM, 3);

        assertEquals(4, research.consumed(Oad2Tier.ETERNIUM));
        assertEquals(2.0, research.singularityBonus(), EPSILON);
    }

    @Test
    void reachTotalsAddResearchToTheSurvivalBase() {
        ResearchUpgrade.Effect attackReach = ResearchUpgrade.COMBAT.effects().get(1);
        ResearchUpgrade.Effect miningReach = ResearchUpgrade.EXCAVATION.effects().get(1);

        assertEquals(5.4, attackReach.total(12, 1), 1e-6);
        assertEquals(4.5 + 0.2 * 1.5, miningReach.total(1, 1.5), 1e-6);
    }

    @Test
    void eachLevelHasItsOwnPrice() {
        assertEquals(8, ResearchUpgrade.COMBAT.cost(1));
        assertEquals(12, ResearchUpgrade.COMBAT.cost(2));
        assertEquals(2, ResearchUpgrade.COMBAT.maxLevel());
    }

    @Test
    void signatureGemCostFollowsItsPrice() {
        assertEquals(1, ResearchUpgrade.TORCHBEARER.gemCost(1));
        assertEquals(4, ResearchUpgrade.DEEPDELVE.gemCost(1));
        assertEquals(6, ResearchUpgrade.LIMITLESS.gemCost(1));
        assertEquals(2, ResearchUpgrade.COMBAT.gemCost(1));
        assertEquals(2, ResearchUpgrade.COMBAT.gemCost(2));
    }

    @Test
    void uniquesOnlyApplyToTheirOwnTier() {
        assertTrue(ResearchUpgrade.DEEPDELVE.appliesTo(Oad2Tier.BLACK_OPAL));
        assertFalse(ResearchUpgrade.DEEPDELVE.appliesTo(Oad2Tier.EMPYRIUM));
        assertTrue(ResearchUpgrade.COMBAT.appliesTo(Oad2Tier.EMPYRIUM));
    }

    @Test
    void maxingATierSkipsUpgradesThatDontApply() {
        ResearchData research = ResearchData.EMPTY.withMaxedUpgrades(Oad2Tier.BLACK_OPAL);

        assertEquals(2, research.level(Oad2Tier.BLACK_OPAL, ResearchUpgrade.COMBAT));
        assertEquals(1, research.level(Oad2Tier.BLACK_OPAL, ResearchUpgrade.DEEPDELVE));
        assertEquals(0, research.level(Oad2Tier.BLACK_OPAL, ResearchUpgrade.KINSHIP));
    }

    @Test
    void codecRoundTripsEveryField() {
        ResearchData research = ResearchData.EMPTY
                .withSeen(ResearchTableMenu.WELCOME_TUTORIAL)
                .withSeen(ResearchTableMenu.discoveredTutorial(Oad2Tier.PINK_SAPPHIRE))
                .withSeen(ResearchTableMenu.discoveredTutorial(Oad2Tier.MYTHRIL))
                .withSeen(ResearchTableMenu.MASTERY_TUTORIAL)
                .discover(Oad2Tier.PINK_SAPPHIRE)
                .upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT)
                .mine(Oad2Tier.BLACK_OPAL)
                .consume(Oad2Tier.ETERNIUM, 70_000)
                .consume(null, 5);
        assertTrue(research.hasSeen(ResearchTableMenu.discoveredTutorial(Oad2Tier.MYTHRIL)));
        assertFalse(research.hasSeen(ResearchTableMenu.discoveredTutorial(Oad2Tier.BLACK_OPAL)));

        var json = ResearchData.CODEC.encodeStart(JsonOps.INSTANCE, research).getOrThrow();
        assertEquals(research, ResearchData.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow());
    }

    @Test
    void oldSavesLoadWithTheTutorialsUnseen() {
        ResearchData research = ResearchData.CODEC.parse(JsonOps.INSTANCE,
                JsonParser.parseString("{\"discovered\": [\"pink_sapphire\"], \"tutorial_seen\": true, \"announced\": [\"pink_sapphire\"]}")).getOrThrow();

        assertTrue(research.isDiscovered(Oad2Tier.PINK_SAPPHIRE));
        assertTrue(research.seen().isEmpty());
    }

    @Test
    void aTierUnlocksOnceThePreviousOneIsMaxed() {
        ResearchData fresh = ResearchData.EMPTY.discover(Oad2Tier.PINK_SAPPHIRE);
        assertFalse(fresh.isUnlockable(Oad2Tier.PINK_SAPPHIRE));
        assertFalse(fresh.isUnlockable(Oad2Tier.BLACK_OPAL));

        ResearchData maxed = fresh.withMaxedUpgrades(Oad2Tier.PINK_SAPPHIRE);
        assertTrue(maxed.isMaxed(Oad2Tier.PINK_SAPPHIRE));
        assertTrue(maxed.isUnlockable(Oad2Tier.BLACK_OPAL));
        assertFalse(maxed.isUnlockable(Oad2Tier.MYTHRIL));
    }

    /** Diamond unveils with the first tier, each tier with the next one, and Eternium with itself. */
    @Test
    void singularityMaterialsUnveilAsTiersAreMastered() {
        ResearchData research = ResearchData.EMPTY.withMaxedUpgrades(Oad2Tier.PINK_SAPPHIRE);
        assertTrue(research.isSingularityOpen());
        assertFalse(research.isUnveiled(Oad2Tier.PINK_SAPPHIRE));

        research = research.withMaxedUpgrades(Oad2Tier.BLACK_OPAL).withMaxedUpgrades(Oad2Tier.ETERNIUM);
        assertTrue(research.isUnveiled(Oad2Tier.PINK_SAPPHIRE));
        assertFalse(research.isUnveiled(Oad2Tier.BLACK_OPAL));
        assertTrue(research.isUnveiled(Oad2Tier.ETERNIUM));
    }

    @Test
    void fullyResearchedNeedsEveryTierMaxed() {
        ResearchData research = ResearchData.EMPTY;
        for (Oad2Tier tier : Oad2Tier.values()) {
            assertFalse(research.isFullyResearched());
            research = research.withMaxedUpgrades(tier);
        }
        assertTrue(research.isFullyResearched());
    }
}
