package squidsword.oad2.research;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Blocks;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.registry.Oad2Menus;

import java.util.Arrays;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

public class ResearchTableMenu extends AbstractContainerMenu {

    public static final int DISCOVER_COST = 24;
    /** Every upgrade also takes one of the tier's own gem, so a tier can't be maxed without finding its ore. */
    /** Holding the consume button can fire several clicks a tick, so the chime is spaced out. */
    private static final int CONSUME_SOUND_TICKS = 4;
    /** A consume this long after the last one counts as a fresh click rather than part of a hold. */
    private static final int CONSUME_HOLD_GAP = 10;
    private static final int CONSUME_FIRST_DOUBLING = 60;
    private static final int CONSUME_DOUBLING_SPEEDUP = 2;
    private static final int CONSUME_FASTEST_DOUBLING = 10;

    private static final Oad2Tier[] TIERS = Oad2Tier.values();
    private static final ResearchUpgrade[] UPGRADES = ResearchUpgrade.values();
    public static final String WELCOME_TUTORIAL = "welcome";
    /** The spotlight on the first mastered tier. */
    public static final String MASTERY_TUTORIAL = "mastery";
    /** Tutorials that open by themselves only once. Each has a button that marks it seen, after the discover, upgrade and consume buttons. */
    private static final List<String> TUTORIALS = Stream.concat(Stream.of(WELCOME_TUTORIAL, MASTERY_TUTORIAL), Arrays.stream(TIERS).map(ResearchTableMenu::discoveredTutorial)).toList();
    private static final int SEEN_BUTTON = TIERS.length * (UPGRADES.length + 2) + 1;

    /** The notice for discovering a tier. */
    public static String discoveredTutorial(Oad2Tier tier) {
        return "discovered/" + tier.id();
    }

    public static int seenButton(String tutorial) {
        return SEEN_BUTTON + TUTORIALS.indexOf(tutorial);
    }

    private final ContainerLevelAccess access;
    /** Opened with /research rather than from a table, so there's no block to stay near. */
    private final boolean portable;
    private long nextConsumeSound;
    private long lastConsume = -CONSUME_HOLD_GAP;
    private long holdStart;

