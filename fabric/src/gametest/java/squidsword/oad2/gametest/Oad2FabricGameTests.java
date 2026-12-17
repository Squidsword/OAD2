package squidsword.oad2.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class Oad2FabricGameTests {

    @GameTest
    public void deepdelve(GameTestHelper helper) {
        ResearchGameTests.deepdelveMinesDeepslateTwiceAsFast(helper);
    }

    @GameTest
    public void symbiosis(GameTestHelper helper) {
        ResearchGameTests.symbiosisSharesPickaxeAndShovel(helper);
    }

    @GameTest(maxTicks = 100)
    public void moltenEdge(GameTestHelper helper) {
        ResearchGameTests.moltenEdgeQuickensFireAspect(helper);
    }

    @GameTest
    public void voidstep(GameTestHelper helper) {
        ResearchGameTests.voidstepCushionsEnderPearls(helper);
    }

    @GameTest
    public void limitless(GameTestHelper helper) {
        ResearchGameTests.limitlessLiftsTheAnvilCap(helper);
    }

    @GameTest
    public void plunder(GameTestHelper helper) {
        ResearchGameTests.plunderCombinesLootingFour(helper);
    }

    @GameTest
    public void bowyer(GameTestHelper helper) {
        ResearchGameTests.bowyerRepairsWithString(helper);
    }

    @GameTest
    public void blacksmith(GameTestHelper helper) {
        ResearchGameTests.blacksmithKeepsTheWorkCost(helper);
    }

    @GameTest
    public void oad1Import(GameTestHelper helper) {
        ResearchGameTests.oad1GearImportsResearch(helper);
    }

    @GameTest
    public void skyborne(GameTestHelper helper) {
        ResearchGameTests.skyborneCombinesAnElytra(helper);
    }

    @GameTest
    public void skyborneGrindstone(GameTestHelper helper) {
        ResearchGameTests.skyborneSplitsAtAGrindstone(helper);
    }

    @GameTest
    public void skyborneTierUp(GameTestHelper helper) {
        ResearchGameTests.skyborneTierUpsKeepTheirWings(helper);
    }

    @GameTest
    public void torchbearer(GameTestHelper helper) {
        ResearchGameTests.torchbearerPlacesTorches(helper);
    }

    @GameTest
    public void everlit(GameTestHelper helper) {
        ResearchGameTests.everlitTorchesGainInfinity(helper);
    }

    @GameTest
    public void quickfire(GameTestHelper helper) {
        ResearchGameTests.quickfireSpeedsSmelting(helper);
    }

    @GameTest
    public void foresight(GameTestHelper helper) {
        ResearchGameTests.foresightRevealsASecondEnchantment(helper);
    }

    @GameTest
    public void everburn(GameTestHelper helper) {
        ResearchGameTests.everburnLengthensFuel(helper);
    }

    @GameTest
    public void softLanding(GameTestHelper helper) {
        ResearchGameTests.softLandingSparesFarmland(helper);
    }

    @GameTest
    public void fletcher(GameTestHelper helper) {
        ResearchGameTests.fletcherExtendsInfinity(helper);
    }

    @GameTest
    public void fletcherCrossbow(GameTestHelper helper) {
        ResearchGameTests.fletcherPutsInfinityOnCrossbows(helper);
    }

    @GameTest
    public void worldbreaker(GameTestHelper helper) {
        ResearchGameTests.worldbreakerMinesBedrock(helper);
    }

    @GameTest
    public void everdraw(GameTestHelper helper) {
        ResearchGameTests.everdrawCombinesInfinityAndMending(helper);
    }

    @GameTest
    public void enchantedEfficiency(GameTestHelper helper) {
        ResearchGameTests.enchantedEfficiencyKeepsItsVanillaLine(helper);
    }

    @GameTest
    public void undying(GameTestHelper helper) {
        ResearchGameTests.undyingSometimesKeepsTheTotem(helper);
    }

    @GameTest
    public void damageReduction(GameTestHelper helper) {
        ResearchGameTests.damageReductionSoftensHits(helper);
    }

    @GameTest
    public void pacify(GameTestHelper helper) {
        ResearchGameTests.pacifySparesBlocksFromCreepers(helper);
    }

    @GameTest
    public void unshaken(GameTestHelper helper) {
        ResearchGameTests.unshakenIgnoresFireballBlasts(helper);
    }

    @GameTest
    public void moltenCore(GameTestHelper helper) {
        ResearchGameTests.moltenCoreSprintsWhileHungry(helper);
    }

    @GameTest
    public void gourmand(GameTestHelper helper) {
        ResearchGameTests.gourmandSpeedsEating(helper);
    }

    @GameTest
    public void siphon(GameTestHelper helper) {
        ResearchGameTests.siphonPullsOrbsFromFurther(helper);
    }

    @GameTest
    public void siphonExperience(GameTestHelper helper) {
        ResearchGameTests.siphonBoostsExperience(helper);
    }

    @GameTest
    public void harvestExperience(GameTestHelper helper) {
        ResearchGameTests.harvestMultipliesWithSiphon(helper);
    }

    @GameTest
    public void weightless(GameTestHelper helper) {
        ResearchGameTests.weightlessMinesInTheAir(helper);
    }

    @GameTest
    public void burrower(GameTestHelper helper) {
        ResearchGameTests.burrowerDoublesCrawlSpeed(helper);
    }

    @GameTest
    public void sleepless(GameTestHelper helper) {
        ResearchGameTests.sleeplessHidesFromPhantoms(helper);
    }

    @GameTest
    public void wellspring(GameTestHelper helper) {
        ResearchGameTests.wellspringKeepsFarmlandWet(helper);
    }

    @GameTest
    public void everstride(GameTestHelper helper) {
        ResearchGameTests.everstrideStepsUpBlocks(helper);
    }

    @GameTest
    public void toughnessPastTwenty(GameTestHelper helper) {
        ResearchGameTests.toughnessResearchCountsOnFullEternium(helper);
    }

    @GameTest
    public void maxedMatchup(GameTestHelper helper) {
        ResearchGameTests.maxedSwordAgainstMaxedArmor(helper);
    }

    @GameTest
    public void totalDefense(GameTestHelper helper) {
        ResearchGameTests.totalDefenseMatchesTheDamagePipeline(helper);
    }

    @GameTest
    public void prospector(GameTestHelper helper) {
        ResearchGameTests.prospectorCombinesFortuneFour(helper);
    }

    @GameTest
    public void minedNaturalOnly(GameTestHelper helper) {
        ResearchGameTests.miningCountsOnlyNaturalOre(helper);
    }

    @GameTest
    public void silkTouchLoop(GameTestHelper helper) {
        ResearchGameTests.silkTouchLoopCountsOnce(helper);
    }

    @GameTest(maxTicks = 100)
    public void pushedPlacedOre(GameTestHelper helper) {
        ResearchGameTests.pushedPlacedOreStaysPlaced(helper);
    }

    @GameTest
    public void barbed(GameTestHelper helper) {
        ResearchGameTests.barbedSharpensThorns(helper);
    }

    @GameTest
    public void salvage(GameTestHelper helper) {
        ResearchGameTests.salvageRefundsSpentExperience(helper);
    }

    @GameTest
    public void salvageAnvil(GameTestHelper helper) {
        ResearchGameTests.salvageRecordsCarryThroughAnvils(helper);
    }

    @GameTest
    public void combatSpear(GameTestHelper helper) {
        ResearchGameTests.combatResearchCoversSpears(helper);
    }

    @GameTest
    public void upgradeGemCost(GameTestHelper helper) {
        ResearchGameTests.upgradesCostTheTiersOwnGem(helper);
    }

    @GameTest
    public void upgradeFreeInCreative(GameTestHelper helper) {
        ResearchGameTests.creativeUpgradesAreFree(helper);
    }

    @GameTest
    public void tableUseUnlocksResearch(GameTestHelper helper) {
        ResearchGameTests.usingATableUnlocksResearch(helper);
    }

    @GameTest
    public void upgradeLockedWithoutGear(GameTestHelper helper) {
        ResearchGameTests.upgradesStayLockedWithoutTheirGear(helper);
    }

    @GameTest
    public void upgradeUnlockedByGear(GameTestHelper helper) {
        ResearchGameTests.carryingGearUnlocksItsUpgrades(helper);
    }

    @GameTest
    public void upgradeUnlockedByHigherTier(GameTestHelper helper) {
        ResearchGameTests.higherTierGearUnlocksLowerTierUpgrades(helper);
    }

    @GameTest
    public void upgradeRelocksWhenStored(GameTestHelper helper) {
        ResearchGameTests.storingGearRelocksItsUpgrades(helper);
    }

    @GameTest
    public void upgradeLockedOnServer(GameTestHelper helper) {
        ResearchGameTests.tableRejectsLockedUpgrades(helper);
    }

    @GameTest
    public void tutorialsSeen(GameTestHelper helper) {
        ResearchGameTests.tutorialButtonsMarkEachTutorialSeen(helper);
    }

    @GameTest
    public void maxedSword(GameTestHelper helper) {
        ResearchGameTests.maxedEterniumSwordHitsForTwentyThree(helper);
    }

    @GameTest
    public void combatTierCap(GameTestHelper helper) {
        ResearchGameTests.combatResearchStopsAtTheWeaponsTier(helper);
    }

    @GameTest
    public void netheriteBuiltIn(GameTestHelper helper) {
        ResearchGameTests.netheriteBonusesAreBuiltIn(helper);
    }

    @GameTest
    public void armorCap(GameTestHelper helper) {
        ResearchGameTests.armorCapRisesToTwentyThree(helper);
    }

    @GameTest
    public void toughness(GameTestHelper helper) {
        ResearchGameTests.toughnessResearchHardensArmor(helper);
    }

    @GameTest
    public void finalDamageReduction(GameTestHelper helper) {
        ResearchGameTests.finalDamageReductionAddsUpAndSkipsTheSingularity(helper);
    }

    @GameTest
    public void carriedReach(GameTestHelper helper) {
        ResearchGameTests.reachFollowsHeldWeaponAndCarriedTools(helper);
    }

    @GameTest
    public void unshakenMomentum(GameTestHelper helper) {
        ResearchGameTests.unshakenKeepsMomentumThroughFire(helper);
    }

    @GameTest
    public void pruneSpeed(GameTestHelper helper) {
        ResearchGameTests.pruneMinesLikeShears(helper);
    }

    @GameTest
    public void pruneDrops(GameTestHelper helper) {
        ResearchGameTests.pruneDropsLeavesWhileSneaking(helper);
    }

    @GameTest
    public void pruneShear(GameTestHelper helper) {
        ResearchGameTests.pruneShearsAndCarves(helper);
    }

    @GameTest
    public void pruneLeads(GameTestHelper helper) {
        ResearchGameTests.pruneCutsLeadsAndDisarmsTripwire(helper);
    }

    @GameTest
    public void creativeSingularity(GameTestHelper helper) {
        ResearchGameTests.creativeFeedsTheSingularityFreely(helper);
    }

    @GameTest
    public void bonusOre(GameTestHelper helper) {
        ResearchGameTests.bonusOreSometimesDropsAnother(helper);
    }

    @GameTest
    public void collectionOre(GameTestHelper helper) {
        ResearchGameTests.collectionAddsOreDrops(helper);
    }

    @GameTest
    public void collectionLoot(GameTestHelper helper) {
        ResearchGameTests.collectionAddsMobLoot(helper);
    }

    @GameTest
    public void harvest(GameTestHelper helper) {
        ResearchGameTests.harvestResearchSpeedsGrowth(helper);
    }

    @GameTest
    public void kinship(GameTestHelper helper) {
        ResearchGameTests.kinshipBefriendsOnTheFirstTry(helper);
    }

    @GameTest
    public void kinshipPets(GameTestHelper helper) {
        ResearchGameTests.kinshipSparesYourPets(helper);
    }

    @GameTest
    public void marksman(GameTestHelper helper) {
        ResearchGameTests.marksmanDrawsFaster(helper);
    }

    @GameTest
    public void moltenStride(GameTestHelper helper) {
        ResearchGameTests.moltenStrideSwimsLava(helper);
    }

    @GameTest
    public void pinkSapphireOre(GameTestHelper helper) {
        ResearchGameTests.pinkSapphireOreNeedsNetherite(helper);
    }

    @GameTest
    public void fortuneOreDrops(GameTestHelper helper) {
        ResearchGameTests.fortuneMultipliesOreDrops(helper);
    }

    @GameTest
    public void secondWind(GameTestHelper helper) {
        ResearchGameTests.secondWindSparesLungeHunger(helper);
    }

    @GameTest
    public void moltenEdgeFlame(GameTestHelper helper) {
        ResearchGameTests.moltenEdgeQuickensFlame(helper);
    }

    @GameTest
    public void moltenCrown(GameTestHelper helper) {
        ResearchGameTests.moltenCrownBreaksFallingBlocks(helper);
    }

    @GameTest
    public void herder(GameTestHelper helper) {
        ResearchGameTests.herderTemptsFromThriceAsFar(helper);
    }

    @GameTest
    public void prismaticMending(GameTestHelper helper) {
        ResearchGameTests.prismaticMendingDoublesRepair(helper);
    }

    @GameTest
    public void siphonFalloff(GameTestHelper helper) {
        ResearchGameTests.siphonPullFadesOverSixteenBlocks(helper);
    }

    @GameTest
    public void templateBases(GameTestHelper helper) {
        ResearchGameTests.previousTemplatesUpgradeIntoTheNextOne(helper);
    }

    @GameTest
    public void veinSizes(GameTestHelper helper) {
        OreVeinGameTests.veinSizesSpreadUpToTheResearchedMax(helper);
    }

    @GameTest(maxTicks = 100)
    public void airDiscard(GameTestHelper helper) {
        OreVeinGameTests.airDiscardLeavesExposedBlocksStone(helper);
    }

    @GameTest(maxTicks = 100)
    public void hideBuried(GameTestHelper helper) {
        OreVeinGameTests.hideBuriedKeepsSealedVeinsStone(helper);
    }

    @GameTest
    public void disabledUpgrade(GameTestHelper helper) {
        ResearchGameTests.aDisabledUpgradeCantBeBoughtAndDoesNothing(helper);
    }

    @GameTest
    public void tierStats(GameTestHelper helper) {
        ResearchGameTests.tierStatsReachCombat(helper);
    }
}
