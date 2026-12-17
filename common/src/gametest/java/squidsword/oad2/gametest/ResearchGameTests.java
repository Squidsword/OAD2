package squidsword.oad2.gametest;

import com.google.common.collect.Iterables;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.enchantment.effects.ApplyExhaustion;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import squidsword.oad2.research.Plunder;
import squidsword.oad2.research.Prospector;
import squidsword.oad2.registry.Oad2Components;
import squidsword.oad2.registry.Oad2Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.item.enchantment.effects.ChangeItemDamage;
import squidsword.oad2.research.Barbed;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.AttackRange;
import squidsword.oad2.bonus.Oad2Bonuses;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import squidsword.oad2.research.ResearchMining;
import squidsword.oad2.research.Siphon;
import squidsword.oad2.research.SignatureCollection;
import java.util.List;
import java.util.function.Consumer;
import java.util.ArrayList;
import java.util.Map;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import squidsword.oad2.Oad1Import;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAssets;
import squidsword.oad2.Constants;
import java.util.Optional;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import java.util.Set;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.Ignite;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.Oad2ToolType;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.research.Deepdelve;
import squidsword.oad2.research.Worldbreaker;
import squidsword.oad2.registry.Oad2GameRules;
import net.minecraft.world.level.gamerules.GameRules;
import squidsword.oad2.research.Defense;
import squidsword.oad2.research.MoltenEdge;
import squidsword.oad2.research.Burrower;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.research.ResearchTableMenu;
import squidsword.oad2.research.Symbiosis;
import squidsword.oad2.research.Foresight;
import squidsword.oad2.research.Quickfire;
import squidsword.oad2.research.ResearchUpgrade;
import squidsword.oad2.research.Torchbearer;
import squidsword.oad2.research.Undying;
import squidsword.oad2.research.Voidstep;
import net.neoforged.neoforge.common.ModConfigSpec;
import squidsword.oad2.config.Oad2Config;

/** Loader-neutral bodies for the research GameTests. Each loader registers them under its own GameTest API. */
public final class ResearchGameTests {

    private static final BlockPos BLOCK = BlockPos.ZERO;
    private static final int UNDYING_TRIALS = 8000;
    /** Enough to catch Bonus Ore a level off, 18% or 30%, nearly every run. */
    private static final int BONUS_ORE_TRIALS = 12_000;
    /** Enough to catch Harvest at half strength nearly every run. */
    private static final int HARVEST_TRIALS = 10_000;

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

        helper.assertValueEqual(researched, base * Oad2Config.DEEPDELVE_SPEED.get().floatValue(), "Black Opal pickaxe on deepslate");
        helper.assertValueEqual(higherTier, higherTierBase * Oad2Config.DEEPDELVE_SPEED.get().floatValue(), "Eternium pickaxe on deepslate");
        helper.assertValueEqual(lowerTier, lowerTierBase, "Pink Sapphire pickaxe on deepslate");

