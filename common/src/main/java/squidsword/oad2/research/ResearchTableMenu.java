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
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Blocks;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.registry.Oad2Menus;

import java.util.function.UnaryOperator;

public class ResearchTableMenu extends AbstractContainerMenu {

    public static final int DISCOVER_COST = 32;
    /** Every upgrade also takes one of the tier's own gem, so a tier can't be maxed without finding its ore. */
    public static final int GEM_COST = 1;
    /** Holding the consume button can fire several clicks a tick, so the chime is spaced out. */
    private static final int CONSUME_SOUND_TICKS = 4;
    /** A consume this long after the last one counts as a fresh click rather than part of a hold. */
    private static final int CONSUME_HOLD_GAP = 10;

    private static final Oad2Tier[] TIERS = Oad2Tier.values();
    private static final ResearchUpgrade[] UPGRADES = ResearchUpgrade.values();
    /** Marks the tutorial seen, so it only opens by itself once. It comes after the discover, upgrade and consume buttons. */
    public static final int TUTORIAL_BUTTON = TIERS.length * (UPGRADES.length + 2) + 1;
    /** Marks the spotlight on the first mastered tier seen. */
    public static final int MASTERY_TUTORIAL_BUTTON = TUTORIAL_BUTTON + 2;
    /** One per tier: marks the notice for discovering it seen. */
    private static final int ANNOUNCE_BUTTON = TUTORIAL_BUTTON + 3;

    public static int announceButton(Oad2Tier tier) {
        return ANNOUNCE_BUTTON + tier.ordinal();
    }

    private final ContainerLevelAccess access;
    /** Opened with /research rather than from a table, so there's no block to stay near. */
    private final boolean portable;
    private final DataSlot discovered = DataSlot.standalone();
    private final DataSlot[] levels = new DataSlot[TIERS.length * UPGRADES.length];
    private final DataSlot[] mined = new DataSlot[TIERS.length];
    /** Consumed counts can pass 32767, so each is split across two 16-bit slots. Diamond comes first, then the tiers. */
    private final DataSlot[] consumed = new DataSlot[(TIERS.length + 1) * 2];
    private long nextConsumeSound;
    private long lastConsume = -CONSUME_HOLD_GAP;

