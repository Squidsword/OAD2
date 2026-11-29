package squidsword.oad2.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.AttackRange;
import squidsword.oad2.bonus.Oad2Bonuses;
import java.util.List;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAssets;
import squidsword.oad2.Constants;
import java.util.Optional;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.Ignite;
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
import squidsword.oad2.research.Bountiful;
import squidsword.oad2.research.Deepdelve;
import squidsword.oad2.research.MoltenEdge;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.research.ResearchTableMenu;
import squidsword.oad2.research.Everburn;
import squidsword.oad2.research.Foresight;
import squidsword.oad2.research.Horsemanship;
import squidsword.oad2.research.Quickfire;
import squidsword.oad2.research.ResearchUpgrade;
import squidsword.oad2.research.Torchbearer;
import squidsword.oad2.research.Undying;
import squidsword.oad2.research.Voidstep;

/** Loader-neutral bodies for the research GameTests. Each loader registers them under its own GameTest API. */
public final class ResearchGameTests {

    private static final BlockPos BLOCK = BlockPos.ZERO;
    private static final int UNDYING_TRIALS = 2000;
    private static final int BOUNTIFUL_TRIALS = 2000;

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

        helper.setBlock(BLOCK, Blocks.OBSIDIAN);
        float obsidian = progress(helper, player(helper, research(Oad2Tier.BLACK_OPAL, ResearchUpgrade.DEEPDELVE), EquipmentSlot.MAINHAND, blackOpal));
        float obsidianBase = progress(helper, player(helper, ResearchData.EMPTY, EquipmentSlot.MAINHAND, blackOpal));
        helper.assertValueEqual(obsidian, obsidianBase * Deepdelve.SPEED, "Black Opal pickaxe on obsidian");
        helper.succeed();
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

    /** A happy ghast flies 20% faster for a rider with Horsemanship under Mythril leggings. */
    public static void horsemanshipSpeedsHappyGhasts(GameTestHelper helper) {
        HappyGhast ghast = helper.spawn(EntityTypes.HAPPY_GHAST, BLOCK.above());
        Item leggings = Oad2Items.ARMOR.get(Oad2Tier.MYTHRIL).get(ArmorType.LEGGINGS);
        double plain = riddenInput(ghast, player(helper, ResearchData.EMPTY, EquipmentSlot.LEGS, leggings));
        double researched = riddenInput(ghast, player(helper, research(Oad2Tier.MYTHRIL, ResearchUpgrade.HORSEMANSHIP), EquipmentSlot.LEGS, leggings));
        helper.assertValueEqual((float) (researched / plain), 1 + Horsemanship.SPEED_BONUS, "Happy ghast speed with Horsemanship");
        helper.succeed();
    }