        helper.setBlock(BLOCK, Blocks.STONE);
        float stone = progress(helper, player(helper, research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.DEEPDELVE), EquipmentSlot.MAINHAND, blackOpal));
        float stoneBase = progress(helper, player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, blackOpal));
        helper.assertValueEqual(stone, stoneBase, "Black Opal pickaxe on stone");

        helper.setBlock(BLOCK, Blocks.OBSIDIAN);
        float obsidian = progress(helper, player(helper, research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.DEEPDELVE), EquipmentSlot.MAINHAND, blackOpal));
        float obsidianBase = progress(helper, player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, blackOpal));
        helper.assertValueEqual(obsidian, obsidianBase * Oad2Config.DEEPDELVE_SPEED.get().floatValue(), "Black Opal pickaxe on obsidian");
        helper.succeed();
    }

    /** With Worldbreaker and an Eternium pickaxe, bedrock mines like obsidian at hardness 500 and drops itself. Nothing without research or with the gamerule off. */
    public static void worldbreakerMinesBedrock(GameTestHelper helper) {
        Item eternium = tool(Oad2Tier.ETERNIUM, Oad2ToolType.PICKAXE);
        Player player = player(helper, research(Oad2Tier.ETERNIUM, ResearchUpgrade.WORLDBREAKER), EquipmentSlot.MAINHAND, eternium);
        helper.setBlock(BLOCK, Blocks.OBSIDIAN);
        float obsidian = progress(helper, player);
        helper.setBlock(BLOCK, Blocks.BEDROCK);
        helper.assertTrue(Math.abs(progress(helper, player) - obsidian * 50 / Oad2Config.WORLDBREAKER_HARDNESS.get().floatValue()) < 1e-7F, "Bedrock with Worldbreaker");
        helper.assertValueEqual(progress(helper, player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, eternium)), 0.0F, "Bedrock without research");

        GameRules rules = helper.getLevel().getGameRules();
        rules.set(Oad2GameRules.BEDROCK_BREAKING, false, helper.getLevel().getServer());
        float disabled = progress(helper, player);
        rules.set(Oad2GameRules.BEDROCK_BREAKING, true, helper.getLevel().getServer());
        helper.assertValueEqual(disabled, 0.0F, "Bedrock with the gamerule off");

        ServerPlayer miner = helper.makeMockServerPlayerInLevel();
        miner.setGameMode(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(miner, research(Oad2Tier.ETERNIUM, ResearchUpgrade.WORLDBREAKER));
        miner.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(eternium));
        miner.gameMode.destroyBlock(helper.absolutePos(BLOCK));
        miner.connection.disconnect(Component.empty());
        helper.assertBlockNotPresent(Blocks.BEDROCK, BLOCK);
        helper.assertItemEntityPresent(Items.BEDROCK);
        helper.succeed();
    }

    /** Creative players feed the Singularity without any gems. Survival players need them. */
    public static void creativeFeedsTheSingularityFreely(GameTestHelper helper) {
        ResearchData unveiled = ResearchData.EMPTY.discover(Oad2Tier.PINK_SAPPHIRE).withMaxedUpgrades(Oad2Tier.PINK_SAPPHIRE);
        helper.assertValueEqual(consumedWithoutGems(helper, GameType.CREATIVE, unveiled), 1, "Diamonds consumed in creative");
        helper.assertValueEqual(consumedWithoutGems(helper, GameType.SURVIVAL, unveiled), 0, "Diamonds consumed in survival");
        helper.succeed();
    }

    private static int consumedWithoutGems(GameTestHelper helper, GameType mode, ResearchData research) {
        Player player = helper.makeMockPlayer(mode);
        mode.updatePlayerAbilities(player.getAbilities());
        Services.PLATFORM.setResearch(player, research);
        ResearchTableMenu menu = new ResearchTableMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        menu.clickMenuButton(player, ResearchTableMenu.consumeButton(null));
        return Services.PLATFORM.getResearch(player).consumed(null);
    }

    /** A researched Mythril axe mines leaves at shears' 15 instead of 1, and harvests cobwebs. */
    public static void pruneMinesLikeShears(GameTestHelper helper) {
        Item axe = tool(Oad2Tier.MYTHRIL, Oad2ToolType.AXE);
        BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState();
        Player pruner = player(helper, research(Oad2Tier.MYTHRIL, ResearchUpgrade.PRUNE), EquipmentSlot.MAINHAND, axe);
        Player plain = player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, axe);
        pruner.setOnGround(true);
        plain.setOnGround(true);
        helper.assertValueEqual(pruner.getDestroySpeed(leaves), 15.0F, "Leaves with Prune");
        helper.assertValueEqual(plain.getDestroySpeed(leaves), 1.0F, "Leaves without research");
        helper.assertTrue(pruner.hasCorrectToolForDrops(Blocks.COBWEB.defaultBlockState()), "Prune harvests cobwebs");
        helper.assertFalse(plain.hasCorrectToolForDrops(Blocks.COBWEB.defaultBlockState()), "A plain axe doesn't harvest cobwebs");
        helper.succeed();
    }

    /** Leaves broken with a researched axe only drop as themselves while sneaking, so chopping trees still gives saplings. */
    @SuppressWarnings("removal")
    public static void pruneDropsLeavesWhileSneaking(GameTestHelper helper) {
        ServerPlayer miner = helper.makeMockServerPlayerInLevel();
        miner.setGameMode(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(miner, research(Oad2Tier.MYTHRIL, ResearchUpgrade.PRUNE));
        miner.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(tool(Oad2Tier.MYTHRIL, Oad2ToolType.AXE)));
        helper.setBlock(BLOCK, Blocks.OAK_LEAVES);
        miner.gameMode.destroyBlock(helper.absolutePos(BLOCK));
        helper.assertItemEntityNotPresent(Items.OAK_LEAVES);
        miner.setShiftKeyDown(true);
        helper.setBlock(BLOCK, Blocks.OAK_LEAVES);
        miner.gameMode.destroyBlock(helper.absolutePos(BLOCK));
        miner.connection.disconnect(Component.empty());
        helper.assertItemEntityPresent(Items.OAK_LEAVES);
        helper.succeed();
    }

    /** A researched axe shears sheep and carves pumpkins, wearing itself down as shears would. A plain axe does neither. */
    public static void pruneShearsAndCarves(GameTestHelper helper) {
        Item axe = tool(Oad2Tier.MYTHRIL, Oad2ToolType.AXE);
        helper.assertTrue(sheared(helper, research(Oad2Tier.MYTHRIL, ResearchUpgrade.PRUNE), axe), "Sheep with Prune");
        helper.assertFalse(sheared(helper, ResearchData.EMPTY, axe), "Sheep without research");

        Player pruner = player(helper, research(Oad2Tier.MYTHRIL, ResearchUpgrade.PRUNE), EquipmentSlot.MAINHAND, axe);
        helper.setBlock(BLOCK, Blocks.PUMPKIN);
        BlockPos pos = helper.absolutePos(BLOCK);
        helper.getLevel().getBlockState(pos).useItemOn(pruner.getMainHandItem(), helper.getLevel(), pruner, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false));
        helper.assertBlockPresent(Blocks.CARVED_PUMPKIN, BLOCK);
        helper.assertValueEqual(pruner.getMainHandItem().getDamageValue(), 1, "Axe wear from carving");
        helper.succeed();
    }

    /** A researched axe cuts a cow's lead and disarms tripwire it breaks. */
    public static void pruneCutsLeadsAndDisarmsTripwire(GameTestHelper helper) {
        Player pruner = player(helper, research(Oad2Tier.MYTHRIL, ResearchUpgrade.PRUNE), EquipmentSlot.MAINHAND, tool(Oad2Tier.MYTHRIL, Oad2ToolType.AXE));
        Cow cow = helper.spawn(EntityTypes.COW, BLOCK.above());
        cow.setLeashedTo(pruner, true);
        pruner.interactOn(cow, InteractionHand.MAIN_HAND, cow.position());
        helper.assertFalse(cow.isLeashed(), "Cow still leashed");

        helper.setBlock(BLOCK, Blocks.TRIPWIRE);
        BlockPos pos = helper.absolutePos(BLOCK);
        BlockState tripwire = helper.getLevel().getBlockState(pos);
        tripwire.getBlock().playerWillDestroy(helper.getLevel(), pos, tripwire, pruner);
        helper.assertTrue(helper.getLevel().getBlockState(pos).getValue(TripWireBlock.DISARMED), "Tripwire disarmed");
        helper.succeed();
    }

    private static boolean sheared(GameTestHelper helper, ResearchData research, Item axe) {
        Sheep sheep = helper.spawn(EntityTypes.SHEEP, BLOCK.above());
        Player player = player(helper, research, EquipmentSlot.MAINHAND, axe);
        player.interactOn(sheep, InteractionHand.MAIN_HAND, sheep.position());
        boolean sheared = sheep.isSheared();
        sheep.discard();
        return sheared;
    }

    /** Four seconds of Fire Aspect I burn a pig 4 times, or 5 when lit by a researched Empyrium sword: every 14 ticks instead of 20. */
    public static void moltenEdgeQuickensFireAspect(GameTestHelper helper) {
        Item sword = tool(Oad2Tier.EMPYRIUM, Oad2ToolType.SWORD);
        Pig plain = ignitedPig(helper, player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, sword), sword);
        Pig molten = ignitedPig(helper, player(helper, research(Oad2Tier.EMPYRIUM, ResearchUpgrade.MOLTEN_EDGE), EquipmentSlot.MAINHAND, sword), sword);
        float full = plain.getMaxHealth();
        helper.runAfterDelay(85, () -> {
            helper.assertValueEqual(full - plain.getHealth(), 4.0F, "Vanilla Fire Aspect burn damage");
            helper.assertValueEqual(full - molten.getHealth(), 5.0F, "Molten Edge burn damage");
            helper.succeed();
        });
    }

    /** A Flame arrow from a researched shooter passes Molten Edge's faster fire to what it hits. */
    public static void moltenEdgeQuickensFlame(GameTestHelper helper) {
        helper.assertFalse(flameArrowHits(helper, ResearchData.EMPTY), "Flame arrow without research");
        helper.assertTrue(flameArrowHits(helper, research(Oad2Tier.EMPYRIUM, ResearchUpgrade.MOLTEN_EDGE)), "Flame arrow with Molten Edge");
        helper.succeed();
    }

    private static boolean flameArrowHits(GameTestHelper helper, ResearchData research) {
        Player shooter = player(helper, research, EquipmentSlot.MAINHAND, Items.BOW);
        Pig pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, BLOCK);
        Arrow arrow = new Arrow(helper.getLevel(), shooter, new ItemStack(Items.ARROW), shooter.getMainHandItem());
        new Ignite(LevelBasedValue.constant(100)).apply(helper.getLevel(), 1, new EnchantedItemInUse(shooter.getMainHandItem(), EquipmentSlot.MAINHAND, shooter), arrow, arrow.position());
        try {
            Method onHitEntity = AbstractArrow.class.getDeclaredMethod("onHitEntity", EntityHitResult.class);
            onHitEntity.setAccessible(true);
            onHitEntity.invoke(arrow, new EntityHitResult(pig));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        return ((MoltenEdge.Burning) pig).oad2$isMoltenBurning();
    }

    /**
     * Voidstep shields a player in Black Opal boots or better. A mock player's connection rejects the pearl teleport, so this checks the gate,
     * and loading ThrownEnderpearl proves the landing-damage mixin applied.
     */
    public static void voidstepCushionsEnderPearls(GameTestHelper helper) {
        new ThrownEnderpearl(EntityTypes.ENDER_PEARL, helper.getLevel());
        ResearchData voidstep = research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.VOIDSTEP);
        for (Oad2Tier tier : Oad2Tier.values()) {
            Item boots = Oad2Items.ARMOR.get(tier).get(ArmorType.BOOTS);
            boolean expected = tier.ordinal() >= Oad2Tier.BLACK_OPAL.ordinal();
            helper.assertValueEqual(Voidstep.protects(player(helper, voidstep, EquipmentSlot.FEET, boots)), expected, tier.id() + " boots with Voidstep");
            helper.assertFalse(Voidstep.protects(player(helper, ResearchData.EMPTY, EquipmentSlot.FEET, boots)), tier.id() + " boots without research");
        }
        helper.succeed();
    }

    /** Repairing a sword whose prior work costs 39 levels is "Too Expensive!", unless Limitless is researched under Eternium leggings. */
    public static void limitlessLiftsTheAnvilCap(GameTestHelper helper) {
        ResearchData limitless = research(Oad2Tier.ETERNIUM, ResearchUpgrade.LIMITLESS);
        Item eternium = Oad2Items.ARMOR.get(Oad2Tier.ETERNIUM).get(ArmorType.LEGGINGS);
        helper.assertFalse(anvilRepairs(helper, ResearchData.EMPTY, eternium, Oad2Tier.EMPYRIUM), "Repair without research");
        helper.assertTrue(anvilRepairs(helper, limitless, eternium, Oad2Tier.EMPYRIUM), "Empyrium sword repair with Limitless");
        helper.assertFalse(anvilRepairs(helper, limitless, Oad2Items.ARMOR.get(Oad2Tier.EMPYRIUM).get(ArmorType.LEGGINGS), Oad2Tier.EMPYRIUM),
                "Limitless under Empyrium leggings");
        helper.succeed();
    }

    private static boolean anvilRepairs(GameTestHelper helper, ResearchData research, Item leggings, Oad2Tier tier) {
        Player player = player(helper, research, EquipmentSlot.LEGS, leggings);
        AnvilMenu anvil = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        ItemStack worn = new ItemStack(tool(tier, Oad2ToolType.SWORD));
        worn.setDamageValue(100);
        worn.set(DataComponents.REPAIR_COST, 39);
        anvil.getSlot(0).set(worn);
        anvil.getSlot(1).set(new ItemStack(tool(tier, Oad2ToolType.SWORD)));
        anvil.createResult();
        return anvil.getCost() >= 40 && anvil.getSlot(2).hasItem();
    }

    /** With Bowyer, string repairs a damaged bow or crossbow at an anvil. */
    public static void bowyerRepairsWithString(GameTestHelper helper) {
        ResearchData bowyer = research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.BOWYER);
        helper.assertTrue(repairedWithString(helper, bowyer, Items.BOW), "Bow repair with Bowyer");
        helper.assertTrue(repairedWithString(helper, bowyer, Items.CROSSBOW), "Crossbow repair with Bowyer");
        helper.assertFalse(repairedWithString(helper, ResearchData.EMPTY, Items.BOW), "Bow repair without research");
        helper.succeed();
    }

    private static boolean repairedWithString(GameTestHelper helper, ResearchData research, Item weapon) {
        Player player = player(helper, research, EquipmentSlot.MAINHAND, weapon);
        AnvilMenu anvil = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        ItemStack bow = new ItemStack(weapon);
        bow.setDamageValue(200);
        anvil.getSlot(0).set(bow);
        anvil.getSlot(1).set(new ItemStack(Items.STRING, 4));
        anvil.createResult();
        return anvil.getSlot(2).getItem().getDamageValue() < 200 && anvil.getSlot(2).hasItem();
    }

    /** With Blacksmith under Black Opal leggings, anvil work that leaves the enchantments alone keeps the prior work cost. Adding an enchantment still raises it. */
    public static void blacksmithKeepsTheWorkCost(GameTestHelper helper) {
        ResearchData blacksmith = research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.BLACKSMITH);
        Item leggings = Oad2Items.ARMOR.get(Oad2Tier.BLACK_OPAL).get(ArmorType.LEGGINGS);
        Item sword = tool(Oad2Tier.EMPYRIUM, Oad2ToolType.SWORD);
        ItemStack gem = new ItemStack(Oad2Items.MATERIALS.get(Oad2Tier.EMPYRIUM));
        helper.assertValueEqual(repairCostAfter(helper, blacksmith, leggings, sword, gem), 3, "Material repair with Blacksmith");
        helper.assertValueEqual(repairCostAfter(helper, ResearchData.EMPTY, leggings, sword, gem), 7, "Material repair without research");
        helper.assertValueEqual(repairCostAfter(helper, blacksmith, Oad2Items.ARMOR.get(Oad2Tier.PINK_SAPPHIRE).get(ArmorType.LEGGINGS), sword, gem), 7,
                "Blacksmith under Pink Sapphire leggings");
        helper.assertValueEqual(repairCostAfter(helper, blacksmith, leggings, sword, new ItemStack(sword)), 3, "Combining two swords with Blacksmith");
        ItemStack sharp = new ItemStack(sword);
        sharp.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 1);
        helper.assertValueEqual(repairCostAfter(helper, blacksmith, leggings, sword, sharp), 7, "Combining in Sharpness with Blacksmith");
        helper.succeed();
    }

    private static int repairCostAfter(GameTestHelper helper, ResearchData research, Item leggings, Item item, ItemStack addition) {
        Player player = player(helper, research, EquipmentSlot.LEGS, leggings);
        AnvilMenu anvil = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        ItemStack worn = new ItemStack(item);
        worn.setDamageValue(100);
        worn.set(DataComponents.REPAIR_COST, 3);
        anvil.getSlot(0).set(worn);
        anvil.getSlot(1).set(addition);
        anvil.createResult();
        return anvil.getSlot(2).getItem().getOrDefault(DataComponents.REPAIR_COST, 0);
    }

    /** Two Fortune III pickaxes or books make Fortune IV with Prospector, not without it or on a diamond pickaxe. A Fortune IV book keeps its level for anyone. */
    public static void prospectorCombinesFortuneFour(GameTestHelper helper) {
        ResearchData prospector = research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.PROSPECTOR);
        Item pinkSapphire = tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.PICKAXE);
        helper.assertValueEqual(combinedFortune(helper, ResearchData.EMPTY, pinkSapphire), 3, "Fortune without research");
        helper.assertValueEqual(combinedFortune(helper, prospector, pinkSapphire), Oad2Config.PROSPECTOR_MAX_FORTUNE.get(), "Fortune with Prospector");
        helper.assertValueEqual(combinedFortune(helper, prospector, Items.DIAMOND_PICKAXE), 3, "Fortune on a diamond pickaxe");
        helper.assertValueEqual(combinedFortune(helper, prospector, Items.ENCHANTED_BOOK), Oad2Config.PROSPECTOR_MAX_FORTUNE.get(), "Fortune on books with Prospector");
        helper.assertValueEqual(combinedFortune(helper, ResearchData.EMPTY, Items.ENCHANTED_BOOK), 3, "Fortune on books without research");
        helper.assertValueEqual(anvilFortune(helper, ResearchData.EMPTY, new ItemStack(Items.DIAMOND_PICKAXE), fortuneBook(helper, Oad2Config.PROSPECTOR_MAX_FORTUNE.get())),
                Oad2Config.PROSPECTOR_MAX_FORTUNE.get(), "A Fortune IV book on a diamond pickaxe, without research");
        helper.succeed();
    }

    /** Two Looting III Empyrium swords make Looting IV with Plunder, not without it or on a diamond sword. A Looting IV book keeps its level for anyone. */
    public static void plunderCombinesLootingFour(GameTestHelper helper) {
        ResearchData plunder = research(Oad2Tier.EMPYRIUM, ResearchUpgrade.PLUNDER);
        Item empyrium = tool(Oad2Tier.EMPYRIUM, Oad2ToolType.SWORD);
        helper.assertValueEqual(combinedLooting(helper, ResearchData.EMPTY, looted(helper, empyrium, 3)), 3, "Looting without research");
        helper.assertValueEqual(combinedLooting(helper, plunder, looted(helper, empyrium, 3)), Oad2Config.PLUNDER_MAX_LOOTING.get(), "Looting with Plunder");
        helper.assertValueEqual(combinedLooting(helper, plunder, looted(helper, Items.DIAMOND_SWORD, 3)), 3, "Looting on a diamond sword");
        helper.assertValueEqual(lootingAfter(helper, ResearchData.EMPTY, new ItemStack(Items.DIAMOND_SWORD), lootingBook(helper, Oad2Config.PLUNDER_MAX_LOOTING.get())),
                Oad2Config.PLUNDER_MAX_LOOTING.get(), "A Looting IV book on a diamond sword, without research");
        helper.succeed();
    }

    private static int combinedLooting(GameTestHelper helper, ResearchData research, ItemStack sword) {
        return lootingAfter(helper, research, sword, sword.copy());
    }

    private static ItemStack looted(GameTestHelper helper, Item item, int level) {
        ItemStack stack = new ItemStack(item);
        stack.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING), level);
        return stack;
    }

    private static ItemStack lootingBook(GameTestHelper helper, int level) {
        return EnchantmentHelper.createBook(new EnchantmentInstance(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING), level));
    }

    private static int lootingAfter(GameTestHelper helper, ResearchData research, ItemStack left, ItemStack right) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, research);
        AnvilMenu anvil = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        anvil.getSlot(0).set(left);
        anvil.getSlot(1).set(right);
        anvil.createResult();
        var looting = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
        return EnchantmentHelper.getEnchantmentsForCrafting(anvil.getSlot(2).getItem()).getLevel(looting);
    }

    private static int combinedFortune(GameTestHelper helper, ResearchData research, Item item) {
        ItemStack left = item == Items.ENCHANTED_BOOK ? fortuneBook(helper, 3) : fortuned(helper, item);
        ItemStack right = item == Items.ENCHANTED_BOOK ? fortuneBook(helper, 3) : fortuned(helper, item);
        return anvilFortune(helper, research, left, right);
    }

    private static ItemStack fortuned(GameTestHelper helper, Item item) {
        ItemStack stack = new ItemStack(item);
        stack.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE), 3);
        return stack;
    }

    private static ItemStack fortuneBook(GameTestHelper helper, int level) {
        return EnchantmentHelper.createBook(new EnchantmentInstance(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE), level));
    }

    private static int anvilFortune(GameTestHelper helper, ResearchData research, ItemStack left, ItemStack right) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, research);
        AnvilMenu anvil = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        anvil.getSlot(0).set(left);
        anvil.getSlot(1).set(right);
        anvil.createResult();
        ItemStack result = anvil.getSlot(2).getItem();
        var fortune = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        return EnchantmentHelper.getEnchantmentsForCrafting(result).getLevel(fortune);
    }

    /** OAD1's Netherite Opal loads as Black Opal, joining with it maxes Pink Sapphire and Black Opal, and Unbreakable comes off once it's in the inventory. */
    public static void oad1GearImportsResearch(GameTestHelper helper) {
        Item sword = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("oresabovediamonds", "netherite_opal_sword"));
        helper.assertTrue(sword == Oad2Items.TOOLS.get(Oad2Tier.BLACK_OPAL).get(Oad2ToolType.SWORD), "Netherite Opal Sword aliased to Black Opal");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(sword);
        stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        player.getEnderChestInventory().setItem(0, stack);
        Oad1Import.onJoin(player);
        ResearchData research = Services.PLATFORM.getResearch(player);
        helper.assertTrue(research.isMaxed(Oad2Tier.PINK_SAPPHIRE) && research.isMaxed(Oad2Tier.BLACK_OPAL), "Both tiers maxed");
        helper.assertTrue(research.mined(Oad2Tier.BLACK_OPAL) == 128 && research.mined(Oad2Tier.MYTHRIL) == 64, "Mined counts");
        helper.assertTrue(research.isUnlockable(Oad2Tier.MYTHRIL), "Mythril up next");
        player.getInventory().setItem(0, stack);
        player.getInventory().tick();
        helper.assertFalse(stack.has(DataComponents.UNBREAKABLE), "Unbreakable stripped");
        helper.succeed();
    }

    /** An Elytra combines into a researched Aetherite chestplate or better at an anvil, adding the glider; a winged chestplate can't take another. */
    public static void skyborneCombinesAnElytra(GameTestHelper helper) {
        ResearchData skyborne = research(Oad2Tier.AETHERITE, ResearchUpgrade.SKYBORNE);
        ItemStack aetherite = anvilWithElytra(helper, skyborne, new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.AETHERITE).get(ArmorType.CHESTPLATE)));
        helper.assertTrue(aetherite.has(DataComponents.GLIDER), "Aetherite chestplate with Skyborne");
        helper.assertTrue(anvilWithElytra(helper, ResearchData.EMPTY, new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.AETHERITE).get(ArmorType.CHESTPLATE))).isEmpty(),
                "Aetherite chestplate without research");
        helper.assertTrue(anvilWithElytra(helper, skyborne, new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.EMPYRIUM).get(ArmorType.CHESTPLATE))).has(DataComponents.GLIDER),
                "Empyrium chestplate with Skyborne");
        helper.assertTrue(anvilWithElytra(helper, skyborne, new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.MYTHRIL).get(ArmorType.CHESTPLATE))).isEmpty(),
                "Mythril chestplate with Skyborne");
        helper.assertTrue(anvilWithElytra(helper, skyborne, aetherite).isEmpty(), "Already winged chestplate");
        helper.succeed();
    }

    private static ItemStack anvilWithElytra(GameTestHelper helper, ResearchData research, ItemStack chestplate) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, research);
        AnvilMenu anvil = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        anvil.getSlot(0).set(chestplate);
        anvil.getSlot(1).set(new ItemStack(Items.ELYTRA));
        anvil.createResult();
        return anvil.getSlot(2).getItem();
    }

    /** A grindstone splits the Elytra back out of a winged chestplate, keeping its enchantments, name and damage. */
    public static void skyborneSplitsAtAGrindstone(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack chestplate = new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.AETHERITE).get(ArmorType.CHESTPLATE));
        chestplate.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION), 4);
        chestplate.set(DataComponents.CUSTOM_NAME, Component.literal("Wings"));
        chestplate.setDamageValue(10);
        GrindstoneMenu grindstone = new GrindstoneMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        grindstone.getSlot(1).set(anvilWithElytra(helper, research(Oad2Tier.AETHERITE, ResearchUpgrade.SKYBORNE), chestplate));
        ItemStack split = grindstone.getSlot(2).getItem();
        helper.assertFalse(split.has(DataComponents.GLIDER), "Split chestplate glides");
        helper.assertValueEqual(split.get(DataComponents.EQUIPPABLE), chestplate.get(DataComponents.EQUIPPABLE), "Split chestplate equippable");
        helper.assertTrue(split.isEnchanted(), "Split chestplate keeps its enchantments");
        helper.assertValueEqual(split.getHoverName(), chestplate.getHoverName(), "Split chestplate name");
        helper.assertValueEqual(split.getDamageValue(), 10, "Split chestplate damage");
        grindstone.getSlot(2).onTake(player, split);
        helper.assertTrue(player.getInventory().contains(stack -> stack.is(Items.ELYTRA)), "Elytra handed back");
        helper.assertTrue(grindstone.getSlot(1).getItem().isEmpty(), "Grindstone input consumed");
        helper.succeed();
    }

    /** Smithing a winged Aetherite chestplate up to Empyrium shows Empyrium's wings. */
    public static void skyborneTierUpsKeepTheirWings(GameTestHelper helper) {
        ItemStack winged = anvilWithElytra(helper, research(Oad2Tier.AETHERITE, ResearchUpgrade.SKYBORNE),
                new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.AETHERITE).get(ArmorType.CHESTPLATE)));
        SmithingMenu smithing = new SmithingMenu(0, helper.makeMockPlayer(GameType.SURVIVAL).getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        smithing.getSlot(0).set(new ItemStack(Oad2Items.UPGRADE_TEMPLATES.get(Oad2Tier.EMPYRIUM)));
        smithing.getSlot(1).set(winged);
        smithing.getSlot(2).set(new ItemStack(Oad2Items.MATERIALS.get(Oad2Tier.EMPYRIUM)));
        ItemStack empyrium = smithing.getSlot(3).getItem();
        helper.assertTrue(empyrium.has(DataComponents.GLIDER), "Tiered-up chestplate glides");
        helper.assertValueEqual(empyrium.get(DataComponents.EQUIPPABLE).assetId(), Optional.of(ResourceKey.create(EquipmentAssets.ROOT_ID, Constants.id("empyrium_winged"))),
                "Tiered-up chestplate wings");
        helper.succeed();
    }

    /**
     * Middle-clicking with a researched Pink Sapphire pickaxe places a torch from deep in the inventory, for free with Everlit on an Empyrium one, even with no
     * torches carried. Without the research it does nothing.
     */
    public static void torchbearerPlacesTorches(GameTestHelper helper) {
        Item pinkSapphire = tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.PICKAXE);
        Item empyrium = tool(Oad2Tier.EMPYRIUM, Oad2ToolType.PICKAXE);
        ResearchData torchbearer = research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.TORCHBEARER);
        ResearchData everlit = torchbearer.upgrade(Oad2Tier.EMPYRIUM, ResearchUpgrade.EVERLIT);
        helper.assertValueEqual(torchesLeft(helper, ResearchData.EMPTY, pinkSapphire), 5, "Unresearched torches");
        helper.assertBlockPresent(Blocks.AIR, BLOCK.above());
        helper.assertValueEqual(torchesLeft(helper, torchbearer, pinkSapphire), 4, "Torchbearer torches");
        helper.assertBlockPresent(Blocks.TORCH, BLOCK.above());
        helper.assertValueEqual(torchesLeft(helper, everlit, pinkSapphire), 4, "Everlit with a Pink Sapphire pickaxe");
        helper.assertValueEqual(torchesLeft(helper, everlit, empyrium), 5, "Everlit with an Empyrium pickaxe");
        helper.assertBlockPresent(Blocks.TORCH, BLOCK.above());
        torchesLeft(helper, everlit, empyrium, 0);
        helper.assertBlockPresent(Blocks.TORCH, BLOCK.above());
        helper.succeed();
    }

    /** With Everlit and an Empyrium pickaxe carried, a torch placed by hand isn't used up and drops nothing when broken. A normal torch still drops. */
    public static void everlitTorchesGainInfinity(GameTestHelper helper) {
        ResearchData everlit = research(Oad2Tier.EMPYRIUM, ResearchUpgrade.EVERLIT);
        helper.setBlock(BLOCK, Blocks.STONE);
        helper.assertValueEqual(placeAndBreakTorch(helper, everlit), 5, "Everlit torches after placing");
        helper.assertItemEntityNotPresent(Items.TORCH);
        helper.assertValueEqual(placeAndBreakTorch(helper, ResearchData.EMPTY), 4, "Plain torches after placing");
        helper.assertItemEntityPresent(Items.TORCH);
        helper.succeed();
    }

    private static int placeAndBreakTorch(GameTestHelper helper, ResearchData research) {
        helper.killAllEntitiesOfClass(ItemEntity.class);
        Player player = player(helper, research, EquipmentSlot.MAINHAND, Items.TORCH);
        ItemStack torches = player.getMainHandItem();
        torches.setCount(5);
        player.getInventory().setItem(20, new ItemStack(tool(Oad2Tier.EMPYRIUM, Oad2ToolType.PICKAXE)));
        player.setXRot(90);
        helper.placeAt(player, torches, BLOCK, Direction.UP);
        helper.assertBlockPresent(Blocks.TORCH, BLOCK.above());
        helper.getLevel().destroyBlock(helper.absolutePos(BLOCK.above()), true);
        return torches.getCount();
    }

    private static int torchesLeft(GameTestHelper helper, ResearchData research, Item pickaxe) {
        return torchesLeft(helper, research, pickaxe, 5);
    }

    private static int torchesLeft(GameTestHelper helper, ResearchData research, Item pickaxe, int carried) {
        helper.setBlock(BLOCK, Blocks.STONE);
        helper.setBlock(BLOCK.above(), Blocks.AIR);
        Player player = player(helper, research, EquipmentSlot.MAINHAND, pickaxe);
        ItemStack torches = new ItemStack(Items.TORCH, carried);
        player.getInventory().setItem(20, torches);
        Vec3 feet = Vec3.atBottomCenterOf(helper.absolutePos(BLOCK.above()));
        player.snapTo(feet.x, feet.y, feet.z, 0, 90);
        Torchbearer.pick(player);
        return torches.getCount();
    }

    /** Raw iron placed through the furnace screen by a researched player in Black Opal leggings takes 143 ticks instead of 200. */
    public static void quickfireSpeedsSmelting(GameTestHelper helper) {
        Item leggings = Oad2Items.ARMOR.get(Oad2Tier.BLACK_OPAL).get(ArmorType.LEGGINGS);
        helper.assertValueEqual(cookTime(helper, ResearchData.EMPTY, leggings), 200, "Unresearched smelt time");
        helper.assertValueEqual(cookTime(helper, research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.QUICKFIRE), leggings), Quickfire.cookTime(200), "Quickfire smelt time");
        helper.succeed();
    }

    private static int cookTime(GameTestHelper helper, ResearchData research, Item leggings) {
        helper.setBlock(BLOCK, Blocks.AIR);
        helper.setBlock(BLOCK, Blocks.FURNACE);
        AbstractFurnaceBlockEntity furnace = helper.getBlockEntity(BLOCK, AbstractFurnaceBlockEntity.class);
        Player player = player(helper, research, EquipmentSlot.LEGS, leggings);
        player.containerMenu = furnace.createMenu(1, player.getInventory(), player);
        furnace.setItem(0, new ItemStack(Items.RAW_IRON));
        try {
            Field total = AbstractFurnaceBlockEntity.class.getDeclaredField("cookingTotalTime");
            total.setAccessible(true);
            return total.getInt(furnace);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** At a fully booked enchanting table, Foresight under a Pink Sapphire helmet names a second enchantment, even for a vanilla sword. */
    public static void foresightRevealsASecondEnchantment(GameTestHelper helper) {
        BlockPos table = new BlockPos(3, 1, 3);
        helper.setBlock(table, Blocks.ENCHANTING_TABLE);
        EnchantingTableBlock.BOOKSHELF_OFFSETS.forEach(offset -> helper.setBlock(table.offset(offset), Blocks.BOOKSHELF));
        Foresight.Clues plain = enchant(helper, table, ResearchData.EMPTY, Items.IRON_SWORD);
        Foresight.Clues foresight = enchant(helper, table, research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.FORESIGHT), Items.IRON_SWORD);
        EnchantmentMenu menu = (EnchantmentMenu) foresight;
        for (int option = 0; option < 3; option++) {
            helper.assertValueEqual(plain.oad2$secondClue(option), -1, "Unresearched second clue " + option);
            helper.assertTrue(foresight.oad2$secondClue(option) != menu.enchantClue[option], "Second clue repeats the first on option " + option);
        }
        helper.assertTrue(foresight.oad2$secondClue(2) >= 0, "Foresight revealed nothing for the 30 level option");
        helper.succeed();
    }

    private static Foresight.Clues enchant(GameTestHelper helper, BlockPos table, ResearchData research, Item item) {
        Player player = player(helper, research, EquipmentSlot.HEAD, Oad2Items.ARMOR.get(Oad2Tier.PINK_SAPPHIRE).get(ArmorType.HELMET));
        EnchantmentMenu menu = new EnchantmentMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(table)));
        menu.getSlot(0).set(new ItemStack(item));
        return (Foresight.Clues) menu;
    }

    /** Coal placed through the furnace screen by a researched player in a Pink Sapphire chestplate burns 2240 ticks instead of 1600. */
    public static void everburnLengthensFuel(GameTestHelper helper) {
        Item chestplate = Oad2Items.ARMOR.get(Oad2Tier.PINK_SAPPHIRE).get(ArmorType.CHESTPLATE);
        helper.assertValueEqual(burnTime(helper, ResearchData.EMPTY, chestplate), 1600, "Unresearched coal burn time");
        helper.assertValueEqual(burnTime(helper, research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.EVERBURN), chestplate), 2240, "Everburn coal burn time");
        helper.succeed();
    }

    private static int burnTime(GameTestHelper helper, ResearchData research, Item chestplate) {
        helper.setBlock(BLOCK, Blocks.AIR);
        helper.setBlock(BLOCK, Blocks.FURNACE);
        AbstractFurnaceBlockEntity furnace = helper.getBlockEntity(BLOCK, AbstractFurnaceBlockEntity.class);
        Player player = player(helper, research, EquipmentSlot.CHEST, chestplate);
        player.containerMenu = furnace.createMenu(1, player.getInventory(), player);
        furnace.setItem(0, new ItemStack(Items.RAW_IRON));
        furnace.setItem(1, new ItemStack(Items.COAL));
        BlockPos pos = helper.absolutePos(BLOCK);
        AbstractFurnaceBlockEntity.serverTick(helper.getLevel(), pos, helper.getLevel().getBlockState(pos), furnace);
        return furnaceField(furnace, "litTotalTime");
    }

    private static int furnaceField(AbstractFurnaceBlockEntity furnace, String name) {
        try {
            Field field = AbstractFurnaceBlockEntity.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.getInt(furnace);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** A hard landing tramples farmland, unless Soft Landing is researched under Aetherite boots. */
    public static void softLandingSparesFarmland(GameTestHelper helper) {
        ResearchData softLanding = research(Oad2Tier.AETHERITE, ResearchUpgrade.SOFT_LANDING);
        helper.assertTrue(tramples(helper, ResearchData.EMPTY, false), "Aetherite boots without research");
        helper.assertFalse(tramples(helper, softLanding, false), "Soft Landing under Aetherite boots");
        helper.assertTrue(tramples(helper, ResearchData.EMPTY, true), "Mount without research");
        helper.assertFalse(tramples(helper, softLanding, true), "Mount under a Soft Landing rider");
        helper.succeed();
    }

    private static boolean tramples(GameTestHelper helper, ResearchData research, boolean mounted) {
        helper.setBlock(BLOCK, Blocks.FARMLAND);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, research);
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.AETHERITE).get(ArmorType.BOOTS)));
        Entity lander = player;
        if (mounted) {
            lander = helper.spawn(EntityTypes.PIG, BLOCK.above());
            player.startRiding(lander, true, false);
        }
        BlockPos pos = helper.absolutePos(BLOCK);
        Blocks.FARMLAND.fallOn(helper.getLevel(), helper.getLevel().getBlockState(pos), pos, lander, 10);
        lander.discard();
        return !helper.getLevel().getBlockState(pos).is(Blocks.FARMLAND);
    }

    /** An Infinity bow keeps tipped arrows with Fletcher; otherwise each shot uses one up. */
    public static void fletcherExtendsInfinity(GameTestHelper helper) {
        ResearchData fletcher = research(Oad2Tier.AETHERITE, ResearchUpgrade.FLETCHER);
        helper.assertValueEqual(arrowsLeft(helper, ResearchData.EMPTY, true, Items.TIPPED_ARROW), 4, "Tipped arrows without research");
        helper.assertValueEqual(arrowsLeft(helper, fletcher, true, Items.TIPPED_ARROW), 5, "Tipped arrows with Fletcher");
        helper.assertValueEqual(arrowsLeft(helper, fletcher, true, Items.SPECTRAL_ARROW), 5, "Spectral arrows with Fletcher");
        helper.assertValueEqual(arrowsLeft(helper, fletcher, false, Items.TIPPED_ARROW), 4, "Tipped arrows with Fletcher but no Infinity");
        helper.succeed();
    }

    /** An Infinity bow takes a Mending book at an anvil with Everdraw, not without it. */
    public static void everdrawCombinesInfinityAndMending(GameTestHelper helper) {
        helper.assertFalse(bowTakesMending(helper, ResearchData.EMPTY), "Mending without research");
        helper.assertTrue(bowTakesMending(helper, research(Oad2Tier.ETERNIUM, ResearchUpgrade.EVERDRAW)), "Mending with Everdraw");
        helper.succeed();
    }

    private static boolean bowTakesMending(GameTestHelper helper, ResearchData research) {
        Player player = player(helper, research, EquipmentSlot.MAINHAND, Items.AIR);
        var enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(enchantments.getOrThrow(Enchantments.INFINITY), 1);
        AnvilMenu anvil = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        anvil.getSlot(0).set(bow);
        anvil.getSlot(1).set(EnchantmentHelper.createBook(new EnchantmentInstance(enchantments.getOrThrow(Enchantments.MENDING), 1)));
        anvil.createResult();
        return EnchantmentHelper.getEnchantmentsForCrafting(anvil.getSlot(2).getItem()).getLevel(enchantments.getOrThrow(Enchantments.MENDING)) > 0;
    }

    /** Excavation's +1 gets its own research line, and an Efficiency II enchantment keeps its separate vanilla +5 line. */
    public static void enchantedEfficiencyKeepsItsVanillaLine(GameTestHelper helper) {
        Player player = player(helper, research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.EXCAVATION), EquipmentSlot.MAINHAND, Items.AIR);
        ItemStack pickaxe = new ItemStack(tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.PICKAXE));
        pickaxe.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.EFFICIENCY), 2);
        List<String> lines = pickaxe.getTooltipLines(Item.TooltipContext.of(helper.getLevel()), player, TooltipFlag.NORMAL).stream().map(line -> line.getString().trim()).toList();
        helper.assertTrue(lines.contains("+5 Mining Efficiency"), "No vanilla Efficiency II line in " + lines);
        helper.assertTrue(lines.stream().anyMatch(line -> line.endsWith("+1 Efficiency") || line.equals("+1 Mining Efficiency")), "No researched +1 line in " + lines);
        helper.succeed();
    }

    /** With Fletcher, an Infinity book goes on a crossbow at an anvil. */
    public static void fletcherPutsInfinityOnCrossbows(GameTestHelper helper) {
        helper.assertTrue(crossbowTakesInfinity(helper, research(Oad2Tier.AETHERITE, ResearchUpgrade.FLETCHER)), "Infinity on a crossbow with Fletcher");
        helper.assertFalse(crossbowTakesInfinity(helper, ResearchData.EMPTY), "Infinity on a crossbow without research");
        helper.succeed();
    }

    private static boolean crossbowTakesInfinity(GameTestHelper helper, ResearchData research) {
        Player player = player(helper, research, EquipmentSlot.MAINHAND, Items.CROSSBOW);
        AnvilMenu anvil = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        var infinity = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.INFINITY);
        anvil.getSlot(0).set(new ItemStack(Items.CROSSBOW));
        anvil.getSlot(1).set(EnchantmentHelper.createBook(new EnchantmentInstance(infinity, 1)));
        anvil.createResult();
        return EnchantmentHelper.getItemEnchantmentLevel(infinity, anvil.getSlot(2).getItem()) > 0;
    }

    private static int arrowsLeft(GameTestHelper helper, ResearchData research, boolean infinity, Item arrow) {
        Player player = player(helper, research, EquipmentSlot.MAINHAND, Items.BOW);
        ItemStack bow = new ItemStack(Items.BOW);
        if (infinity) {
            bow.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.INFINITY), 1);
        }
        ItemStack arrows = new ItemStack(arrow, 5);
        try {
            Method useAmmo = ProjectileWeaponItem.class.getDeclaredMethod("useAmmo", ItemStack.class, ItemStack.class, LivingEntity.class, boolean.class);
            useAmmo.setAccessible(true);
            useAmmo.invoke(null, bow, arrows, player, false);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        return arrows.getCount();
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

    /** A creeper blast breaks dirt, unless a player with Pacify under an Aetherite helmet stands nearby. */
    public static void pacifySparesBlocksFromCreepers(GameTestHelper helper) {
        helper.assertFalse(creeperSpares(helper, ResearchData.EMPTY), "Creeper blast without research");
        helper.assertTrue(creeperSpares(helper, research(Oad2Tier.AETHERITE, ResearchUpgrade.PACIFY)), "Creeper blast with Pacify");
        helper.succeed();
    }

    @SuppressWarnings("removal")
    private static boolean creeperSpares(GameTestHelper helper, ResearchData research) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Services.PLATFORM.setResearch(player, research);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.AETHERITE).get(ArmorType.HELMET)));
        Vec3 center = helper.absoluteVec(Vec3.atCenterOf(BLOCK));
        player.snapTo(center.add(8, 0, 0));
        helper.setBlock(BLOCK, Blocks.DIRT);
        helper.getLevel().explode(new Creeper(EntityTypes.CREEPER, helper.getLevel()), center.x, center.y, center.z, 2, Level.ExplosionInteraction.MOB);
        player.connection.disconnect(Component.empty());
        return helper.getBlockState(BLOCK).is(Blocks.DIRT);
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
        stats.assertBinomial("Undying totems kept", kept, UNDYING_TRIALS, Oad2Config.UNDYING_SAVE_CHANCE.get().floatValue());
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

    /** Vanilla stops sprinting at 6 food. Molten Core under an Empyrium chestplate lowers that to 2, so 3 food still sprints. */
    public static void moltenCoreSprintsWhileHungry(GameTestHelper helper) {
        ResearchData moltenCore = research(Oad2Tier.EMPYRIUM, ResearchUpgrade.MOLTEN_CORE);
        Item empyrium = Oad2Items.ARMOR.get(Oad2Tier.EMPYRIUM).get(ArmorType.CHESTPLATE);
        helper.assertFalse(sprints(helper, ResearchData.EMPTY, empyrium, 3), "Sprint at 3 food without research");
        helper.assertTrue(sprints(helper, moltenCore, empyrium, 3), "Sprint at 3 food with Molten Core");
        helper.assertFalse(sprints(helper, moltenCore, empyrium, 2), "Sprint at 2 food with Molten Core");
        helper.assertFalse(sprints(helper, moltenCore, Oad2Items.ARMOR.get(Oad2Tier.AETHERITE).get(ArmorType.CHESTPLATE), 3),
                "Molten Core under an Aetherite chestplate");
        helper.succeed();
    }

    private static boolean sprints(GameTestHelper helper, ResearchData research, Item chestplate, int food) {
        Player player = player(helper, research, EquipmentSlot.CHEST, chestplate);
        player.getFoodData().setFoodLevel(food);
        try {
            Method hasEnoughFood = Player.class.getDeclaredMethod("hasEnoughFoodToDoExhaustiveManoeuvres");
            hasEnoughFood.setAccessible(true);
            return (boolean) hasEnoughFood.invoke(player);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Symbiosis links the best pickaxe and shovel: each block type is mined by its linked tool, with its speed, harvest level, enchantments and durability. */
    public static void symbiosisSharesPickaxeAndShovel(GameTestHelper helper) {
        ResearchData symbiosis = research(Oad2Tier.MYTHRIL, ResearchUpgrade.SYMBIOSIS);
        Item pickaxe = tool(Oad2Tier.MYTHRIL, Oad2ToolType.PICKAXE);
        Item shovel = tool(Oad2Tier.MYTHRIL, Oad2ToolType.SHOVEL);
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        ItemStack efficient = new ItemStack(shovel);
        efficient.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.EFFICIENCY), 5);
        Player holdingPickaxe = player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, pickaxe);

        Player withoutResearch = player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, pickaxe);
        withoutResearch.getInventory().add(efficient.copy());
        // A pickaxe's speed on dirt is 1, so this is just vanilla's modifiers, like the mock player's airborne slowdown.
        float modifiers = withoutResearch.getDestroySpeed(dirt);

        Player digger = player(helper, symbiosis, EquipmentSlot.MAINHAND, pickaxe);
        digger.getInventory().add(efficient.copy());
        helper.assertValueEqual(digger.getDestroySpeed(dirt), (new ItemStack(shovel).getDestroySpeed(dirt) + 26) * modifiers, "Pickaxe on dirt like the Efficiency V shovel");

        Player miner = player(helper, symbiosis, EquipmentSlot.MAINHAND, shovel);
        helper.assertFalse(miner.hasCorrectToolForDrops(stone), "Shovel on stone without a pickaxe");
        helper.assertTrue(Symbiosis.isSeeking(miner, miner.getMainHandItem()) && !Symbiosis.isLinked(miner, miner.getMainHandItem()), "Lone shovel seeks a pickaxe");
        miner.getInventory().add(new ItemStack(pickaxe));
        helper.assertTrue(miner.hasCorrectToolForDrops(stone), "Shovel harvests stone with a pickaxe");
        helper.assertTrue(Symbiosis.isLinked(miner, miner.getMainHandItem()) && !Symbiosis.isSeeking(miner, miner.getMainHandItem()), "Shovel linked to the pickaxe");
        helper.assertValueEqual(miner.getDestroySpeed(stone), holdingPickaxe.getDestroySpeed(stone), "Shovel on stone at pickaxe speed");

        Player vanilla = player(helper, symbiosis, EquipmentSlot.MAINHAND, shovel);
        vanilla.getInventory().add(new ItemStack(Items.NETHERITE_PICKAXE));
        helper.assertFalse(vanilla.hasCorrectToolForDrops(stone), "Netherite pickaxe isn't linked");

        helper.setBlock(BLOCK, Blocks.STONE);
        ServerPlayer breaker = helper.makeMockServerPlayerInLevel();
        breaker.setGameMode(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(breaker, symbiosis);
        breaker.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(shovel));
        ItemStack silky = new ItemStack(pickaxe);
        silky.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
        breaker.getInventory().setItem(1, silky);
        breaker.gameMode.destroyBlock(helper.absolutePos(BLOCK));
        breaker.connection.disconnect(Component.empty());
        helper.assertItemEntityPresent(Items.STONE);
        helper.assertValueEqual(silky.getDamageValue(), 1, "Linked pickaxe takes the durability");
        helper.assertValueEqual(breaker.getMainHandItem().getDamageValue(), 0, "Held shovel untouched");
        helper.succeed();
    }

    /** Ten experience points become twelve in researched Pink Sapphire leggings. */
    public static void siphonBoostsExperience(GameTestHelper helper) {
        Item leggings = Oad2Items.ARMOR.get(Oad2Tier.PINK_SAPPHIRE).get(ArmorType.LEGGINGS);
        helper.assertValueEqual(experienceFrom(helper, ResearchData.EMPTY, leggings, 10), 10, "Experience without research");
        assertNear(helper, experienceFrom(helper, research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.SIPHON), leggings, 10), 12.12F, 1, "Experience with Siphon");
        helper.succeed();
    }

    /** Two Harvest levels add 8% while a Pink Sapphire hoe is carried, multiplying with Siphon's 20%: 125 points become 135, or 162 with both and 163.6 with Siphon's 1% Collection boost. */
    public static void harvestMultipliesWithSiphon(GameTestHelper helper) {
        Item leggings = Oad2Items.ARMOR.get(Oad2Tier.PINK_SAPPHIRE).get(ArmorType.LEGGINGS);
        ResearchData harvest = ResearchData.EMPTY.upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.CROP_HARVEST).upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.CROP_HARVEST);
        helper.assertValueEqual(harvestExperience(helper, harvest, leggings, false), 125, "Harvest without a hoe");
        helper.assertValueEqual(harvestExperience(helper, harvest, leggings, true), 135, "Harvest with a hoe");
        assertNear(helper, harvestExperience(helper, harvest.upgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.SIPHON), leggings, true), 162 * 1.01F, 1, "Harvest and Siphon");
        helper.succeed();
    }

    private static int harvestExperience(GameTestHelper helper, ResearchData research, Item leggings, boolean hoe) {
        Player player = player(helper, research, EquipmentSlot.LEGS, leggings);
        if (hoe) {
            player.getInventory().add(new ItemStack(tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.HOE)));
        }
        player.giveExperiencePoints(125);
        return player.totalExperience;
    }

    private static int experienceFrom(GameTestHelper helper, ResearchData research, Item leggings, int points) {
        Player player = player(helper, research, EquipmentSlot.LEGS, leggings);
        player.giveExperiencePoints(points);
        return player.totalExperience;
    }

    /** Three enchanting levels at level 30 record 306 points. Vanilla pays Sharpness I's 1; researched Pink Sapphire boots add 60% of the record. */
    public static void salvageRefundsSpentExperience(GameTestHelper helper) {
        Item boots = Oad2Items.ARMOR.get(Oad2Tier.PINK_SAPPHIRE).get(ArmorType.BOOTS);
        helper.assertValueEqual(groundExperience(helper, ResearchData.EMPTY, boots), 1, "Grindstone experience without research");
        helper.assertValueEqual(groundExperience(helper, research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.SALVAGE), boots), 185, "Grindstone experience with Salvage");
        helper.succeed();
    }

    private static int groundExperience(GameTestHelper helper, ResearchData research, Item boots) {
        Player player = player(helper, research, EquipmentSlot.FEET, boots);
        player.giveExperienceLevels(30);
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 1);
        player.onEnchantmentPerformed(sword, 3);
        GrindstoneMenu grindstone = new GrindstoneMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        grindstone.getSlot(0).set(sword);
        ItemStack result = grindstone.getSlot(2).getItem();
        helper.assertFalse(result.has(Oad2Components.EXPERIENCE_SPENT), "Ground sword keeps its record");
        grindstone.getSlot(2).onTake(player, result);
        List<ExperienceOrb> orbs = helper.getLevel().getEntitiesOfClass(ExperienceOrb.class, new AABB(helper.absolutePos(BLOCK)).inflate(2));
        orbs.forEach(ExperienceOrb::discard);
        return orbs.stream().mapToInt(orb -> orb.getValue() * mergedCount(orb)).sum();
    }

    /** Award merges same-valued orbs into one, counted in a private field. */
    private static int mergedCount(ExperienceOrb orb) {
        try {
            Field count = ExperienceOrb.class.getDeclaredField("count");
            count.setAccessible(true);
            return count.getInt(orb);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** An anvil's result carries both inputs' records. A level-0 player pays no points, so the sum is exact. */
    public static void salvageRecordsCarryThroughAnvils(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.set(Oad2Components.EXPERIENCE_SPENT, 100);
        ItemStack book = EnchantmentHelper.createBook(new EnchantmentInstance(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 1));
        book.set(Oad2Components.EXPERIENCE_SPENT, 50);
        AnvilMenu anvil = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        anvil.getSlot(0).set(sword);
        anvil.getSlot(1).set(book);
        anvil.createResult();
        helper.assertValueEqual(anvil.getSlot(2).getItem().get(Oad2Components.EXPERIENCE_SPENT), 150, "Anvil result record");
        helper.succeed();
    }

    /** Crawling in researched Mythril leggings doubles movement speed. Standing, or without research, it's unchanged. */
    public static void burrowerDoublesCrawlSpeed(GameTestHelper helper) {
        Item leggings = Oad2Items.ARMOR.get(Oad2Tier.MYTHRIL).get(ArmorType.LEGGINGS);
        Player burrower = player(helper, research(Oad2Tier.MYTHRIL, ResearchUpgrade.BURROWER), EquipmentSlot.LEGS, leggings);
        float walking = burrower.getSpeed();
        burrower.setPose(Pose.SWIMMING);
        helper.assertValueEqual(burrower.getSpeed(), walking * Oad2Config.BURROWER_SPEED.get().floatValue(), "Crawling with Burrower");
        Player plain = player(helper, ResearchData.EMPTY, EquipmentSlot.LEGS, leggings);
        plain.setPose(Pose.SWIMMING);
        helper.assertValueEqual(plain.getSpeed(), walking, "Crawling without research");
        helper.succeed();
    }

    /** Off the ground, stone mines 5x slower, unless researched Aetherite leggings are worn. */
    public static void weightlessMinesInTheAir(GameTestHelper helper) {
        Item leggings = Oad2Items.ARMOR.get(Oad2Tier.AETHERITE).get(ArmorType.LEGGINGS);
        helper.assertValueEqual(airborneSpeedRatio(helper, ResearchData.EMPTY, leggings), 5.0F, "Ground to air speed without research");
        helper.assertValueEqual(airborneSpeedRatio(helper, research(Oad2Tier.AETHERITE, ResearchUpgrade.WEIGHTLESS), leggings), 1.0F, "Ground to air speed with Weightless");
        helper.succeed();
    }

    private static float airborneSpeedRatio(GameTestHelper helper, ResearchData research, Item leggings) {
        Player player = player(helper, research, EquipmentSlot.LEGS, leggings);
        player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_PICKAXE));
        player.setOnGround(true);
        float ground = player.getDestroySpeed(Blocks.STONE.defaultBlockState());
        player.setOnGround(false);
        return ground / player.getDestroySpeed(Blocks.STONE.defaultBlockState());
    }

    /** Thorns from a researched Black Opal chestplate deals double damage and leaves the armor unworn. */
    public static void barbedSharpensThorns(GameTestHelper helper) {
        Item chestplate = Oad2Items.ARMOR.get(Oad2Tier.BLACK_OPAL).get(ArmorType.CHESTPLATE);
        helper.assertValueEqual(thornsDealt(helper, ResearchData.EMPTY, chestplate), 2.0F, "Thorns without research");
        float barbed = thornsDealt(helper, research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.BARBED), chestplate);
        helper.assertTrue(Math.abs(barbed - 2.0F * Oad2Config.BARBED_DAMAGE.get().floatValue() * 1.01F) < 1e-4, "Thorns with Barbed and its 1% Collection boost dealt " + barbed);
        helper.assertValueEqual(thornsWear(helper, ResearchData.EMPTY, chestplate), 2, "Thorns wear without research");
        helper.assertValueEqual(thornsWear(helper, research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.BARBED), chestplate), 0, "Thorns wear with Barbed");
        helper.succeed();
    }

    private static int thornsWear(GameTestHelper helper, ResearchData research, Item chestplate) {
        Player player = player(helper, research, EquipmentSlot.CHEST, chestplate);
        ItemStack worn = player.getItemBySlot(EquipmentSlot.CHEST);
        worn.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.THORNS), 3);
        Pig attacker = helper.spawn(EntityTypes.PIG, BLOCK.above());
        new ChangeItemDamage(LevelBasedValue.constant(2)).apply(helper.getLevel(), 3, new EnchantedItemInUse(worn, EquipmentSlot.CHEST, player), attacker, attacker.position());
        attacker.discard();
        return worn.getDamageValue();
    }

    private static float thornsDealt(GameTestHelper helper, ResearchData research, Item chestplate) {
        Player player = player(helper, research, EquipmentSlot.CHEST, chestplate);
        Pig pig = helper.spawn(EntityTypes.PIG, BLOCK.above());
        float before = pig.getHealth();
        pig.hurtServer(helper.getLevel(), helper.getLevel().damageSources().thorns(player), 2.0F);
        float dealt = before - pig.getHealth();
        pig.discard();
        return dealt;
    }

    /** A phantom overhead picks a plain player as its target, but passes over one in a researched Black Opal helmet. */
    @SuppressWarnings("removal")
    public static void sleeplessHidesFromPhantoms(GameTestHelper helper) {
        Item helmet = Oad2Items.ARMOR.get(Oad2Tier.BLACK_OPAL).get(ArmorType.HELMET);
        helper.assertTrue(phantomTargets(helper, ResearchData.EMPTY, helmet), "A phantom ignored a plain player");
        helper.assertFalse(phantomTargets(helper, research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.SLEEPLESS), helmet), "A phantom targeted a Sleepless player");
        helper.succeed();
    }

    @SuppressWarnings("removal")
    private static boolean phantomTargets(GameTestHelper helper, ResearchData research, Item helmet) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, research);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(helmet));
        player.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(BLOCK)));
        Phantom phantom = helper.spawn(EntityTypes.PHANTOM, BLOCK.above(6));
        try {
            Field field = Mob.class.getDeclaredField("targetSelector");
            field.setAccessible(true);
            Goal goal = ((GoalSelector) field.get(phantom)).getAvailableGoals().iterator().next().getGoal();
            for (int scan = 0; scan < 40; scan++) {
                if (goal.canUse()) {
                    return true;
                }
            }
            return false;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        } finally {
            phantom.discard();
            player.connection.disconnect(Component.empty());
        }
    }

    /** Away from water, plain farmland dries out, but dirt tilled with a researched Mythril hoe stays fully wet. */
    public static void wellspringKeepsFarmlandWet(GameTestHelper helper) {
        Item hoe = tool(Oad2Tier.MYTHRIL, Oad2ToolType.HOE);
        helper.assertTrue(tilledMoisture(helper, ResearchData.EMPTY, hoe) < FarmlandBlock.MAX_MOISTURE, "Farmland without research stayed wet");
        helper.assertValueEqual(tilledMoisture(helper, research(Oad2Tier.MYTHRIL, ResearchUpgrade.WELLSPRING), hoe), FarmlandBlock.MAX_MOISTURE, "Moisture with Wellspring");
        helper.succeed();
    }

    private static int tilledMoisture(GameTestHelper helper, ResearchData research, Item hoe) {
        helper.setBlock(BLOCK, Blocks.DIRT);
        helper.setBlock(BLOCK.above(), Blocks.AIR);
        Player player = player(helper, research, EquipmentSlot.MAINHAND, hoe);
        BlockPos pos = helper.absolutePos(BLOCK);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
        for (int tick = 0; tick < 10; tick++) {
            helper.getLevel().getBlockState(pos).randomTick(helper.getLevel(), pos, helper.getLevel().getRandom());
        }
        BlockState soil = helper.getLevel().getBlockState(pos);
        return soil.is(Blocks.FARMLAND) ? soil.getValue(FarmlandBlock.MOISTURE) : -1;
    }

    /** Researched Eternium boots raise a player's step height from 0.6 to a full block. */
    public static void everstrideStepsUpBlocks(GameTestHelper helper) {
        Item boots = Oad2Items.ARMOR.get(Oad2Tier.ETERNIUM).get(ArmorType.BOOTS);
        helper.assertValueEqual(stepHeight(helper, ResearchData.EMPTY, boots), 0.6, "Step height without research");
        helper.assertValueEqual(stepHeight(helper, research(Oad2Tier.ETERNIUM, ResearchUpgrade.EVERSTRIDE), boots), 1.0, "Step height with Everstride");
        helper.succeed();
    }

    private static double stepHeight(GameTestHelper helper, ResearchData research, Item boots) {
        Player player = player(helper, research, EquipmentSlot.FEET, boots);
        Oad2Bonuses.refresh(player);
        return Math.round(player.getAttributeValue(Attributes.STEP_HEIGHT) * 100) / 100.0;
    }

    /** Breaking natural diamond ore feeds Pink Sapphire's Discovery; ore the player placed never does, however it was obtained. */
    @SuppressWarnings("removal")
    public static void miningCountsOnlyNaturalOre(GameTestHelper helper) {
        ServerPlayer player = miner(helper, false);
        helper.setBlock(BLOCK, Blocks.DIAMOND_ORE);
        mine(helper, player);
        helper.assertValueEqual(mined(player), 1, "Mined after breaking natural ore");

        placeOre(helper, player, Blocks.DIAMOND_ORE);
        mine(helper, player);
        helper.assertValueEqual(mined(player), 1, "Mined after breaking ore the player placed");
        player.connection.disconnect(Component.empty());
        helper.succeed();
    }

    /** Silk Touch lifts natural ore once; placing and re-mining it, over and over, adds nothing. */
    @SuppressWarnings("removal")
    public static void silkTouchLoopCountsOnce(GameTestHelper helper) {
        ServerPlayer player = miner(helper, true);
        helper.setBlock(BLOCK, Blocks.DEEPSLATE_DIAMOND_ORE);
        mine(helper, player);
        for (int loop = 0; loop < 5; loop++) {
            placeOre(helper, player, Blocks.DEEPSLATE_DIAMOND_ORE);
            mine(helper, player);
        }
        helper.assertValueEqual(mined(player), 1, "Mined after a Silk Touch place-and-break loop");
        player.connection.disconnect(Component.empty());
        helper.succeed();
    }

    /** A piston pushing placed ore one block over must not launder it into natural ore. */
    @SuppressWarnings("removal")
    public static void pushedPlacedOreStaysPlaced(GameTestHelper helper) {
        ServerPlayer player = miner(helper, false);
        BlockPos piston = BLOCK.west();
        helper.setBlock(piston, Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST));
        placeOre(helper, player, Blocks.DIAMOND_ORE);
        helper.setBlock(piston.below(), Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(10, () -> {
            helper.assertBlockPresent(Blocks.DIAMOND_ORE, BLOCK.east());
            BlockPos pushed = helper.absolutePos(BLOCK.east());
            player.gameMode.destroyBlock(pushed);
            helper.assertValueEqual(mined(player), 0, "Mined after breaking placed ore a piston pushed");
            player.connection.disconnect(Component.empty());
            helper.succeed();
        });
    }

    @SuppressWarnings("removal")
    private static ServerPlayer miner(GameTestHelper helper, boolean silkTouch) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, ResearchData.EMPTY);
        ItemStack pickaxe = new ItemStack(Items.NETHERITE_PICKAXE);
        if (silkTouch) {
            pickaxe.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
        }
        player.setItemSlot(EquipmentSlot.MAINHAND, pickaxe);
        return player;
    }

    private static void mine(GameTestHelper helper, ServerPlayer player) {
        player.gameMode.destroyBlock(helper.absolutePos(BLOCK));
    }

    /** Places the ore the way a player does, by using its item against the block below. */
    private static void placeOre(GameTestHelper helper, ServerPlayer player, Block ore) {
        helper.setBlock(BLOCK, Blocks.AIR);
        helper.setBlock(BLOCK.below(), Blocks.STONE);
        BlockPos below = helper.absolutePos(BLOCK.below());
        ItemStack pickaxe = player.getMainHandItem();
        player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ore));
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(below), Direction.UP, below, false)));
        player.setItemSlot(EquipmentSlot.MAINHAND, pickaxe);
        helper.assertBlockPresent(ore, BLOCK);
    }

    private static int mined(Player player) {
        return Services.PLATFORM.getResearch(player).mined(Oad2Tier.PINK_SAPPHIRE);
    }

    /** Bread, milk and potions take 32 ticks to finish, or 23 under a researched Pink Sapphire chestplate. */
    public static void gourmandSpeedsEating(GameTestHelper helper) {
        Item chestplate = Oad2Items.ARMOR.get(Oad2Tier.PINK_SAPPHIRE).get(ArmorType.CHESTPLATE);
        Player base = player(helper, ResearchData.EMPTY, EquipmentSlot.CHEST, chestplate);
        Player gourmand = player(helper, research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.GOURMAND), EquipmentSlot.CHEST, chestplate);
        for (Item item : List.of(Items.BREAD, Items.MILK_BUCKET, Items.POTION)) {
            helper.assertValueEqual(new ItemStack(item).getUseDuration(base), 32, item + " without research");
            helper.assertValueEqual(new ItemStack(item).getUseDuration(gourmand), 23, item + " with Gourmand");
        }
        helper.succeed();
    }

    /** An orb 10 blocks away sits still for a plain player, and drifts toward one in researched Pink Sapphire leggings. */
    @SuppressWarnings("removal")
    public static void siphonPullsOrbsFromFurther(GameTestHelper helper) {
        Item leggings = Oad2Items.ARMOR.get(Oad2Tier.PINK_SAPPHIRE).get(ArmorType.LEGGINGS);
        double base = orbPull(helper, ResearchData.EMPTY, leggings);
        double pull = orbPull(helper, research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.SIPHON), leggings);
        helper.assertTrue(base == 0, "An orb was pulled " + base + " toward a plain player");
        helper.assertTrue(pull > 0, "An orb was pulled " + pull + " toward a Siphon player");
        helper.succeed();
    }

    @SuppressWarnings("removal")
    private static double orbPull(GameTestHelper helper, ResearchData research, Item leggings) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Services.PLATFORM.setResearch(player, research);
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(leggings));
        Vec3 feet = helper.absoluteVec(Vec3.atBottomCenterOf(BLOCK.above()));
        player.snapTo(feet);
        ExperienceOrb orb = new ExperienceOrb(helper.getLevel(), feet.x + 10, feet.y, feet.z, 1);
        orb.setDeltaMovement(Vec3.ZERO);
        orb.tick();
        double pull = -orb.getDeltaMovement().x;
        orb.discard();
        player.connection.disconnect(Component.empty());
        return pull;
    }

    /** Combat research reaches an OAD2 spear: its attack damage, the interaction range, and the spear's own attack range. */
    public static void combatResearchCoversSpears(GameTestHelper helper) {
        ResearchData research = research(Oad2Tier.MYTHRIL, ResearchUpgrade.COMBAT);
        Item spear = tool(Oad2Tier.MYTHRIL, Oad2ToolType.SPEAR);
        Player base = player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, spear);
        Player researched = player(helper, research, EquipmentSlot.MAINHAND, spear);
        Oad2Bonuses.refresh(base);
        Oad2Bonuses.refresh(researched);

        double damage = research.value(ResearchUpgrade.COMBAT, 0, Oad2Tier.MYTHRIL);
        double reach = research.value(ResearchUpgrade.COMBAT, 1, Oad2Tier.MYTHRIL);
        helper.assertValueEqual(researched.getAttributeValue(Attributes.ATTACK_DAMAGE), base.getAttributeValue(Attributes.ATTACK_DAMAGE) + damage, "Spear attack damage");
        helper.assertValueEqual(researched.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE),
                base.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE) + reach, "Entity interaction range");
        AttackRange range = new ItemStack(spear).get(DataComponents.ATTACK_RANGE);
        helper.assertValueEqual(range.effectiveMaxRange(researched), range.effectiveMaxRange(base) + (float) reach, "Spear max reach");
        helper.succeed();
    }

    /** An upgrade costs its previous material plus its gem cost in the tier's own gem: one short and nothing is taken, with them both are. */
    public static void upgradesCostTheTiersOwnGem(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, ResearchData.EMPTY.discover(Oad2Tier.PINK_SAPPHIRE));
        player.getInventory().add(new ItemStack(tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.SWORD)));
        ResearchTableMenu menu = new ResearchTableMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        Item pinkSapphire = Oad2Items.MATERIALS.get(Oad2Tier.PINK_SAPPHIRE);
        int button = ResearchTableMenu.upgradeButton(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT);
        player.getInventory().add(new ItemStack(Items.DIAMOND, ResearchUpgrade.COMBAT.cost(1)));

        helper.assertFalse(menu.clickMenuButton(player, button), "Upgrade without Pink Sapphire");
        helper.assertValueEqual(player.getInventory().countItem(Items.DIAMOND), ResearchUpgrade.COMBAT.cost(1), "Diamonds kept");

        player.getInventory().add(new ItemStack(pinkSapphire, ResearchUpgrade.COMBAT.gemCost(1) - 1));
        helper.assertFalse(menu.clickMenuButton(player, button), "Upgrade one Pink Sapphire short");
        player.getInventory().add(new ItemStack(pinkSapphire));
        helper.assertTrue(menu.clickMenuButton(player, button), "Upgrade with Pink Sapphire");
        helper.assertValueEqual(player.getInventory().countItem(Items.DIAMOND), 0, "Diamonds taken");
        helper.assertValueEqual(player.getInventory().countItem(pinkSapphire), 0, "Pink Sapphire taken");
        helper.assertValueEqual(Services.PLATFORM.getResearch(player).level(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT), 1, "Combat level");
        helper.succeed();
    }

    /**
     * A disabled upgrade can't be bought and stops counting, then works again once enabled. The config is flipped and restored within the
     * test's one tick, so no other test sees it.
     */
    @SuppressWarnings("unchecked")
    public static void aDisabledUpgradeCantBeBoughtAndDoesNothing(GameTestHelper helper) {
        ModConfigSpec.ConfigValue<Boolean> enabled = (ModConfigSpec.ConfigValue<Boolean>) Oad2Config.SPEC.getValues().get("upgrades.combat.enabled");
        Player buyer = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(buyer, ResearchData.EMPTY.discover(Oad2Tier.PINK_SAPPHIRE));
        buyer.getInventory().add(new ItemStack(tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.SWORD)));
        buyer.getInventory().add(new ItemStack(Items.DIAMOND, ResearchUpgrade.COMBAT.cost(1)));
        buyer.getInventory().add(new ItemStack(Oad2Items.MATERIALS.get(Oad2Tier.PINK_SAPPHIRE), ResearchUpgrade.COMBAT.gemCost(1)));
        ResearchTableMenu menu = new ResearchTableMenu(0, buyer.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        Item sword = tool(Oad2Tier.MYTHRIL, Oad2ToolType.SWORD);
        Player base = player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, sword);
        Player researched = player(helper, research(Oad2Tier.MYTHRIL, ResearchUpgrade.COMBAT), EquipmentSlot.MAINHAND, sword);
        Oad2Bonuses.refresh(base);

        enabled.set(false);
        try {
            Oad2Bonuses.refresh(researched);
            helper.assertFalse(menu.clickMenuButton(buyer, ResearchTableMenu.upgradeButton(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT)), "Buy disabled Combat");
            helper.assertValueEqual(buyer.getInventory().countItem(Items.DIAMOND), ResearchUpgrade.COMBAT.cost(1), "Diamonds kept");
            helper.assertValueEqual(researched.getAttributeValue(Attributes.ATTACK_DAMAGE), base.getAttributeValue(Attributes.ATTACK_DAMAGE), "Disabled Combat damage");
        } finally {
            enabled.set(true);
        }
        Oad2Bonuses.refresh(researched);
        helper.assertTrue(researched.getAttributeValue(Attributes.ATTACK_DAMAGE) > base.getAttributeValue(Attributes.ATTACK_DAMAGE), "Combat damage once enabled");
        helper.succeed();
    }

    /** A world's tier stats reach the gear's components, so a hit and the armor bar both use them. Restored within the test's one tick. */
    public static void tierStatsReachCombat(GameTestHelper helper) {
        List<Oad2Tier.Stats> shipped = Oad2Tier.allStats();
        Oad2Tier.Stats mythril = shipped.get(Oad2Tier.MYTHRIL.ordinal());
        List<Oad2Tier.Stats> tuned = new ArrayList<>(shipped);
        tuned.set(Oad2Tier.MYTHRIL.ordinal(), new Oad2Tier.Stats(mythril.helmetArmor() + 5, mythril.chestplateArmor(), mythril.leggingsArmor(), mythril.bootsArmor(),
                mythril.toughness(), mythril.knockbackResistance(), mythril.armorDurability(), mythril.toolDurability(), mythril.miningSpeed(), mythril.attackDamage() + 10,
                mythril.enchantability()));
        Item sword = tool(Oad2Tier.MYTHRIL, Oad2ToolType.SWORD);
        Item helmet = Oad2Items.ARMOR.get(Oad2Tier.MYTHRIL).get(ArmorType.HELMET);
        float shippedHit = hit(helper, ResearchData.EMPTY, new ItemStack(sword), toughPig(helper));
        Player shippedWearer = player(helper, ResearchData.EMPTY, EquipmentSlot.HEAD, helmet);
        equip(shippedWearer);

        Oad2Tier.apply(tuned);
        Oad2Items.rebuildComponents(helper.getLevel().getServer());
        try {
            assertNear(helper, hit(helper, ResearchData.EMPTY, new ItemStack(sword), toughPig(helper)), shippedHit + 10, "Tuned Mythril sword hit");
            Player tunedWearer = player(helper, ResearchData.EMPTY, EquipmentSlot.HEAD, helmet);
            equip(tunedWearer);
            helper.assertValueEqual(tunedWearer.getArmorValue(), shippedWearer.getArmorValue() + 5, "Tuned Mythril helmet armor");
        } finally {
            Oad2Tier.apply(shipped);
            Oad2Items.rebuildComponents(helper.getLevel().getServer());
        }
        helper.succeed();
    }

    /** In creative, a Signature upgrades with no materials or gear, and the items in the inventory stay. */
    public static void creativeUpgradesAreFree(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        GameType.CREATIVE.updatePlayerAbilities(player.getAbilities());
        Services.PLATFORM.setResearch(player, ResearchData.EMPTY.discover(Oad2Tier.PINK_SAPPHIRE));
        player.getInventory().add(new ItemStack(Items.DIAMOND, 3));
        ResearchTableMenu menu = new ResearchTableMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        helper.assertTrue(menu.clickMenuButton(player, ResearchTableMenu.upgradeButton(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.PROSPECTOR)), "Creative Prospector");
        helper.assertTrue(Services.PLATFORM.getResearch(player).has(ResearchUpgrade.PROSPECTOR, Oad2Tier.PINK_SAPPHIRE), "Prospector researched");
        helper.assertValueEqual(player.getInventory().countItem(Items.DIAMOND), 3, "Diamonds kept");
        helper.succeed();
    }

    /** Using someone else's Research Table unlocks OAD2, no netherite pickaxe needed. */
    public static void usingATableUnlocksResearch(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        helper.setBlock(BLOCK, Oad2Blocks.RESEARCH_TABLE);
        BlockPos pos = helper.absolutePos(BLOCK);
        helper.getLevel().getBlockState(pos).useWithoutItem(helper.getLevel(), player, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        AdvancementHolder unlock = helper.getLevel().getServer().getAdvancements().get(Constants.id("research_table"));
        helper.assertTrue(player.getAdvancements().getOrStartProgress(unlock).isDone(), "Research Table unlocked");
        helper.succeed();
    }

    /** Prospector stays locked without a Pink Sapphire pickaxe, even with the materials. A Netherite pickaxe or a Pink Sapphire sword isn't one. */
    public static void upgradesStayLockedWithoutTheirGear(GameTestHelper helper) {
        Player player = canAffordProspector(helper);
        player.getInventory().add(new ItemStack(Items.NETHERITE_PICKAXE));
        player.getInventory().add(new ItemStack(tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.SWORD)));
        helper.assertFalse(ResearchTableMenu.canUpgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.PROSPECTOR, player), "Prospector without a Pink Sapphire pickaxe");
        helper.succeed();
    }

    /** Carrying a Pink Sapphire pickaxe unlocks Prospector, but not Black Opal's Deepdelve. */
    public static void carryingGearUnlocksItsUpgrades(GameTestHelper helper) {
        Player player = canAffordProspector(helper);
        player.getInventory().add(new ItemStack(tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.PICKAXE)));
        helper.assertTrue(ResearchTableMenu.canUpgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.PROSPECTOR, player), "Prospector with a Pink Sapphire pickaxe");
        helper.assertFalse(ResearchUpgrade.DEEPDELVE.hasGear(player, Oad2Tier.BLACK_OPAL), "Deepdelve with a Pink Sapphire pickaxe");
        helper.succeed();
    }

    /** Higher tier gear unlocks lower tier upgrades, and worn armor counts as carried. */
    public static void higherTierGearUnlocksLowerTierUpgrades(GameTestHelper helper) {
        Player player = canAffordProspector(helper);
        player.getInventory().add(new ItemStack(tool(Oad2Tier.ETERNIUM, Oad2ToolType.PICKAXE)));
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.ETERNIUM).get(ArmorType.HELMET)));
        helper.assertTrue(ResearchTableMenu.canUpgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.PROSPECTOR, player), "Prospector with an Eternium pickaxe");
        helper.assertTrue(ResearchUpgrade.FORESIGHT.hasGear(player, Oad2Tier.PINK_SAPPHIRE), "Foresight with an Eternium helmet");
        helper.succeed();
    }

    /** Storing the gear relocks its upgrades, since the lock checks what the player has on them right now. */
    public static void storingGearRelocksItsUpgrades(GameTestHelper helper) {
        Player player = canAffordProspector(helper);
        player.getInventory().add(new ItemStack(tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.PICKAXE)));
        helper.assertTrue(ResearchTableMenu.canUpgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.PROSPECTOR, player), "Prospector with the pickaxe");
        player.getInventory().removeItem(player.getInventory().findSlotMatchingItem(new ItemStack(tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.PICKAXE))), 1);
        helper.assertFalse(ResearchTableMenu.canUpgrade(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.PROSPECTOR, player), "Prospector after storing the pickaxe");
        helper.succeed();
    }

    /** The table refuses a locked upgrade and takes nothing, even when the client asks for it. */
    public static void tableRejectsLockedUpgrades(GameTestHelper helper) {
        Player player = canAffordProspector(helper);
        ResearchTableMenu menu = new ResearchTableMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        helper.assertFalse(menu.clickMenuButton(player, ResearchTableMenu.upgradeButton(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.PROSPECTOR)), "Locked Prospector");
        helper.assertValueEqual(player.getInventory().countItem(Items.DIAMOND), ResearchUpgrade.PROSPECTOR.cost(1), "Diamonds kept");
        helper.assertValueEqual(Services.PLATFORM.getResearch(player).level(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.PROSPECTOR), 0, "Prospector level");
        helper.succeed();
    }

    public static void tutorialButtonsMarkEachTutorialSeen(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, ResearchData.EMPTY.discover(Oad2Tier.PINK_SAPPHIRE));
        ResearchTableMenu menu = new ResearchTableMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));

        String welcome = ResearchTableMenu.WELCOME_TUTORIAL;
        String pinkSapphire = ResearchTableMenu.discoveredTutorial(Oad2Tier.PINK_SAPPHIRE);
        String mastery = ResearchTableMenu.MASTERY_TUTORIAL;
        helper.assertTrue(menu.clickMenuButton(player, ResearchTableMenu.seenButton(welcome)), "Welcome button");
        helper.assertValueEqual(Services.PLATFORM.getResearch(player).seen(), Set.of(welcome), "Seen after the welcome");

        helper.assertTrue(menu.clickMenuButton(player, ResearchTableMenu.seenButton(pinkSapphire)), "Pink Sapphire button");
        helper.assertValueEqual(Services.PLATFORM.getResearch(player).seen(), Set.of(welcome, pinkSapphire), "Seen after Pink Sapphire");

        helper.assertTrue(menu.clickMenuButton(player, ResearchTableMenu.seenButton(mastery)), "Mastery button");
        helper.assertValueEqual(Services.PLATFORM.getResearch(player).seen(), Set.of(welcome, pinkSapphire, mastery), "Seen after mastery");
        helper.assertTrue(Services.PLATFORM.getResearch(player).isDiscovered(Oad2Tier.PINK_SAPPHIRE), "Research kept");
        helper.succeed();
    }

    /**
     * An Eternium sword with Sharpness V and every tier's Combat research hits for 23: 1 base, 12 from the sword, 6 from research, 1 from
     * Netherite and 3 from Sharpness. Every Signature owned then stretches the hit by 1%.
     */
    public static void maxedEterniumSwordHitsForTwentyThree(GameTestHelper helper) {
        assertNear(helper, hit(helper, maxed(), maxedSword(helper), toughPig(helper)), 23 * collectionBoost(), "Maxed Eternium sword damage");
        helper.succeed();
    }

    /** Combat research counts only up to the weapon's tier: three tiers of it, 3 damage, for a Mythril sword, even with all six researched. */
    public static void combatResearchStopsAtTheWeaponsTier(GameTestHelper helper) {
        ItemStack mythril = new ItemStack(tool(Oad2Tier.MYTHRIL, Oad2ToolType.SWORD));
        float base = hit(helper, ResearchData.EMPTY, mythril, toughPig(helper));
        float researched = hit(helper, maxed(), mythril.copy(), toughPig(helper));
        assertNear(helper, researched / collectionBoost() - base, 3, "Combat damage on a Mythril sword");
        helper.succeed();
    }

    /**
     * Every OAD2 tool shrugs off lava and builds on its Netherite counterpart: three tiers up, Mythril adds 3 attack damage, and its pickaxe
     * digs 6 faster from base speed alone, with no mining efficiency of its own.
     */
    public static void netheriteBonusesAreBuiltIn(GameTestHelper helper) {
        Map<Oad2ToolType, Item> netherite = Map.of(Oad2ToolType.SWORD, Items.NETHERITE_SWORD, Oad2ToolType.SPEAR, Items.NETHERITE_SPEAR, Oad2ToolType.PICKAXE, Items.NETHERITE_PICKAXE);
        netherite.forEach((type, counterpart) -> {
            Player base = player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, counterpart);
            Player holding = player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, tool(Oad2Tier.MYTHRIL, type));
            equip(base);
            equip(holding);
            helper.assertFalse(holding.getMainHandItem().canBeHurtBy(helper.getLevel().damageSources().lava()), type.id() + " burns in lava");
            for (Holder<Attribute> attribute : List.of(Attributes.ATTACK_DAMAGE, Attributes.MINING_EFFICIENCY)) {
                double expected = attribute == Attributes.ATTACK_DAMAGE ? 3.0 : 0.0;
                helper.assertValueEqual(holding.getAttributeValue(attribute) - base.getAttributeValue(attribute), expected, type.id() + " " + attribute.getRegisteredName());
            }
            if (type == Oad2ToolType.PICKAXE) {
                BlockState stone = Blocks.STONE.defaultBlockState();
                helper.assertValueEqual(holding.getMainHandItem().getDestroySpeed(stone) - base.getMainHandItem().getDestroySpeed(stone), 6.0F, "Mythril pickaxe speed over Netherite");
            }
        });
        helper.succeed();
    }

    /**
     * Full Eternium is 23 armor and 24 toughness with Netherite's. Against 10 damage that's 23 - 10 / 8 effective armor, past vanilla's cap
     * of 20, so 1.3 gets through instead of 2.
     */
    public static void armorCapRisesToTwentyThree(GameTestHelper helper) {
        float effectiveArmor = 23 - 10 / (2 + 24 / 4F);
        assertNear(helper, armoredDamage(helper, armored(helper, ResearchData.EMPTY, Oad2Tier.ETERNIUM)), 10 * (1 - effectiveArmor / 25), "Damage through full Eternium");
        helper.succeed();
    }

    /** Pink Sapphire Toughness research adds 1 to every Pink Sapphire piece, turning the set's 16 toughness into 20. */
    public static void toughnessResearchHardensArmor(GameTestHelper helper) {
        float effectiveArmor = 20 - 10 / (2 + 20 / 4F);
        assertNear(helper, armoredDamage(helper, armored(helper, research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.TOUGHNESS), Oad2Tier.PINK_SAPPHIRE)),
                10 * (1 - effectiveArmor / 25), "Damage through tough Pink Sapphire");
        helper.succeed();
    }

    /** Toughness research at every tier turns full Eternium's 24 toughness into 48, past vanilla's cap of 20. */
    public static void toughnessResearchCountsOnFullEternium(GameTestHelper helper) {
        ResearchData research = ResearchData.EMPTY;
        for (Oad2Tier tier : Oad2Tier.values()) {
            research = research.upgrade(tier, ResearchUpgrade.TOUGHNESS);
        }
        float effectiveArmor = 23 - 10 / (2 + 48 / 4F);
        assertNear(helper, armoredDamage(helper, armored(helper, research, Oad2Tier.ETERNIUM)), 10 * (1 - effectiveArmor / 25), "Damage through tough Eternium");
        helper.succeed();
    }

    /** Cactus damage goes through armor, unlike generic damage, and isn't scaled by difficulty. */
    private static float armoredDamage(GameTestHelper helper, Player player) {
        float before = player.getHealth();
        player.hurtServer(helper.getLevel(), helper.getLevel().damageSources().cactus(), 10);
        return before - player.getHealth();
    }

    /**
     * Final Damage Reduction adds up across pieces, each counting research up to its own tier: 12% from an Eternium chestplate and 2% from
     * Pink Sapphire boots make 14%. A 50% Singularity doesn't stretch it, though it would stretch any other research.
     */
    public static void finalDamageReductionAddsUpAndSkipsTheSingularity(GameTestHelper helper) {
        ResearchData singularity = ResearchData.EMPTY.consume(Oad2Tier.ETERNIUM, 12_500);
        ResearchData reduction = singularity;
        for (Oad2Tier tier : Oad2Tier.values()) {
            reduction = reduction.upgrade(tier, ResearchUpgrade.DAMAGE_REDUCTION).upgrade(tier, ResearchUpgrade.DAMAGE_REDUCTION);
        }
        assertNear(helper, (float) singularity.singularityBonus(), 50, "Singularity bonus");
        float base = damageTaken(helper, chestAndBoots(helper, singularity));
        float reduced = damageTaken(helper, chestAndBoots(helper, reduction));
        assertNear(helper, reduced, base * 0.86F, "Damage with 14% Final Damage Reduction");
        helper.succeed();
    }

    private static Player chestAndBoots(GameTestHelper helper, ResearchData research) {
        Player player = player(helper, research, EquipmentSlot.CHEST, Oad2Items.ARMOR.get(Oad2Tier.ETERNIUM).get(ArmorType.CHESTPLATE));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.PINK_SAPPHIRE).get(ArmorType.BOOTS)));
        equip(player);
        return player;
    }

    /**
     * The maxed sword's 23 damage against a maxed Eternium set with Protection IV: 48 toughness leaves 23 - 23 / 14 armor, Protection
     * takes 64% of the rest, and Final Damage Reduction, 12% a piece, takes 48% of what's left. The attacker's Collection stretches the remainder.
     */
    public static void maxedSwordAgainstMaxedArmor(GameTestHelper helper) {
        Player defender = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(defender, maxed());
        for (Item piece : Oad2Items.ARMOR.get(Oad2Tier.ETERNIUM).values()) {
            ItemStack stack = new ItemStack(piece);
            stack.enchant(enchantment(helper, Enchantments.PROTECTION), 4);
            defender.setItemSlot(Oad2Bonuses.slotFor(stack), stack);
        }
        equip(defender);

        float effectiveArmor = 23 - 23 / (2 + 48 / 4F);
        float expected = 23 * (1 - effectiveArmor / 25) * (1 - 16 / 25F) * (1 - 0.48F) * collectionBoost();
        assertNear(helper, hit(helper, maxed(), maxedSword(helper), defender), expected, "Maxed sword against maxed armor");
        helper.succeed();
    }

    /** The Stats tab's Total Defense examples match what the damage pipeline takes off a raw hit, for maxed Eternium and plain diamond. */
    public static void totalDefenseMatchesTheDamagePipeline(GameTestHelper helper) {
        Defense maxed = Defense.of(maxedDefender(helper));
        helper.assertValueEqual(maxed, new Defense(23, 48, 16, 48), "Maxed Eternium defense");
        for (float hit : new float[]{10, 20, 40}) {
            Player defender = maxedDefender(helper);
            assertNear(helper, taken(helper, defender, hit), maxed.taken(hit), "Maxed Eternium against " + hit);
        }
        for (float hit : new float[]{10, 20}) {
            Player defender = helper.makeMockPlayer(GameType.SURVIVAL);
            for (Item piece : List.of(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS)) {
                defender.setItemSlot(Oad2Bonuses.slotFor(new ItemStack(piece)), new ItemStack(piece));
            }
            equip(defender);
            assertNear(helper, taken(helper, defender, hit), Defense.of(defender).taken(hit), "Diamond against " + hit);
        }
        helper.succeed();
    }

    private static Player maxedDefender(GameTestHelper helper) {
        Player defender = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(defender, maxed());
        for (Item piece : Oad2Items.ARMOR.get(Oad2Tier.ETERNIUM).values()) {
            ItemStack stack = new ItemStack(piece);
            stack.enchant(enchantment(helper, Enchantments.PROTECTION), 4);
            defender.setItemSlot(Oad2Bonuses.slotFor(stack), stack);
        }
        equip(defender);
        return defender;
    }

    private static float taken(GameTestHelper helper, Player defender, float hit) {
        float before = defender.getHealth();
        defender.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(helper.makeMockPlayer(GameType.SURVIVAL)), hit);
        return before - defender.getHealth();
    }

    /**
     * Attack reach comes from the held weapon and block reach from the best digging tool carried, each counting research up to its own tier.
     * A held Pink Sapphire spear gives two levels of attack reach, a carried Mythril sword adds nothing, and an Aetherite pickaxe gives eight levels of block reach.
     */
    public static void reachFollowsHeldWeaponAndCarriedTools(GameTestHelper helper) {
        Player base = carrying(helper, ResearchData.EMPTY);
        Player researched = carrying(helper, maxed());
        assertNear(helper, (float) (researched.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE) - base.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE)),
                0.2F * 2, "Entity reach");
        assertNear(helper, (float) (researched.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE) - base.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE)),
                0.2F * 8, "Block reach");
        AttackRange range = base.getMainHandItem().get(DataComponents.ATTACK_RANGE);
        assertNear(helper, range.effectiveMaxRange(researched) - range.effectiveMaxRange(base), 0.2F * 2, "Spear reach");
        helper.succeed();
    }

    private static Player carrying(GameTestHelper helper, ResearchData research) {
        Player player = player(helper, research, EquipmentSlot.MAINHAND, tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.SPEAR));
        player.getInventory().setItem(9, new ItemStack(tool(Oad2Tier.MYTHRIL, Oad2ToolType.SWORD)));
        player.getInventory().setItem(10, new ItemStack(tool(Oad2Tier.AETHERITE, Oad2ToolType.PICKAXE)));
        player.getInventory().setItem(11, new ItemStack(tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.SHOVEL)));
        Oad2Bonuses.refreshReach(player);
        return player;
    }

    /** Burns, wither and poison re-send a hurt player's velocity, which cuts sprint momentum, and a blaze's fireball knocks them back. Unshaken under Empyrium leggings stops both. */
    public static void unshakenKeepsMomentumThroughFire(GameTestHelper helper) {
        Item leggings = Oad2Items.ARMOR.get(Oad2Tier.EMPYRIUM).get(ArmorType.LEGGINGS);
        ResearchData unshaken = research(Oad2Tier.EMPYRIUM, ResearchUpgrade.UNSHAKEN);
        var sources = helper.getLevel().damageSources();
        for (DamageSource source : List.of(sources.onFire(), sources.wither(), sources.magic(), sources.starve())) {
            helper.assertTrue(resendsVelocity(helper, ResearchData.EMPTY, leggings, source), source.getMsgId() + " kept a plain player's momentum");
            helper.assertFalse(resendsVelocity(helper, unshaken, leggings, source), source.getMsgId() + " cut an Unshaken player's momentum");
        }
        helper.assertTrue(fireballPushes(helper, ResearchData.EMPTY, leggings) > 0.1, "A fireball didn't push a plain player");
        helper.assertValueEqual(fireballPushes(helper, unshaken, leggings), 0.0, "Fireball push on an Unshaken player");
        helper.succeed();
    }

    private static boolean resendsVelocity(GameTestHelper helper, ResearchData research, Item leggings, DamageSource source) {
        Player player = player(helper, research, EquipmentSlot.LEGS, leggings);
        player.hurtServer(helper.getLevel(), source, 1);
        return player.syncVelocity;
    }

    /** A full Signature Collection adds an extra diamond to 1% of diamond ores per Signature, even with a vanilla pickaxe that Bonus Ore doesn't reach. */
    public static void collectionAddsOreDrops(GameTestHelper helper) {
        GameTestStats stats = new GameTestStats(helper);
        helper.setBlock(BLOCK, Blocks.DIAMOND_ORE);
        BlockPos pos = helper.absolutePos(BLOCK);
        BlockState ore = helper.getLevel().getBlockState(pos);
        Player player = player(helper, maxed(), EquipmentSlot.MAINHAND, Items.DIAMOND_PICKAXE);
        helper.getLevel().getRandom().setSeed(stats.nextSeed());
        for (int i = 0; i < BONUS_ORE_TRIALS; i++) {
            ResearchMining.onBlockBroken(helper.getLevel(), player, pos, ore);
        }
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2));
        int extra = drops.stream().filter(drop -> drop.getItem().is(Items.DIAMOND)).mapToInt(drop -> drop.getItem().getCount()).sum();
        drops.forEach(ItemEntity::discard);
        stats.assertBinomial("Collection extra diamonds", extra, BONUS_ORE_TRIALS, collectionBoost() - 1);
        helper.succeed();
    }

    /** A full Signature Collection adds an arrow per Signature to 100 dropped arrows. A sword stays a single sword. */
    public static void collectionAddsMobLoot(GameTestHelper helper) {
        Player killer = player(helper, maxed(), EquipmentSlot.MAINHAND, Items.DIAMOND_SWORD);
        List<ItemStack> dropped = new ArrayList<>();
        Consumer<ItemStack> loot = SignatureCollection.loot(killer, helper.getLevel(), dropped::add);
        loot.accept(new ItemStack(Items.ARROW, 100));
        loot.accept(new ItemStack(Items.DIAMOND_SWORD));
        helper.assertValueEqual(dropped.stream().filter(stack -> stack.is(Items.ARROW)).mapToInt(ItemStack::getCount).sum(), 100 + SignatureCollection.signatures().size(), "Arrows dropped");
        helper.assertValueEqual(dropped.stream().filter(stack -> stack.is(Items.DIAMOND_SWORD)).count(), 1L, "Swords dropped");
        helper.succeed();
    }

    private static double fireballPushes(GameTestHelper helper, ResearchData research, Item leggings) {
        Player player = player(helper, research, EquipmentSlot.LEGS, leggings);
        SmallFireball fireball = new SmallFireball(helper.getLevel(), 0, 0, 0, new Vec3(1, 0, 0));
        player.hurtServer(helper.getLevel(), helper.getLevel().damageSources().fireball(fireball, null), 1);
        return player.getDeltaMovement().horizontalDistance();
    }

    /** Yield adds 12% more diamonds when mining with a Mythril pickaxe: 3% a level for the four levels up to Mythril. Eternium's two don't reach it. */
    public static void bonusOreSometimesDropsAnother(GameTestHelper helper) {
        GameTestStats stats = new GameTestStats(helper);
        ResearchData research = ResearchData.EMPTY;
        for (Oad2Tier tier : List.of(Oad2Tier.PINK_SAPPHIRE, Oad2Tier.MYTHRIL, Oad2Tier.ETERNIUM)) {
            research = research.upgrade(tier, ResearchUpgrade.BONUS_ORE).upgrade(tier, ResearchUpgrade.BONUS_ORE);
        }
        helper.setBlock(BLOCK, Blocks.DIAMOND_ORE);
        BlockPos pos = helper.absolutePos(BLOCK);
        BlockState ore = helper.getLevel().getBlockState(pos);
        Player player = player(helper, research, EquipmentSlot.MAINHAND, tool(Oad2Tier.MYTHRIL, Oad2ToolType.PICKAXE));
        helper.getLevel().getRandom().setSeed(stats.nextSeed());
        for (int i = 0; i < BONUS_ORE_TRIALS; i++) {
            ResearchMining.onBlockBroken(helper.getLevel(), player, pos, ore);
        }
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2));
        int extra = drops.stream().filter(drop -> drop.getItem().is(Items.DIAMOND)).mapToInt(drop -> drop.getItem().getCount()).sum();
        drops.forEach(ItemEntity::discard);
        stats.assertBinomial("Bonus Ore extra diamonds", extra, BONUS_ORE_TRIALS, ResearchUpgrade.BONUS_ORE.effects().getFirst().step() * 4 / 100.0);
        helper.succeed();
    }

    /**
     * Farmland tilled with a fully researched Eternium hoe gives crops on it a 96% chance of a second growth roll. Wheat on dry farmland
     * grows 1 tick in 13, so a tick now grows it with chance 1 - (12/13)(1 - 0.96/13).
     */
    public static void harvestResearchSpeedsGrowth(GameTestHelper helper) {
        GameTestStats stats = new GameTestStats(helper);
        ResearchData research = ResearchData.EMPTY;
        for (Oad2Tier tier : Oad2Tier.values()) {
            research = research.upgrade(tier, ResearchUpgrade.CROP_HARVEST).upgrade(tier, ResearchUpgrade.CROP_HARVEST);
        }
        helper.setBlock(BLOCK, Blocks.DIRT);
        helper.setBlock(BLOCK.above(), Blocks.AIR);
        Player player = player(helper, research, EquipmentSlot.MAINHAND, tool(Oad2Tier.ETERNIUM, Oad2ToolType.HOE));
        BlockPos soil = helper.absolutePos(BLOCK);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(soil), Direction.UP, soil, false)));
        helper.assertBlockProperty(BLOCK, FarmlandBlock.MOISTURE, 0);
        BlockPos crop = soil.above();
        helper.assertTrue(helper.getLevel().getRawBrightness(crop, 0) >= 9, "Too dark for wheat to grow");

        helper.getLevel().getRandom().setSeed(stats.nextSeed());
        RandomSource random = RandomSource.create(stats.nextSeed());
        int grew = 0;
        for (int i = 0; i < HARVEST_TRIALS; i++) {
            helper.getLevel().setBlock(crop, Blocks.WHEAT.defaultBlockState(), Block.UPDATE_CLIENTS);
            helper.getLevel().getBlockState(crop).randomTick(helper.getLevel(), crop, random);
            grew += ((CropBlock) Blocks.WHEAT).getAge(helper.getLevel().getBlockState(crop)) > 0 ? 1 : 0;
        }
        double bonus = ResearchUpgrade.CROP_HARVEST.effects().getFirst().step() * 2 * Oad2Tier.values().length / 100.0;
        stats.assertBinomial("Wheat ticks that grew", grew, HARVEST_TRIALS, 1 - 12 / 13.0 * (1 - bonus / 13));
        helper.succeed();
    }

    /** With Kinship every wolf takes the first bone; vanilla tames one in three. */
    public static void kinshipBefriendsOnTheFirstTry(GameTestHelper helper) {
        Player player = player(helper, research(Oad2Tier.MYTHRIL, ResearchUpgrade.KINSHIP), EquipmentSlot.CHEST, Oad2Items.ARMOR.get(Oad2Tier.MYTHRIL).get(ArmorType.CHESTPLATE));
        for (int i = 0; i < 20; i++) {
            Wolf wolf = helper.spawnWithNoFreeWill(EntityTypes.WOLF, BLOCK.above());
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BONE));
            wolf.mobInteract(player, InteractionHand.MAIN_HAND);
            helper.assertTrue(wolf.isTame(), "A wolf refused a Kinship player's first bone");
            wolf.discard();
        }
        helper.succeed();
    }

    /**
     * Fifteen ticks of draw is a 69% power shot, but with Marksman it counts as 21: a full-power critical
     * arrow. A crossbow loads in 18 ticks instead of 25.
     */
    public static void marksmanDrawsFaster(GameTestHelper helper) {
        ResearchData marksman = research(Oad2Tier.AETHERITE, ResearchUpgrade.MARKSMAN);
        AbstractArrow plain = shoot(helper, ResearchData.EMPTY, 15);
        AbstractArrow researched = shoot(helper, marksman, 15);
        helper.assertFalse(plain.isCritArrow(), "A 15 tick draw shot a critical arrow");
        helper.assertTrue(researched.isCritArrow(), "A 15 tick Marksman draw wasn't critical");
        assertNear(helper, (float) plain.getDeltaMovement().length(), 3 * BowItem.getPowerForTime(15), 0.1F, "Plain arrow speed");
        assertNear(helper, (float) researched.getDeltaMovement().length(), 3, 0.1F, "Marksman arrow speed");

        helper.assertValueEqual(CrossbowItem.getChargeDuration(new ItemStack(Items.CROSSBOW), archer(helper, ResearchData.EMPTY)), 25, "Crossbow charge");
        helper.assertValueEqual(CrossbowItem.getChargeDuration(new ItemStack(Items.CROSSBOW), archer(helper, marksman)), 18, "Marksman crossbow charge");
        helper.succeed();
    }

    private static Player archer(GameTestHelper helper, ResearchData research) {
        Player player = player(helper, research, EquipmentSlot.MAINHAND, Items.BOW);
        player.getInventory().setItem(21, new ItemStack(Items.ARROW, 8));
        return player;
    }

    private static AbstractArrow shoot(GameTestHelper helper, ResearchData research, int ticks) {
        Player player = archer(helper, research);
        Vec3 feet = helper.absoluteVec(Vec3.atBottomCenterOf(BLOCK.above()));
        player.snapTo(feet.x, feet.y, feet.z, 0, 0);
        ItemStack bow = player.getMainHandItem();
        bow.releaseUsing(helper.getLevel(), player, bow.getUseDuration(player) - ticks);
        AbstractArrow arrow = helper.getLevel().getEntitiesOfClass(AbstractArrow.class, new AABB(feet, feet).inflate(4)).getFirst();
        arrow.discard();
        return arrow;
    }

    /**
     * Each tick in lava, a stride is 0.02, halved by drag, and Depth Strider III doesn't help. With Molten Stride under Empyrium boots it
     * works as in water: walking speed, and land's drag of 0.546.
     */
    public static void moltenStrideSwimsLava(GameTestHelper helper) {
        helper.setBlock(BLOCK, Blocks.STONE);
        assertNear(helper, lavaStride(helper, ResearchData.EMPTY), 0.02F * 0.5F, "Stride without research");
        assertNear(helper, lavaStride(helper, research(Oad2Tier.EMPYRIUM, ResearchUpgrade.MOLTEN_STRIDE)), 0.1F * 0.54600006F, "Molten Stride");
        helper.succeed();
    }

    private static float lavaStride(GameTestHelper helper, ResearchData research) {
        ItemStack boots = new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.EMPYRIUM).get(ArmorType.BOOTS));
        boots.enchant(enchantment(helper, Enchantments.DEPTH_STRIDER), 3);
        Player player = player(helper, research, EquipmentSlot.FEET, Items.AIR);
        player.setItemSlot(EquipmentSlot.FEET, boots);
        equip(player);
        player.setSpeed((float) player.getAttributeValue(Attributes.MOVEMENT_SPEED));
        Vec3 feet = helper.absoluteVec(Vec3.atBottomCenterOf(BLOCK.above()));
        player.snapTo(feet.x, feet.y, feet.z, 0, 0);
        player.setOnGround(true);
        player.setDeltaMovement(0, -0.1, 0);
        try {
            Method travelInLava = LivingEntity.class.getDeclaredMethod("travelInLava", Vec3.class, double.class, boolean.class, double.class);
            travelInLava.setAccessible(true);
            travelInLava.invoke(player, new Vec3(0, 0, 1), player.getGravity(), true, player.getY());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        return (float) player.getDeltaMovement().z;
    }

    /**
     * Vanilla tempts from 10 blocks. A cow's goal and a goat's sensor pick a player 25 blocks away holding wheat only under a researched Mythril
     * helmet, and a plain player at 12 doesn't beat that Herder to the goat.
     */
    @SuppressWarnings("removal")
    public static void herderTemptsFromThriceAsFar(GameTestHelper helper) {
        ResearchData herder = research(Oad2Tier.MYTHRIL, ResearchUpgrade.HERDER);
        helper.assertFalse(cowTempted(helper, ResearchData.EMPTY), "A cow followed a plain player from 25 blocks");
        helper.assertTrue(cowTempted(helper, herder), "A cow ignored a Herder player 25 blocks away");

        Goat goat = helper.spawnWithNoFreeWill(EntityTypes.GOAT, BLOCK);
        ServerPlayer far = tempter(helper, ResearchData.EMPTY, goat, 25);
        helper.assertTrue(goatTempter(helper, goat).isEmpty(), "A goat followed a plain player from 25 blocks");
        far.connection.disconnect(Component.empty());
        ServerPlayer farHerder = tempter(helper, herder, goat, 25);
        ServerPlayer near = tempter(helper, ResearchData.EMPTY, goat, 12);
        helper.assertTrue(goatTempter(helper, goat).filter(farHerder::equals).isPresent(), "A goat didn't follow the Herder player 25 blocks away");
        farHerder.connection.disconnect(Component.empty());
        near.connection.disconnect(Component.empty());
        goat.discard();
        helper.succeed();
    }

    /** The first ore needs the tier before it, like every other: a Netherite pickaxe, not a diamond one. */
    public static void pinkSapphireOreNeedsNetherite(GameTestHelper helper) {
        for (Block ore : List.of(Oad2Blocks.ORES.get(Oad2Tier.PINK_SAPPHIRE), Oad2Blocks.DEEPSLATE_ORES.get(Oad2Tier.PINK_SAPPHIRE))) {
            helper.assertFalse(new ItemStack(Items.DIAMOND_PICKAXE).isCorrectToolForDrops(ore.defaultBlockState()), "A diamond pickaxe harvests " + ore);
            helper.assertTrue(new ItemStack(Items.NETHERITE_PICKAXE).isCorrectToolForDrops(ore.defaultBlockState()), "A Netherite pickaxe can't harvest " + ore);
        }
        helper.succeed();
    }

    public static void secondWindSparesLungeHunger(GameTestHelper helper) {
        helper.assertValueEqual(lungeExhaustion(helper, ResearchData.EMPTY), 12F, "Lunge III without research");
        helper.assertValueEqual(lungeExhaustion(helper, research(Oad2Tier.MYTHRIL, ResearchUpgrade.SECOND_WIND)), 0F, "Lunge III with Second Wind");
        helper.succeed();
    }

    private static float lungeExhaustion(GameTestHelper helper, ResearchData research) {
        Player player = player(helper, research, EquipmentSlot.MAINHAND, tool(Oad2Tier.MYTHRIL, Oad2ToolType.SPEAR));
        new ApplyExhaustion(LevelBasedValue.perLevel(4)).apply(helper.getLevel(), 3, new EnchantedItemInUse(player.getMainHandItem(), EquipmentSlot.MAINHAND, player), player, player.position());
        try {
            Field exhaustion = FoodData.class.getDeclaredField("exhaustionLevel");
            exhaustion.setAccessible(true);
            return exhaustion.getFloat(player.getFoodData());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Fortune III gives more than one gem from some of 50 ores of every tier. Without it, each ore drops exactly one. */
    public static void fortuneMultipliesOreDrops(GameTestHelper helper) {
        ItemStack fortune = new ItemStack(Items.NETHERITE_PICKAXE);
        fortune.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE), 3);
        for (Block ore : Iterables.concat(Oad2Blocks.ORES.values(), Oad2Blocks.DEEPSLATE_ORES.values())) {
            int most = 0;
            for (int i = 0; i < 50; i++) {
                most = Math.max(most, gemsDropped(helper, ore, fortune));
            }
            helper.assertTrue(most > 1, ore + " never dropped more than one gem with Fortune III");
            helper.assertValueEqual(gemsDropped(helper, ore, new ItemStack(Items.NETHERITE_PICKAXE)), 1, ore + " drops without Fortune");
        }
        helper.succeed();
    }

    private static int gemsDropped(GameTestHelper helper, Block ore, ItemStack tool) {
        return Block.getDrops(ore.defaultBlockState(), helper.getLevel(), helper.absolutePos(BLOCK), null, null, tool).stream().mapToInt(ItemStack::getCount).sum();
    }

    /** Gravel falling onto a researched player in an Eternium helmet drops as an item; without research it lands on them as a block. */
    public static void moltenCrownBreaksFallingBlocks(GameTestHelper helper) {
        helper.assertTrue(gravelLandsOn(helper, ResearchData.EMPTY), "Gravel didn't land without research");
        helper.assertFalse(gravelLandsOn(helper, research(Oad2Tier.EMPYRIUM, ResearchUpgrade.MOLTEN_CROWN)), "Gravel landed on a Molten Crown player");
        helper.assertItemEntityPresent(Items.GRAVEL);
        helper.succeed();
    }

    @SuppressWarnings("removal")
    private static boolean gravelLandsOn(GameTestHelper helper, ResearchData research) {
        helper.setBlock(BLOCK, Blocks.AIR);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Services.PLATFORM.setResearch(player, research);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.ETERNIUM).get(ArmorType.HELMET)));
        player.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(BLOCK)));
        FallingBlockEntity gravel = FallingBlockEntity.fall(helper.getLevel(), helper.absolutePos(BLOCK.above(3)), Blocks.GRAVEL.defaultBlockState());
        for (int tick = 0; tick < 40 && gravel.isAlive(); tick++) {
            gravel.tick();
        }
        player.connection.disconnect(Component.empty());
        return helper.getLevel().getBlockState(helper.absolutePos(BLOCK)).is(Blocks.GRAVEL);
    }

    /** Spawned with free will, since that's what keeps its goals. */
    @SuppressWarnings("removal")
    private static boolean cowTempted(GameTestHelper helper, ResearchData research) {
        Cow cow = helper.spawn(EntityTypes.COW, BLOCK);
        ServerPlayer player = tempter(helper, research, cow, 25);
        boolean tempted = cow.getGoalSelector().getAvailableGoals().stream().filter(goal -> goal.getGoal() instanceof TemptGoal).findFirst().orElseThrow().canUse();
        cow.discard();
        player.connection.disconnect(Component.empty());
        return tempted;
    }

    private static Optional<Player> goatTempter(GameTestHelper helper, Goat goat) {
        SensorType.FOOD_TEMPTATIONS.create().tick(helper.getLevel(), goat);
        return goat.getBrain().getMemory(MemoryModuleType.TEMPTING_PLAYER);
    }

    @SuppressWarnings("removal")
    private static ServerPlayer tempter(GameTestHelper helper, ResearchData research, Mob animal, double distance) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Services.PLATFORM.setResearch(player, research);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.MYTHRIL).get(ArmorType.HELMET)));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT));
        player.snapTo(animal.position().add(distance, 0, 0));
        return player;
    }

    /** A researched owner's hit passes through their own wolf. Another player's hit, or an owner's without research, still lands. */
    public static void kinshipSparesYourPets(GameTestHelper helper) {
        ResearchData kinship = research(Oad2Tier.MYTHRIL, ResearchUpgrade.KINSHIP);
        helper.assertValueEqual(petDamage(helper, kinship, true), 0.0F, "Damage from a Kinship owner");
        assertNear(helper, petDamage(helper, kinship, false), 2.02F, "Damage from another Kinship player, with its 1% Collection boost");
        helper.assertValueEqual(petDamage(helper, ResearchData.EMPTY, true), 2.0F, "Damage from an owner without research");
        helper.succeed();
    }

    private static float petDamage(GameTestHelper helper, ResearchData research, boolean byOwner) {
        Item chestplate = Oad2Items.ARMOR.get(Oad2Tier.MYTHRIL).get(ArmorType.CHESTPLATE);
        Player owner = player(helper, research, EquipmentSlot.CHEST, chestplate);
        Player attacker = byOwner ? owner : player(helper, research, EquipmentSlot.CHEST, chestplate);
        Wolf wolf = helper.spawnWithNoFreeWill(EntityTypes.WOLF, BLOCK.above());
        wolf.tame(owner);
        float before = wolf.getHealth();
        wolf.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(attacker), 2.0F);
        float dealt = before - wolf.getHealth();
        wolf.discard();
        return dealt;
    }

    /** A 10 point orb mends 20 durability, Mending's 2 a point, or 40 under a researched Eternium helmet. */
    @SuppressWarnings("removal")
    public static void prismaticMendingDoublesRepair(GameTestHelper helper) {
        helper.assertValueEqual(mended(helper, ResearchData.EMPTY), 20, "Durability mended without research");
        helper.assertValueEqual(mended(helper, research(Oad2Tier.ETERNIUM, ResearchUpgrade.PRISMATIC_MENDING)), 40, "Durability mended with Prismatic Mending");
        helper.succeed();
    }

    @SuppressWarnings("removal")
    private static int mended(GameTestHelper helper, ResearchData research) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Services.PLATFORM.setResearch(player, research);
        ItemStack helmet = new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.ETERNIUM).get(ArmorType.HELMET));
        helmet.enchant(enchantment(helper, Enchantments.MENDING), 1);
        helmet.setDamageValue(100);
        player.setItemSlot(EquipmentSlot.HEAD, helmet);
        new ExperienceOrb(helper.getLevel(), player.getX(), player.getY(), player.getZ(), 10).playerTouch(player);
        player.connection.disconnect(Component.empty());
        return 100 - helmet.getDamageValue();
    }

    /** Siphon's pull fades over 16 blocks instead of 8: at 10 blocks it's (1 - d / 16)^2 * 0.1 toward the player, and at 17 there's none. */
    @SuppressWarnings("removal")
    public static void siphonPullFadesOverSixteenBlocks(GameTestHelper helper) {
        Item leggings = Oad2Items.ARMOR.get(Oad2Tier.PINK_SAPPHIRE).get(ArmorType.LEGGINGS);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Services.PLATFORM.setResearch(player, research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.SIPHON));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(leggings));
        Vec3 feet = helper.absoluteVec(Vec3.atBottomCenterOf(BLOCK.above()));
        player.snapTo(feet);
        double distance = Math.sqrt(10 * 10 + player.getEyeHeight() / 2 * player.getEyeHeight() / 2);
        double expected = 10 / distance * Math.pow(1 - distance / Oad2Config.SIPHON_RANGE.get(), 2) * 0.1;
        assertNear(helper, (float) followPull(helper, feet.add(10, 0, 0)), (float) expected, "Pull at 10 blocks");
        assertNear(helper, (float) followPull(helper, feet.add(17, 0, 0)), 0, "Pull at 17 blocks");
        player.connection.disconnect(Component.empty());
        helper.succeed();
    }

    private static double followPull(GameTestHelper helper, Vec3 at) {
        ExperienceOrb orb = new ExperienceOrb(helper.getLevel(), at.x, at.y, at.z, 1);
        orb.setDeltaMovement(Vec3.ZERO);
        try {
            Method follow = ExperienceOrb.class.getDeclaredMethod("followNearbyPlayer");
            follow.setAccessible(true);
            follow.invoke(orb);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        orb.discard();
        return -orb.getDeltaMovement().x;
    }

    /** Every upgrade maxed at every tier, as a late game player would have it. */
    /** A maxed player owns every Signature, each stretching their hits by 1%. */
    private static float collectionBoost() {
        return 1 + SignatureCollection.signatures().size() / 100F;
    }

    private static ResearchData maxed() {
        ResearchData research = ResearchData.EMPTY;
        for (Oad2Tier tier : Oad2Tier.values()) {
            research = research.withMaxedUpgrades(tier);
        }
        return research;
    }

    private static ItemStack maxedSword(GameTestHelper helper) {
        ItemStack sword = new ItemStack(tool(Oad2Tier.ETERNIUM, Oad2ToolType.SWORD));
        sword.enchant(enchantment(helper, Enchantments.SHARPNESS), 5);
        return sword;
    }

    private static Player armored(GameTestHelper helper, ResearchData research, Oad2Tier tier) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, research);
        Oad2Items.ARMOR.get(tier).values().forEach(piece -> player.setItemSlot(Oad2Bonuses.slotFor(new ItemStack(piece)), new ItemStack(piece)));
        equip(player);
        return player;
    }

    /** A pig with 100 health, so no hit kills it. */
    private static Pig toughPig(GameTestHelper helper) {
        Pig pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, BLOCK.above());
        pig.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
        pig.setHealth(100);
        return pig;
    }

    /** A fully charged, uncritical melee hit through the real attack path, returning the health it took. Only server players get Sharpness. */
    @SuppressWarnings("removal")
    private static float hit(GameTestHelper helper, ResearchData research, ItemStack weapon, LivingEntity target) {
        ServerPlayer attacker = helper.makeMockServerPlayerInLevel();
        Services.PLATFORM.setResearch(attacker, research);
        attacker.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        equip(attacker);
        try {
            Field ticker = LivingEntity.class.getDeclaredField("attackStrengthTicker");
            ticker.setAccessible(true);
            ticker.setInt(attacker, 100);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        float before = target.getHealth();
        attacker.attack(target);
        float dealt = before - target.getHealth();
        if (target instanceof Pig) {
            target.discard();
        }
        attacker.connection.disconnect(Component.empty());
        return dealt;
    }

    /**
     * Mock players never tick, so this applies their gear the way a tick would: item attributes, enchantment effects, and each loader's
     * equipment change event, which OAD2's own bonuses listen to.
     */
    private static void equip(LivingEntity entity) {
        try {
            Method detect = LivingEntity.class.getDeclaredMethod("detectEquipmentUpdates");
            detect.setAccessible(true);
            detect.invoke(entity);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Holder<Enchantment> enchantment(GameTestHelper helper, ResourceKey<Enchantment> key) {
        return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }

    private static void assertNear(GameTestHelper helper, float actual, float expected, String label) {
        assertNear(helper, actual, expected, 1e-4F, label);
    }

    private static void assertNear(GameTestHelper helper, float actual, float expected, float tolerance, String label) {
        helper.assertTrue(Math.abs(actual - expected) < tolerance, label + ": " + actual + ", expected " + expected);
    }

    private static Pig ignitedPig(GameTestHelper helper, Player attacker, Item sword) {
        Pig pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, BLOCK);
        new Ignite(LevelBasedValue.perLevel(4)).apply(helper.getLevel(), 1, new EnchantedItemInUse(new ItemStack(sword), EquipmentSlot.MAINHAND, attacker, stack -> {
        }), pig, pig.position());
        return pig;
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

    /** Pink Sapphire discovered, with the diamonds and gem for Prospector's first level but no gear. */
    private static Player canAffordProspector(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, ResearchData.EMPTY.discover(Oad2Tier.PINK_SAPPHIRE));
        player.getInventory().add(new ItemStack(Items.DIAMOND, ResearchUpgrade.PROSPECTOR.cost(1)));
        player.getInventory().add(new ItemStack(Oad2Items.MATERIALS.get(Oad2Tier.PINK_SAPPHIRE), ResearchUpgrade.PROSPECTOR.gemCost(1)));
        return player;
    }

    private static ResearchData research(Oad2Tier tier, ResearchUpgrade upgrade) {
        return ResearchData.EMPTY.upgrade(tier, upgrade);
    }

    /** Two of a tier's templates craft only from the previous tier's template, and the first tier's from a Netherite Upgrade. None copy themselves. */
    public static void previousTemplatesUpgradeIntoTheNextOne(GameTestHelper helper) {
        for (Oad2Tier tier : Oad2Tier.values()) {
            Item template = Oad2Items.UPGRADE_TEMPLATES.get(tier);
            Item previous = tier.previous().map(Oad2Items.UPGRADE_TEMPLATES::get).orElse(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE);
            helper.assertTrue(craftTemplate(helper, tier, previous).filter(stack -> stack.is(template) && stack.getCount() == 2).isPresent(), "No two " + tier + " templates from " + previous);
            for (Oad2Tier other : Oad2Tier.values()) {
                Item base = Oad2Items.UPGRADE_TEMPLATES.get(other);
                if (base != previous) {
                    helper.assertTrue(craftTemplate(helper, tier, base).isEmpty(), tier + " template crafted from a " + other + " one");
                }
            }
            if (tier.previous().isPresent()) {
                helper.assertTrue(craftTemplate(helper, tier, Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE).isEmpty(), tier + " template crafted from a Netherite Upgrade");
            }
        }
        helper.succeed();
    }

    private static Optional<ItemStack> craftTemplate(GameTestHelper helper, Oad2Tier tier, Item base) {
        ItemStack gem = new ItemStack(Oad2Items.MATERIALS.get(tier));
        CraftingInput input = CraftingInput.of(3, 3, List.of(gem, new ItemStack(base), gem, gem, new ItemStack(Items.COBBLED_DEEPSLATE), gem, gem, gem, gem));
        return helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel()).map(recipe -> recipe.value().assemble(input));
    }

    private static Item tool(Oad2Tier tier, Oad2ToolType type) {
        return Oad2Items.TOOLS.get(tier).get(type);
    }
}