    public ResearchTableMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public ResearchTableMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        this(containerId, inventory, access, false);
    }

    private ResearchTableMenu(int containerId, Inventory inventory, ContainerLevelAccess access, boolean portable) {
        super(Oad2Menus.RESEARCH_TABLE, containerId);
        this.access = access;
        this.portable = portable;
        addDataSlot(discovered);
        for (int i = 0; i < levels.length; i++) {
            levels[i] = addDataSlot(DataSlot.standalone());
        }
        for (int i = 0; i < mined.length; i++) {
            mined[i] = addDataSlot(DataSlot.standalone());
        }
        for (int i = 0; i < consumed.length; i++) {
            consumed[i] = addDataSlot(DataSlot.standalone());
        }
        access.execute((level, pos) -> sync(Services.PLATFORM.getResearch(inventory.player)));

    }

    public static int discoverButton(Oad2Tier tier) {
        return tier.ordinal();
    }

    public static int upgradeButton(Oad2Tier tier, ResearchUpgrade upgrade) {
        return TIERS.length + slot(tier, upgrade);
    }

    public int mined(Oad2Tier tier) {
        return mined[tier.ordinal()].get();
    }

    /** Diamond is null, since it isn't a tier. */
    public static int consumeButton(Oad2Tier tier) {
        return TIERS.length + TIERS.length * UPGRADES.length + materialIndex(tier);
    }

    public int consumed(Oad2Tier tier) {
        int i = materialIndex(tier) * 2;
        return consumed[i].get() & 0xFFFF | (consumed[i + 1].get() & 0xFFFF) << 16;
    }

    public double singularityBonus() {
        double total = 0;
        for (int i = 0; i <= TIERS.length; i++) {
            total += ResearchData.singularityBonus(material(i), consumed(material(i)));
        }
        return total;
    }

    /** Diamond, then each tier, in the order the Singularity lists them. */
    public static Oad2Tier material(int index) {
        return index == 0 ? null : TIERS[index - 1];
    }

    private static int materialIndex(Oad2Tier tier) {
        return tier == null ? 0 : tier.ordinal() + 1;
    }

    /** Each material unveils once the tier above it is mastered. Eternium, the last, unveils once it's mastered itself. */
    public static Oad2Tier unveiledBy(Oad2Tier tier) {
        return tier == null ? TIERS[0] : tier.next().orElse(tier);
    }

    public boolean isUnveiled(Oad2Tier tier) {
        return isMaxed(unveiledBy(tier));
    }

    /** The Singularity opens with its first material, Diamond. */
    public boolean isSingularityOpen() {
        return isUnveiled(null);
    }

    public boolean canConsume(Oad2Tier tier, Player player) {
        return isUnveiled(tier) && gemCount(tier, player) > 0;
    }

    public boolean isDiscovered(Oad2Tier tier) {
        return (discovered.get() & 1 << tier.ordinal()) != 0;
    }

    public int level(Oad2Tier tier, ResearchUpgrade upgrade) {
        return levels[slot(tier, upgrade)].get();
    }

    public boolean isMaxed(Oad2Tier tier) {
        for (ResearchUpgrade upgrade : UPGRADES) {
            if (upgrade.appliesTo(tier) && level(tier, upgrade) < upgrade.maxLevel()) {
                return false;
            }
        }
        return true;
    }

    public boolean isUnlockable(Oad2Tier tier) {
        return !isDiscovered(tier) && tier.previous().map(this::isMaxed).orElse(true);
    }

    public boolean canDiscover(Oad2Tier tier, Player player) {
        return isUnlockable(tier) && canAfford(tier, DISCOVER_COST, player);
    }

    public boolean canUpgrade(Oad2Tier tier, ResearchUpgrade upgrade, Player player) {
        int level = level(tier, upgrade);
        return isDiscovered(tier) && upgrade.appliesTo(tier) && level < upgrade.maxLevel() && canAfford(tier, upgrade.cost(level + 1), player)
                && hasGemCost(tier, player);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id >= 0 && id < TIERS.length) {
            Oad2Tier tier = TIERS[id];
            return canDiscover(tier, player) && purchase(player, tier, DISCOVER_COST, 0, SoundEvents.ENCHANTMENT_TABLE_USE,
                    research -> research.discover(tier));
        }
        int slot = id - TIERS.length;
        if (slot >= 0 && slot < levels.length) {
            Oad2Tier tier = TIERS[slot / UPGRADES.length];
            ResearchUpgrade upgrade = UPGRADES[slot % UPGRADES.length];
            return canUpgrade(tier, upgrade, player) && purchase(player, tier, upgrade.cost(level(tier, upgrade) + 1),
                    GEM_COST, SoundEvents.SMITHING_TABLE_USE, research -> research.upgrade(tier, upgrade));
        }
        int index = slot - levels.length;
        if (index >= 0 && index <= TIERS.length) {
            Oad2Tier tier = material(index);
            if (!canConsume(tier, player)) {
                return false;
            }
            access.execute((level, pos) -> {
                Item gem = gem(tier);
                int count = player.getInventory().clearOrCountMatchingItems(stack -> stack.is(gem), false, 1, player.inventoryMenu.getCraftSlots());
                player.inventoryMenu.broadcastChanges();
                ResearchData research = Services.PLATFORM.getResearch(player).consume(tier, count);
                Services.PLATFORM.setResearch(player, research);
                Oad2Bonuses.refresh(player);
                sync(research);
                long now = level.getGameTime();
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
        if (id == TUTORIAL_BUTTON) {
            access.execute((level, pos) -> Services.PLATFORM.setResearch(player, Services.PLATFORM.getResearch(player).withTutorialSeen()));
            return true;
        }
        if (id >= ANNOUNCE_BUTTON && id < ANNOUNCE_BUTTON + TIERS.length) {
            Oad2Tier tier = TIERS[id - ANNOUNCE_BUTTON];
            access.execute((level, pos) -> Services.PLATFORM.setResearch(player, Services.PLATFORM.getResearch(player).withAnnounced(tier)));
            return true;
        }
        if (id == MASTERY_TUTORIAL_BUTTON) {
            access.execute((level, pos) -> Services.PLATFORM.setResearch(player, Services.PLATFORM.getResearch(player).withMasteryTutorialSeen()));
            return true;
        }
        return false;
    }

    public static Item gem(Oad2Tier tier) {
        return tier == null ? Items.DIAMOND : Oad2Items.MATERIALS.get(tier);
    }

    private static int gemCount(Oad2Tier tier, Player player) {
        Item gem = gem(tier);
        return player.getInventory().clearOrCountMatchingItems(stack -> stack.is(gem), true, Integer.MAX_VALUE, player.inventoryMenu.getCraftSlots());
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
            sync(research);
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        });
        return true;
    }

    public static boolean canAfford(Oad2Tier tier, int cost, Player player) {
        return has(player, Oad2Items.previousMaterial(tier), cost);
    }

    public static boolean hasGemCost(Oad2Tier tier, Player player) {
        return has(player, gem(tier), GEM_COST);
    }

    private static boolean has(Player player, Item item, int count) {
        return player.getInventory().clearOrCountMatchingItems(stack -> stack.is(item), true, count, player.inventoryMenu.getCraftSlots()) >= count;
    }

    private static void take(Player player, Item item, int count) {
        player.getInventory().clearOrCountMatchingItems(stack -> stack.is(item), false, count, player.inventoryMenu.getCraftSlots());
    }

    private void sync(ResearchData research) {
        int mask = 0;
        for (Oad2Tier tier : research.discovered()) {
            mask |= 1 << tier.ordinal();
        }
        discovered.set(mask);
        for (Oad2Tier tier : TIERS) {
            for (ResearchUpgrade upgrade : UPGRADES) {
                levels[slot(tier, upgrade)].set(research.level(tier, upgrade));
            }
            mined[tier.ordinal()].set(research.mined(tier));
        }
        for (int i = 0; i <= TIERS.length; i++) {
            int count = research.consumed(material(i));
            consumed[i * 2].set(count & 0xFFFF);
            consumed[i * 2 + 1].set(count >>> 16);
        }
    }

    private static int slot(Oad2Tier tier, ResearchUpgrade upgrade) {
        return tier.ordinal() * UPGRADES.length + upgrade.ordinal();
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
        return new SimpleMenuProvider((containerId, inventory, user) -> new ResearchTableMenu(containerId, inventory,
                ContainerLevelAccess.create(player.level(), player.blockPosition()), true), ResearchTableBlock.TITLE);
    }
}
