package squidsword.oad2;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.research.ResearchData;

import java.util.List;
import java.util.function.BiConsumer;

/** Carries Ores Above Diamonds 1 worlds over: its items and blocks become OAD2's, and players with its gear start with research. */
public final class Oad1Import {

    public static final String IMPORTED = "oad1_import";
    private static final String NAMESPACE = "oresabovediamonds";
    private static final List<String> GEAR = List.of("sword", "shovel", "pickaxe", "axe", "hoe", "helmet", "chestplate", "leggings", "boots");

    /** Amethyst is Pink Sapphire, and Netherite Opal is Black Opal. Nether and End ores become the plain ore. */
    public static void registerAliases(BiConsumer<Identifier, Identifier> items, BiConsumer<Identifier, Identifier> blocks) {
        for (String[] gem : new String[][] {{"amethyst", "pink_sapphire"}, {"black_opal", "black_opal"}}) {
            String from = gem[0];
            String to = gem[1];
            for (String block : List.of("_ore", "_block")) {
                alias(items, blocks, from + block, to + block);
            }
            alias(items, blocks, "deepslate_" + from + "_ore", "deepslate_" + to + "_ore");
            alias(items, blocks, "nether_" + from + "_ore", to + "_ore");
            alias(items, blocks, "end_" + from + "_ore", to + "_ore");
            items.accept(Identifier.fromNamespaceAndPath(NAMESPACE, from), Constants.id(to));
            for (String piece : GEAR) {
                items.accept(Identifier.fromNamespaceAndPath(NAMESPACE, from + "_" + piece), Constants.id(to + "_" + piece));
            }
        }
        for (String piece : GEAR) {
            items.accept(Identifier.fromNamespaceAndPath(NAMESPACE, "netherite_opal_" + piece), Constants.id("black_opal_" + piece));
        }
    }

    private static void alias(BiConsumer<Identifier, Identifier> items, BiConsumer<Identifier, Identifier> blocks, String from, String to) {
        items.accept(Identifier.fromNamespaceAndPath(NAMESPACE, from), Constants.id(to));
        blocks.accept(Identifier.fromNamespaceAndPath(NAMESPACE, from), Constants.id(to));
    }

    /**
     * A player who joins with Pink Sapphire or Black Opal gear but no research brought it from OAD1. Their gear's tiers start maxed,
     * partway to the next ore.
     */
    public static void onJoin(Player player) {
        ResearchData research = Services.PLATFORM.getResearch(player);
        if (!research.discovered().isEmpty() || research.hasSeen(IMPORTED)) {
            return;
        }
        boolean pinkSapphire = false;
        boolean blackOpal = false;
        for (Container container : List.of(player.getInventory(), player.getEnderChestInventory())) {
            for (int slot = 0; slot < container.getContainerSize(); slot++) {
                ItemStack stack = container.getItem(slot);
                pinkSapphire |= isGear(stack.getItem(), Oad2Tier.PINK_SAPPHIRE);
                blackOpal |= isGear(stack.getItem(), Oad2Tier.BLACK_OPAL);
            }
        }
        if (!pinkSapphire && !blackOpal) {
            return;
        }
        research = research.withSeen(IMPORTED)
                .discover(Oad2Tier.PINK_SAPPHIRE).withMaxedUpgrades(Oad2Tier.PINK_SAPPHIRE).withMined(Oad2Tier.BLACK_OPAL, 128);
        if (blackOpal) {
            research = research.discover(Oad2Tier.BLACK_OPAL).withMaxedUpgrades(Oad2Tier.BLACK_OPAL).withMined(Oad2Tier.MYTHRIL, 64);
        }
        Services.PLATFORM.setResearch(player, research);
        if (player instanceof ServerPlayer serverPlayer) {
            AdvancementHolder unlock = serverPlayer.level().getServer().getAdvancements().get(Constants.id("research_table"));
            if (unlock != null) {
                serverPlayer.getAdvancements().award(unlock, "mastered_gear");
            }
        }
    }

    /** OAD1's Unbreakable doesn't carry over. It comes off OAD2 items in a player's inventory, wherever they were stored. */
    public static void stripUnbreakable(ItemStack stack) {
        if (stack.has(DataComponents.UNBREAKABLE) && Oad2Items.TIERS.containsKey(stack.getItem())) {
            stack.remove(DataComponents.UNBREAKABLE);
        }
    }

    private static boolean isGear(Item item, Oad2Tier tier) {
        return Oad2Items.TOOLS.get(tier).containsValue(item) || Oad2Items.ARMOR.get(tier).containsValue(item);
    }
}
