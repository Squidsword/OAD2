package squidsword.oad2.research;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Blocks;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.registry.Oad2Menus;

import java.util.function.UnaryOperator;

public class ResearchTableMenu extends AbstractContainerMenu {

    public static final int DISCOVER_COST = 32;

    private static final Oad2Tier[] TIERS = Oad2Tier.values();
    private static final ResearchUpgrade[] UPGRADES = ResearchUpgrade.values();

    private final ContainerLevelAccess access;
    private final DataSlot discovered = DataSlot.standalone();
    private final DataSlot[] levels = new DataSlot[TIERS.length * UPGRADES.length];
    private final DataSlot[] mined = new DataSlot[TIERS.length];

    public ResearchTableMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public ResearchTableMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(Oad2Menus.RESEARCH_TABLE, containerId);
        this.access = access;
        addDataSlot(discovered);
        for (int i = 0; i < levels.length; i++) {
            levels[i] = addDataSlot(DataSlot.standalone());
        }
        for (int i = 0; i < mined.length; i++) {
            mined[i] = addDataSlot(DataSlot.standalone());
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

    public boolean isDiscovered(Oad2Tier tier) {
        return (discovered.get() & 1 << tier.ordinal()) != 0;
    }

    public int level(Oad2Tier tier, ResearchUpgrade upgrade) {
        return levels[slot(tier, upgrade)].get();
    }

    public boolean isMaxed(Oad2Tier tier) {
        for (ResearchUpgrade upgrade : UPGRADES) {
            if (level(tier, upgrade) < upgrade.maxLevel()) {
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
        return isDiscovered(tier) && level < upgrade.maxLevel() && canAfford(tier, upgrade.cost(level + 1), player);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id >= 0 && id < TIERS.length) {
            Oad2Tier tier = TIERS[id];
            return canDiscover(tier, player) && purchase(player, tier, DISCOVER_COST, SoundEvents.ENCHANTMENT_TABLE_USE,
                    research -> research.discover(tier));
        }
        int slot = id - TIERS.length;
        if (slot >= 0 && slot < levels.length) {
            Oad2Tier tier = TIERS[slot / UPGRADES.length];
            ResearchUpgrade upgrade = UPGRADES[slot % UPGRADES.length];
            return canUpgrade(tier, upgrade, player) && purchase(player, tier, upgrade.cost(level(tier, upgrade) + 1),
                    SoundEvents.SMITHING_TABLE_USE, research -> research.upgrade(tier, upgrade));
        }
        return false;
    }

    private boolean purchase(Player player, Oad2Tier tier, int cost, SoundEvent sound, UnaryOperator<ResearchData> change) {
        access.execute((level, pos) -> {
            Item material = Oad2Items.previousMaterial(tier);
            player.getInventory().clearOrCountMatchingItems(stack -> stack.is(material), false, cost, player.inventoryMenu.getCraftSlots());
            player.inventoryMenu.broadcastChanges();
            ResearchData research = change.apply(Services.PLATFORM.getResearch(player));
            Services.PLATFORM.setResearch(player, research);
            Oad2Bonuses.refresh(player);
            sync(research);
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        });
        return true;
    }

    private static boolean canAfford(Oad2Tier tier, int cost, Player player) {
        Item material = Oad2Items.previousMaterial(tier);
        return player.getInventory().clearOrCountMatchingItems(stack -> stack.is(material), true, cost, player.inventoryMenu.getCraftSlots()) >= cost;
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
        return stillValid(access, player, Oad2Blocks.RESEARCH_TABLE);
    }
}