    public ResearchTableMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public ResearchTableMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        this(containerId, access, false);
    }

    private ResearchTableMenu(int containerId, ContainerLevelAccess access, boolean portable) {
        super(Oad2Menus.RESEARCH_TABLE, containerId);
        this.access = access;
        this.portable = portable;
    }

    public static int discoverButton(Oad2Tier tier) {
        return tier.ordinal();
    }

    public static int upgradeButton(Oad2Tier tier, ResearchUpgrade upgrade) {
        return TIERS.length + tier.ordinal() * UPGRADES.length + upgrade.ordinal();
    }

    /** Diamond is null, since it isn't a tier. */
    public static int consumeButton(Oad2Tier tier) {
        return TIERS.length + TIERS.length * UPGRADES.length + materialIndex(tier);
    }

    /** Diamond, then each tier, in the order the Singularity lists them. */
    public static Oad2Tier material(int index) {
        return index == 0 ? null : TIERS[index - 1];
    }

    private static int materialIndex(Oad2Tier tier) {
        return tier == null ? 0 : tier.ordinal() + 1;
    }

    public static boolean canConsume(Oad2Tier tier, Player player) {
        return Services.PLATFORM.getResearch(player).isUnveiled(tier) && has(player, gem(tier), 1);
    }

    public static boolean canDiscover(Oad2Tier tier, Player player) {
        return Services.PLATFORM.getResearch(player).isUnlockable(tier) && canAfford(tier, DISCOVER_COST, player);
    }

    public static boolean canUpgrade(Oad2Tier tier, ResearchUpgrade upgrade, Player player) {
        ResearchData research = Services.PLATFORM.getResearch(player);
        int level = research.level(tier, upgrade);
        return research.isDiscovered(tier) && upgrade.appliesTo(tier) && (player.hasInfiniteMaterials() || upgrade.hasGear(player, tier)) && level < upgrade.maxLevel()
                && canAfford(tier, upgrade.cost(level + 1), player) && hasGemCost(tier, upgrade.gemCost(level + 1), player);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id >= 0 && id < TIERS.length) {
            Oad2Tier tier = TIERS[id];
            return canDiscover(tier, player) && purchase(player, tier, DISCOVER_COST, 0, SoundEvents.ENCHANTMENT_TABLE_USE,
                    research -> research.discover(tier));
        }
        int slot = id - TIERS.length;
        if (slot >= 0 && slot < TIERS.length * UPGRADES.length) {
            Oad2Tier tier = TIERS[slot / UPGRADES.length];
            ResearchUpgrade upgrade = UPGRADES[slot % UPGRADES.length];
            int next = Services.PLATFORM.getResearch(player).level(tier, upgrade) + 1;
            return canUpgrade(tier, upgrade, player) && purchase(player, tier, upgrade.cost(next), upgrade.gemCost(next), SoundEvents.SMITHING_TABLE_USE,
                    research -> research.upgrade(tier, upgrade));
        }
        int index = slot - TIERS.length * UPGRADES.length;
        if (index >= 0 && index <= TIERS.length) {
            Oad2Tier tier = material(index);
            if (!canConsume(tier, player)) {
                return false;
            }
            access.execute((level, pos) -> {
                long now = level.getGameTime();
                if (now - lastConsume > CONSUME_HOLD_GAP) {
                    holdStart = now;
                }
                ResearchData current = Services.PLATFORM.getResearch(player);
                int amount = count(player, gem(tier), consumeBatch(now - holdStart, current.consumed(tier)));
                take(player, gem(tier), amount);
                player.inventoryMenu.broadcastChanges();
                ResearchData research = current.consume(tier, amount);
                Services.PLATFORM.setResearch(player, research);
                Oad2Bonuses.refresh(player);
                if (now - lastConsume > CONSUME_HOLD_GAP) {
                    level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.0F, 0.6F);
                    nextConsumeSound = now + CONSUME_SOUND_TICKS;
                } else if (now >= nextConsumeSound) {
                    level.playSound(null, pos, SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.BLOCKS, 0.8F, 0.6F);
                    nextConsumeSound = now + CONSUME_SOUND_TICKS;
                }
                lastConsume = now;
            });
            return true;
        }
        int tutorial = id - SEEN_BUTTON;
        if (tutorial >= 0 && tutorial < TUTORIALS.size()) {
            access.execute((level, pos) -> Services.PLATFORM.setResearch(player, Services.PLATFORM.getResearch(player).withSeen(TUTORIALS.get(tutorial))));
            return true;
        }
        return false;
    }

    /** Each consume click doubles in worth while the button's held, each doubling 2 ticks sooner than the last, up to what the count can hold. */
    static int consumeBatch(long heldTicks, int consumed) {
        int doublings = 0;
        for (long step = CONSUME_FIRST_DOUBLING; heldTicks >= step && doublings < 31; doublings++) {
            heldTicks -= step;
            step = Math.max(CONSUME_FASTEST_DOUBLING, step - CONSUME_DOUBLING_SPEEDUP);
        }
        return (int) Math.min(1L << doublings, Integer.MAX_VALUE - (long) consumed);
    }

    public static Item gem(Oad2Tier tier) {
        return tier == null ? Items.DIAMOND : Oad2Items.MATERIALS.get(tier);
    }

    private boolean purchase(Player player, Oad2Tier tier, int cost, int gemCost, SoundEvent sound, UnaryOperator<ResearchData> change) {
        access.execute((level, pos) -> {
            take(player, Oad2Items.previousMaterial(tier), cost);
            take(player, gem(tier), gemCost);
            player.inventoryMenu.broadcastChanges();
            ResearchData research = change.apply(Services.PLATFORM.getResearch(player));
            Services.PLATFORM.setResearch(player, research);
            Retired.check(player, research);
            Oad2Bonuses.refresh(player);
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        });
        return true;
    }

    public static boolean canAfford(Oad2Tier tier, int cost, Player player) {
        return has(player, Oad2Items.previousMaterial(tier), cost);
    }

    public static boolean hasGemCost(Oad2Tier tier, int count, Player player) {
        return has(player, gem(tier), count);
    }

    /** Creative players pay nothing, so every price reads as met. */
    private static boolean has(Player player, Item item, int count) {
        return player.hasInfiniteMaterials() || player.getInventory().clearOrCountMatchingItems(stack -> stack.is(item), true, count, player.inventoryMenu.getCraftSlots()) >= count;
    }

    /** How many of the item, up to max, the player can pay. */
    private static int count(Player player, Item item, int max) {
        return player.hasInfiniteMaterials() ? max : Math.min(max, player.getInventory().clearOrCountMatchingItems(stack -> stack.is(item), true, max, player.inventoryMenu.getCraftSlots()));
    }

    private static void take(Player player, Item item, int count) {
        if (!player.hasInfiniteMaterials()) {
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(item), false, count, player.inventoryMenu.getCraftSlots());
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return portable || stillValid(access, player, Oad2Blocks.RESEARCH_TABLE);
    }

    public static MenuProvider portable(Player player) {
        return new SimpleMenuProvider((containerId, inventory, user) -> new ResearchTableMenu(containerId,
                ContainerLevelAccess.create(player.level(), player.blockPosition()), true), ResearchTableBlock.TITLE);
    }
}