    private static double riddenInput(HappyGhast ghast, Player rider) {
        rider.zza = 1;
        try {
            Method getRiddenInput = HappyGhast.class.getDeclaredMethod("getRiddenInput", Player.class, Vec3.class);
            getRiddenInput.setAccessible(true);
            return ((Vec3) getRiddenInput.invoke(ghast, rider, Vec3.ZERO)).length();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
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

    /** Middle-clicking with a researched Pink Sapphire pickaxe places a torch from deep in the inventory, for free with Everlit on an Empyrium one; without the research it does nothing. */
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
        helper.setBlock(BLOCK, Blocks.STONE);
        helper.setBlock(BLOCK.above(), Blocks.AIR);
        Player player = player(helper, research, EquipmentSlot.MAINHAND, pickaxe);
        ItemStack torches = new ItemStack(Items.TORCH, 5);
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

    /** Coal placed through the furnace screen by a researched player in an Empyrium helmet burns 2400 ticks instead of 1600. */
    public static void everburnLengthensFuel(GameTestHelper helper) {
        Item helmet = Oad2Items.ARMOR.get(Oad2Tier.EMPYRIUM).get(ArmorType.HELMET);
        helper.assertValueEqual(burnTime(helper, ResearchData.EMPTY, helmet), 1600, "Unresearched coal burn time");
        helper.assertValueEqual(burnTime(helper, research(Oad2Tier.EMPYRIUM, ResearchUpgrade.EVERBURN), helmet), Everburn.burnTime(1600), "Everburn coal burn time");
        helper.succeed();
    }

    private static int burnTime(GameTestHelper helper, ResearchData research, Item helmet) {
        helper.setBlock(BLOCK, Blocks.AIR);
        helper.setBlock(BLOCK, Blocks.FURNACE);
        AbstractFurnaceBlockEntity furnace = helper.getBlockEntity(BLOCK, AbstractFurnaceBlockEntity.class);
        Player player = player(helper, research, EquipmentSlot.HEAD, helmet);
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
        helper.succeed();
    }

    private static boolean tramples(GameTestHelper helper, ResearchData research, boolean featherFalling) {
        helper.setBlock(BLOCK, Blocks.FARMLAND);
        ItemStack boots = new ItemStack(Oad2Items.ARMOR.get(Oad2Tier.AETHERITE).get(ArmorType.BOOTS));
        if (featherFalling) {
            boots.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FEATHER_FALLING), 1);
        }
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, research);
        player.setItemSlot(EquipmentSlot.FEET, boots);
        BlockPos pos = helper.absolutePos(BLOCK);
        Blocks.FARMLAND.fallOn(helper.getLevel(), helper.getLevel().getBlockState(pos), pos, player, 10);
        return !helper.getLevel().getBlockState(pos).is(Blocks.FARMLAND);
    }

    /** An Infinity bow keeps tipped arrows when an Aetherite sword is carried with Fletcher; otherwise each shot uses one up. */
    public static void fletcherExtendsInfinity(GameTestHelper helper) {
        ResearchData fletcher = research(Oad2Tier.AETHERITE, ResearchUpgrade.FLETCHER);
        helper.assertValueEqual(arrowsLeft(helper, ResearchData.EMPTY, true, Items.TIPPED_ARROW), 4, "Tipped arrows without research");
        helper.assertValueEqual(arrowsLeft(helper, fletcher, true, Items.TIPPED_ARROW), 5, "Tipped arrows with Fletcher");
        helper.assertValueEqual(arrowsLeft(helper, fletcher, true, Items.SPECTRAL_ARROW), 5, "Spectral arrows with Fletcher");
        helper.assertValueEqual(arrowsLeft(helper, fletcher, false, Items.TIPPED_ARROW), 4, "Tipped arrows with Fletcher but no Infinity");
        helper.succeed();
    }

    private static int arrowsLeft(GameTestHelper helper, ResearchData research, boolean infinity, Item arrow) {
        Player player = player(helper, research, EquipmentSlot.MAINHAND, tool(Oad2Tier.AETHERITE, Oad2ToolType.SWORD));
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

    /** A Pink Sapphire hoe with Bountiful drops an extra wheat from 30% of mature harvests; nothing without the research or from young wheat. */
    public static void bountifulSometimesDropsMore(GameTestHelper helper) {
        GameTestStats stats = new GameTestStats(helper);
        Item hoe = tool(Oad2Tier.PINK_SAPPHIRE, Oad2ToolType.HOE);
        BlockState mature = ((CropBlock) Blocks.WHEAT).getStateForAge(7);
        ResearchData bountiful = research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.BOUNTIFUL);
        helper.assertValueEqual(extraHarvests(helper, stats, ResearchData.EMPTY, hoe, mature, 50), 0, "extra wheat without research");
        helper.assertValueEqual(extraHarvests(helper, stats, bountiful, hoe, Blocks.WHEAT.defaultBlockState(), 50), 0, "extra wheat from young wheat");
        int extra = extraHarvests(helper, stats, bountiful, hoe, mature, BOUNTIFUL_TRIALS);
        stats.assertBinomial("Bountiful extra wheat", extra, BOUNTIFUL_TRIALS, Bountiful.CHANCE);
        helper.succeed();
    }

    private static int extraHarvests(GameTestHelper helper, GameTestStats stats, ResearchData research, Item hoe, BlockState crop, int trials) {
        BlockPos pos = helper.absolutePos(BLOCK);
        AABB area = new AABB(pos).inflate(2);
        for (int i = 0; i < trials; i++) {
            Player player = player(helper, research, EquipmentSlot.MAINHAND, hoe);
            player.getRandom().setSeed(stats.nextSeed());
            Bountiful.harvest(helper.getLevel(), player, pos, crop);
        }
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, area);
        int wheat = drops.stream().filter(drop -> drop.getItem().is(Items.WHEAT)).mapToInt(drop -> drop.getItem().getCount()).sum();
        drops.forEach(ItemEntity::discard);
        return wheat;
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

    /** Ten experience points become twelve in researched Pink Sapphire leggings. */
    public static void siphonBoostsExperience(GameTestHelper helper) {
        Item leggings = Oad2Items.ARMOR.get(Oad2Tier.PINK_SAPPHIRE).get(ArmorType.LEGGINGS);
        helper.assertValueEqual(experienceFrom(helper, ResearchData.EMPTY, leggings, 10), 10, "Experience without research");
        helper.assertValueEqual(experienceFrom(helper, research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.SIPHON), leggings, 10), 12, "Experience with Siphon");
        helper.succeed();
    }

    private static int experienceFrom(GameTestHelper helper, ResearchData research, Item leggings, int points) {
        Player player = player(helper, research, EquipmentSlot.LEGS, leggings);
        player.giveExperiencePoints(points);
        return player.totalExperience;
    }

    /** Vanilla drops 100 of a level-30 player's 1395 points on death; researched Pink Sapphire boots drop them all. */
    public static void afterglowDropsAllExperience(GameTestHelper helper) {
        Item boots = Oad2Items.ARMOR.get(Oad2Tier.PINK_SAPPHIRE).get(ArmorType.BOOTS);
        helper.assertValueEqual(deathExperience(helper, ResearchData.EMPTY, boots), 100, "Death experience without research");
        helper.assertValueEqual(deathExperience(helper, research(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.AFTERGLOW), boots), 1395, "Death experience with Afterglow");
        helper.succeed();
    }

    private static int deathExperience(GameTestHelper helper, ResearchData research, Item boots) {
        Player player = player(helper, research, EquipmentSlot.FEET, boots);
        player.giveExperienceLevels(30);
        return player.getExperienceReward(helper.getLevel(), null);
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
        helper.assertTrue(Math.abs(barbed - 2.0F * Barbed.DAMAGE) < 1e-4, "Thorns with Barbed dealt " + barbed);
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

    /** An upgrade costs its previous material plus one of the tier's own gem: without the gem nothing is taken, with it both are. */
    public static void upgradesCostTheTiersOwnGem(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, ResearchData.EMPTY.discover(Oad2Tier.PINK_SAPPHIRE));
        ResearchTableMenu menu = new ResearchTableMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));
        Item pinkSapphire = Oad2Items.MATERIALS.get(Oad2Tier.PINK_SAPPHIRE);
        int button = ResearchTableMenu.upgradeButton(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT);
        player.getInventory().add(new ItemStack(Items.DIAMOND, ResearchUpgrade.COMBAT.cost(1)));

        helper.assertFalse(menu.clickMenuButton(player, button), "Upgrade without Pink Sapphire");
        helper.assertValueEqual(player.getInventory().countItem(Items.DIAMOND), ResearchUpgrade.COMBAT.cost(1), "Diamonds kept");

        player.getInventory().add(new ItemStack(pinkSapphire));
        helper.assertTrue(menu.clickMenuButton(player, button), "Upgrade with Pink Sapphire");
        helper.assertValueEqual(player.getInventory().countItem(Items.DIAMOND), 0, "Diamonds taken");
        helper.assertValueEqual(player.getInventory().countItem(pinkSapphire), 0, "Pink Sapphire taken");
        helper.assertValueEqual(menu.level(Oad2Tier.PINK_SAPPHIRE, ResearchUpgrade.COMBAT), 1, "Combat level");
        helper.succeed();
    }

    public static void tutorialButtonMarksTheTutorialSeen(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Services.PLATFORM.setResearch(player, ResearchData.EMPTY.discover(Oad2Tier.PINK_SAPPHIRE));
        ResearchTableMenu menu = new ResearchTableMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BLOCK)));

        helper.assertTrue(menu.clickMenuButton(player, ResearchTableMenu.TUTORIAL_BUTTON), "Tutorial button");
        helper.assertTrue(Services.PLATFORM.getResearch(player).tutorialSeen(), "Tutorial seen");
        helper.assertTrue(Services.PLATFORM.getResearch(player).isDiscovered(Oad2Tier.PINK_SAPPHIRE), "Research kept");
        helper.succeed();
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

    private static ResearchData research(Oad2Tier tier, ResearchUpgrade upgrade) {
        return ResearchData.EMPTY.upgrade(tier, upgrade);
    }

    private static Item tool(Oad2Tier tier, Oad2ToolType type) {
        return Oad2Items.TOOLS.get(tier).get(type);
    }
}
