package squidsword.oad2.gametest;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import squidsword.oad2.Constants;

import java.util.Map;
import java.util.function.Consumer;

@Mod("oad2_gametest")
public class Oad2NeoForgeGameTests {

    private static final Map<String, Consumer<GameTestHelper>> TESTS = Map.ofEntries(
            Map.entry("deepdelve", ResearchGameTests::deepdelveMinesDeepslateTwiceAsFast),
            Map.entry("symbiosis", ResearchGameTests::symbiosisSharesPickaxeAndShovel),
            Map.entry("molten_edge", ResearchGameTests::moltenEdgeQuickensFireAspect),
            Map.entry("undying", ResearchGameTests::undyingSometimesKeepsTheTotem),
            Map.entry("voidstep", ResearchGameTests::voidstepCushionsEnderPearls),
            Map.entry("limitless", ResearchGameTests::limitlessLiftsTheAnvilCap),
            Map.entry("plunder", ResearchGameTests::plunderCombinesLootingFour),
            Map.entry("bowyer", ResearchGameTests::bowyerRepairsWithString),
            Map.entry("blacksmith", ResearchGameTests::blacksmithKeepsTheWorkCost),
            Map.entry("torchbearer", ResearchGameTests::torchbearerPlacesTorches),
            Map.entry("everlit", ResearchGameTests::everlitTorchesGainInfinity),
            Map.entry("oad1_import", ResearchGameTests::oad1GearImportsResearch),
            Map.entry("skyborne", ResearchGameTests::skyborneCombinesAnElytra),
            Map.entry("skyborne_grindstone", ResearchGameTests::skyborneSplitsAtAGrindstone),
            Map.entry("skyborne_tier_up", ResearchGameTests::skyborneTierUpsKeepTheirWings),
            Map.entry("quickfire", ResearchGameTests::quickfireSpeedsSmelting),
            Map.entry("damage_reduction", ResearchGameTests::damageReductionSoftensHits),
            Map.entry("unshaken", ResearchGameTests::unshakenIgnoresFireballBlasts),
            Map.entry("pacify", ResearchGameTests::pacifySparesBlocksFromCreepers),
            Map.entry("foresight", ResearchGameTests::foresightRevealsASecondEnchantment),
            Map.entry("everburn", ResearchGameTests::everburnLengthensFuel),
            Map.entry("soft_landing", ResearchGameTests::softLandingSparesFarmland),
            Map.entry("fletcher", ResearchGameTests::fletcherExtendsInfinity),
            Map.entry("fletcher_crossbow", ResearchGameTests::fletcherPutsInfinityOnCrossbows),
            Map.entry("worldbreaker", ResearchGameTests::worldbreakerMinesBedrock),
            Map.entry("everdraw", ResearchGameTests::everdrawCombinesInfinityAndMending),
            Map.entry("enchanted_efficiency", ResearchGameTests::enchantedEfficiencyKeepsItsVanillaLine),
            Map.entry("molten_core", ResearchGameTests::moltenCoreSprintsWhileHungry),
            Map.entry("gourmand", ResearchGameTests::gourmandSpeedsEating),
            Map.entry("siphon", ResearchGameTests::siphonPullsOrbsFromFurther),
            Map.entry("siphon_experience", ResearchGameTests::siphonBoostsExperience),
            Map.entry("harvest_experience", ResearchGameTests::harvestMultipliesWithSiphon),
            Map.entry("weightless", ResearchGameTests::weightlessMinesInTheAir),
            Map.entry("burrower", ResearchGameTests::burrowerDoublesCrawlSpeed),
            Map.entry("sleepless", ResearchGameTests::sleeplessHidesFromPhantoms),
            Map.entry("wellspring", ResearchGameTests::wellspringKeepsFarmlandWet),
            Map.entry("everstride", ResearchGameTests::everstrideStepsUpBlocks),
            Map.entry("toughness_past_twenty", ResearchGameTests::toughnessResearchCountsOnFullEternium),
            Map.entry("maxed_matchup", ResearchGameTests::maxedSwordAgainstMaxedArmor),
            Map.entry("total_defense", ResearchGameTests::totalDefenseMatchesTheDamagePipeline),
            Map.entry("prospector", ResearchGameTests::prospectorCombinesFortuneFour),
            Map.entry("mined_natural_only", ResearchGameTests::miningCountsOnlyNaturalOre),
            Map.entry("silk_touch_loop", ResearchGameTests::silkTouchLoopCountsOnce),
            Map.entry("pushed_placed_ore", ResearchGameTests::pushedPlacedOreStaysPlaced),
            Map.entry("barbed", ResearchGameTests::barbedSharpensThorns),
            Map.entry("salvage", ResearchGameTests::salvageRefundsSpentExperience),
            Map.entry("salvage_anvil", ResearchGameTests::salvageRecordsCarryThroughAnvils),
            Map.entry("combat_spear", ResearchGameTests::combatResearchCoversSpears),
            Map.entry("upgrade_gem_cost", ResearchGameTests::upgradesCostTheTiersOwnGem),
            Map.entry("upgrade_free_in_creative", ResearchGameTests::creativeUpgradesAreFree),
            Map.entry("table_use_unlocks_research", ResearchGameTests::usingATableUnlocksResearch),
            Map.entry("upgrade_locked_without_gear", ResearchGameTests::upgradesStayLockedWithoutTheirGear),
            Map.entry("upgrade_unlocked_by_gear", ResearchGameTests::carryingGearUnlocksItsUpgrades),
            Map.entry("upgrade_unlocked_by_higher_tier", ResearchGameTests::higherTierGearUnlocksLowerTierUpgrades),
            Map.entry("upgrade_relocks_when_stored", ResearchGameTests::storingGearRelocksItsUpgrades),
            Map.entry("upgrade_locked_on_server", ResearchGameTests::tableRejectsLockedUpgrades),
            Map.entry("tutorials_seen", ResearchGameTests::tutorialButtonsMarkEachTutorialSeen),
            Map.entry("maxed_sword", ResearchGameTests::maxedEterniumSwordHitsForTwentyThree),
            Map.entry("combat_tier_cap", ResearchGameTests::combatResearchStopsAtTheWeaponsTier),
            Map.entry("netherite_built_in", ResearchGameTests::netheriteBonusesAreBuiltIn),
            Map.entry("armor_cap", ResearchGameTests::armorCapRisesToTwentyThree),
            Map.entry("toughness", ResearchGameTests::toughnessResearchHardensArmor),
            Map.entry("final_damage_reduction", ResearchGameTests::finalDamageReductionAddsUpAndSkipsTheSingularity),
            Map.entry("carried_reach", ResearchGameTests::reachFollowsHeldWeaponAndCarriedTools),
            Map.entry("unshaken_momentum", ResearchGameTests::unshakenKeepsMomentumThroughFire),
            Map.entry("prune_speed", ResearchGameTests::pruneMinesLikeShears),
            Map.entry("prune_drops", ResearchGameTests::pruneDropsLeavesWhileSneaking),
            Map.entry("prune_shear", ResearchGameTests::pruneShearsAndCarves),
            Map.entry("prune_leads", ResearchGameTests::pruneCutsLeadsAndDisarmsTripwire),
            Map.entry("creative_singularity", ResearchGameTests::creativeFeedsTheSingularityFreely),
            Map.entry("bonus_ore", ResearchGameTests::bonusOreSometimesDropsAnother),
            Map.entry("collection_ore", ResearchGameTests::collectionAddsOreDrops),
            Map.entry("collection_loot", ResearchGameTests::collectionAddsMobLoot),
            Map.entry("harvest", ResearchGameTests::harvestResearchSpeedsGrowth),
            Map.entry("kinship", ResearchGameTests::kinshipBefriendsOnTheFirstTry),
            Map.entry("kinship_pets", ResearchGameTests::kinshipSparesYourPets),
            Map.entry("marksman", ResearchGameTests::marksmanDrawsFaster),
            Map.entry("molten_stride", ResearchGameTests::moltenStrideSwimsLava),
            Map.entry("pink_sapphire_ore", ResearchGameTests::pinkSapphireOreNeedsNetherite),
            Map.entry("fortune_ore_drops", ResearchGameTests::fortuneMultipliesOreDrops),
            Map.entry("second_wind", ResearchGameTests::secondWindSparesLungeHunger),
            Map.entry("molten_edge_flame", ResearchGameTests::moltenEdgeQuickensFlame),
            Map.entry("molten_crown", ResearchGameTests::moltenCrownBreaksFallingBlocks),
            Map.entry("herder", ResearchGameTests::herderTemptsFromThriceAsFar),
            Map.entry("prismatic_mending", ResearchGameTests::prismaticMendingDoublesRepair),
            Map.entry("siphon_falloff", ResearchGameTests::siphonPullFadesOverSixteenBlocks),
            Map.entry("template_bases", ResearchGameTests::previousTemplatesUpgradeIntoTheNextOne),
            Map.entry("vein_sizes", OreVeinGameTests::veinSizesSpreadUpToTheResearchedMax),
            Map.entry("air_discard", OreVeinGameTests::airDiscardLeavesExposedBlocksStone),
            Map.entry("hide_buried", OreVeinGameTests::hideBuriedKeepsSealedVeinsStone),
            Map.entry("disabled_upgrade", ResearchGameTests::aDisabledUpgradeCantBeBoughtAndDoesNothing),
            Map.entry("tier_stats", ResearchGameTests::tierStatsReachCombat));

    public Oad2NeoForgeGameTests(IEventBus eventBus) {
        eventBus.addListener(RegisterEvent.class, event -> event.register(Registries.TEST_FUNCTION,
                helper -> TESTS.forEach((name, test) -> helper.register(Constants.id(name), test))));
        eventBus.addListener(RegisterGameTestsEvent.class, event -> {
            Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(Constants.id("default"));
            TESTS.keySet().forEach(name -> event.registerTest(Constants.id(name), new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, Constants.id(name)),
                    new TestData<>(environment, Constants.id("empty"), 100, 0, true))));
        });
    }
}
