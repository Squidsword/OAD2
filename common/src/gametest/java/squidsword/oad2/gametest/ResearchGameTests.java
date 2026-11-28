package squidsword.oad2.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.Oad2ToolType;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.research.Deepdelve;
import squidsword.oad2.research.MoltenEdge;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.research.ResearchUpgrade;
import squidsword.oad2.research.Undying;

/** Loader-neutral bodies for the research GameTests. Each loader registers them under its own GameTest API. */
public final class ResearchGameTests {

    private static final BlockPos BLOCK = BlockPos.ZERO;
    private static final int UNDYING_TRIALS = 2000;

    private ResearchGameTests() {
    }

    public static void deepdelveMinesDeepslateTwiceAsFast(GameTestHelper helper) {
        helper.setBlock(BLOCK, Blocks.DEEPSLATE);
        Item blackOpal = tool(Oad2Tier.BLACK_OPAL, Oad2ToolType.PICKAXE);

        float base = progress(helper, player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, blackOpal));
        float researched = progress(helper, player(helper, research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.DEEPDELVE), EquipmentSlot.MAINHAND, blackOpal));
        float higherTier = progress(helper, player(helper, research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.DEEPDELVE), EquipmentSlot.MAINHAND,
                tool(Oad2Tier.ETERNIUM, Oad2ToolType.PICKAXE)));
        float higherTierBase = progress(helper, player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, tool(Oad2Tier.ETERNIUM, Oad2ToolType.PICKAXE)));
        float lowerTier = progress(helper, player(helper, research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.DEEPDELVE), EquipmentSlot.MAINHAND,
                tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.PICKAXE)));
        float lowerTierBase = progress(helper, player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.PICKAXE)));

        helper.assertValueEqual(researched, base * Deepdelve.SPEED, "Black Opal pickaxe on deepslate");
        helper.assertValueEqual(higherTier, higherTierBase * Deepdelve.SPEED, "Eternium pickaxe on deepslate");
        helper.assertValueEqual(lowerTier, lowerTierBase, "Pink Sapphire pickaxe on deepslate");

        helper.setBlock(BLOCK, Blocks.STONE);
        float stone = progress(helper, player(helper, research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.DEEPDELVE), EquipmentSlot.MAINHAND, blackOpal));
        float stoneBase = progress(helper, player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, blackOpal));
        helper.assertValueEqual(stone, stoneBase, "Black Opal pickaxe on stone");
        helper.succeed();
    }

    public static void moltenEdgeHitsBurningTargetsHarder(GameTestHelper helper) {
        Item sword = tool(Oad2Tier.EMPYRIUM, Oad2ToolType.SWORD);
        float base = burningPigDamage(helper, player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, sword));
        float researched = burningPigDamage(helper, player(helper, research(Oad2Tier.EMPYRIUM, ResearchUpgrade.MOLTEN_EDGE), EquipmentSlot.MAINHAND, sword));

        helper.assertTrue(Math.abs(researched - base * (1 + MoltenEdge.DAMAGE_BONUS)) < 1e-4,
                "Burning pig took " + researched + " damage, expected " + base * (1 + MoltenEdge.DAMAGE_BONUS));

        float playerBase = burningPlayerDamage(helper, player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, sword));
        float playerResearched = burningPlayerDamage(helper, player(helper, research(Oad2Tier.EMPYRIUM, ResearchUpgrade.MOLTEN_EDGE), EquipmentSlot.MAINHAND, sword));
        helper.assertTrue(Math.abs(playerResearched - playerBase * (1 + MoltenEdge.DAMAGE_BONUS)) < 1e-4,
                "Burning player took " + playerResearched + " damage, expected " + playerBase * (1 + MoltenEdge.DAMAGE_BONUS));
        helper.succeed();
    }

    /** Research Damage Reduction, 0.5% a level, counts once per OAD2 armor piece worn. */
    public static void damageReductionSoftensHits(GameTestHelper helper) {
        Item chestplate = Oad2Items.ARMOR.get(Oad2Tier.PINK_SAPPHIRE).get(ArmorType.CHESTPLATE);
        ResearchData research = ResearchData.EMPTY.upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.DAMAGE_REDUCTION)
                .upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.DAMAGE_REDUCTION);
        float base = damageTaken(helper, player(helper, ResearchData.EMPTY, EquipmentSlot.CHEST, chestplate));
        float researched = damageTaken(helper, player(helper, research, EquipmentSlot.CHEST, chestplate));

        float expected = base * (float) (1 - research.value(ResearchUpgrade.DAMAGE_REDUCTION, 0, Oad2Tier.PINK_SAPPHIRE) / 100);
        helper.assertTrue(Math.abs(researched - expected) < 1e-4, "Player took " + researched + " damage, expected " + expected);
        helper.succeed();
    }

    /** A fireball blast pushes an unprotected player, and leaves one with Empyrium leggings and the upgrade standing still. */
    @SuppressWarnings("removal")
    public static void unshakenIgnoresFireballBlasts(GameTestHelper helper) {
        Item leggings = Oad2Items.ARMOR.get(Oad2Tier.EMPYRIUM).get(ArmorType.LEGGINGS);
        double base = fireballPush(helper, ResearchData.EMPTY, leggings);
        double researched = fireballPush(helper, research(Oad2Tier.EMPYRIUM, ResearchUpgrade.UNSHAKEN), leggings);

        helper.assertTrue(base > 0.01, "An unprotected player was pushed only " + base);
        helper.assertTrue(researched < 1e-6, "An Unshaken player was pushed " + researched);
        helper.succeed();
    }

    @SuppressWarnings("removal")
    private static double fireballPush(GameTestHelper helper, ResearchData research, Item leggings) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Services.PLATFORM.setResearch(player, research);
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(leggings));
        Vec3 center = helper.absoluteVec(Vec3.atBottomCenterOf(BLOCK));
        player.snapTo(center.add(1.5, 0, 0));
        player.setDeltaMovement(Vec3.ZERO);
        helper.getLevel().explode(new LargeFireball(EntityTypes.FIREBALL, helper.getLevel()), center.x, center.y, center.z, 1, Level.ExplosionInteraction.NONE);
        double push = player.getDeltaMovement().length();
        player.connection.disconnect(Component.empty());
        return push;
    }

    private static float damageTaken(GameTestHelper helper, Player player) {
        float before = player.getHealth();
        player.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 10);
        return before - player.getHealth();
    }

    /** A totem always saves the player. The upgrade only decides whether it's used up, which happens with probability 1 - SAVE_CHANCE. */
    public static void undyingSometimesKeepsTheTotem(GameTestHelper helper) {
        GameTestStats stats = new GameTestStats(helper);
        Item eternium = Oad2Items.ARMOR.get(Oad2Tier.ETERNIUM).get(ArmorType.CHESTPLATE);
        Item mythril = Oad2Items.ARMOR.get(Oad2Tier.MYTHRIL).get(ArmorType.CHESTPLATE);

        helper.assertValueEqual(totemsKept(helper, stats, ResearchData.EMPTY, eternium, 50), 0, "totems kept without research");
        helper.assertValueEqual(totemsKept(helper, stats, research(Oad2Tier.ETERNIUM, ResearchUpgrade.UNDYING), mythril, 50), 0,
                "totems kept with a Mythril chestplate");
        int kept = totemsKept(helper, stats, research(Oad2Tier.ETERNIUM, ResearchUpgrade.UNDYING), eternium, UNDYING_TRIALS);
        stats.assertBinomial("Undying totems kept", kept, UNDYING_TRIALS, Undying.SAVE_CHANCE);
        helper.succeed();
    }

    private static int totemsKept(GameTestHelper helper, GameTestStats stats, ResearchData research, Item chestplate, int trials) {
        int kept = 0;
        for (int i = 0; i < trials; i++) {
            Player player = player(helper, research, EquipmentSlot.CHEST, chestplate);
            player.getRandom().setSeed(stats.nextSeed());
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
            player.hurtServer(helper.getLevel(), helper.getLevel().damageSources().generic(), 1000);
            if (player.isDeadOrDying()) {
                helper.fail("The totem didn't save the player");
            }
            kept += player.getMainHandItem().getCount();
        }
        return kept;
    }

    private static float burningPigDamage(GameTestHelper helper, Player attacker) {
        Pig pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, BLOCK);
        pig.igniteForSeconds(5);
        float before = pig.getHealth();
        pig.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(attacker), 4);
        float dealt = before - pig.getHealth();
        pig.discard();
        return dealt;
    }

    private static float burningPlayerDamage(GameTestHelper helper, Player attacker) {
        Player target = helper.makeMockPlayer(GameType.SURVIVAL);
        target.igniteForSeconds(5);
        float before = target.getHealth();
        target.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(attacker), 4);
        return before - target.getHealth();
    }

    private static float progress(GameTestHelper helper, Player player) {
        BlockPos pos = helper.absolutePos(BLOCK);
        BlockState state = helper.getLevel().getBlockState(pos);
        return state.getDestroyProgress(player, helper.getLevel(), pos);
    }

    private static Player player(GameTestHelper helper, ResearchData research, EquipmentSlot slot, Item item) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, research);
        player.setItemSlot(slot, new ItemStack(item));
        return player;
    }

    private static ResearchData research(Oad2Tier tier, ResearchUpgrade upgrade) {
        return ResearchData.EMPTY.upgrade(tier, upgrade);
    }

    private static Item tool(Oad2Tier tier, Oad2ToolType type) {
        return Oad2Items.TOOLS.get(tier).get(type);
    }
}
