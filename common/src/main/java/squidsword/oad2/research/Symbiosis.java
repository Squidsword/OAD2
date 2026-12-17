package squidsword.oad2.research;

import squidsword.oad2.Oad2Inventory;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;

import java.util.Comparator;

/**
 * Mythril's Signature upgrade, with a Mythril pickaxe or shovel in hand: your best Mythril or better pickaxe and shovel are linked. Whichever you
 * hold, pickaxe blocks are mined with the linked pickaxe and shovel blocks with the linked shovel: its speed, harvest level,
 * enchantments, durability and research.
 */
public final class Symbiosis {

    /** The tool that actually mines this block: the linked pickaxe or shovel while Symbiosis is active, otherwise the held item. */
    public static ItemStack tool(Player player, BlockState state) {
        ItemStack held = player.getMainHandItem();
        if (!ResearchUpgrade.SYMBIOSIS.isActive(player)) {
            return held;
        }
        TagKey<Item> kind = state.is(BlockTags.MINEABLE_WITH_PICKAXE) ? ItemTags.PICKAXES : state.is(BlockTags.MINEABLE_WITH_SHOVEL) ? ItemTags.SHOVELS : null;
        ItemStack linked = kind == null ? ItemStack.EMPTY : linked(player, kind);
        return linked.isEmpty() ? held : linked;
    }

    /** The player's mining efficiency with the held tool's share swapped for the mining tool's: enchantments and Excavation research. */
    public static double efficiency(Player player, BlockState state, double efficiency) {
        ItemStack held = player.getMainHandItem();
        ItemStack tool = tool(player, state);
        return tool == held ? efficiency : efficiency - miningEfficiency(player, held) + miningEfficiency(player, tool);
    }

    /** Whether this stack is one of the two linked tools, for its tooltip. */
    public static boolean isLinked(Player player, ItemStack stack) {
        return candidate(player, stack) && !linked(player, ItemTags.PICKAXES).isEmpty() && !linked(player, ItemTags.SHOVELS).isEmpty();
    }

    /** Whether this stack would link, but its partner isn't carried yet. */
    public static boolean isSeeking(Player player, ItemStack stack) {
        return candidate(player, stack) && !isLinked(player, stack);
    }

    private static boolean candidate(Player player, ItemStack stack) {
        return Services.PLATFORM.getResearch(player).has(ResearchUpgrade.SYMBIOSIS, Oad2Tier.MYTHRIL) && !stack.isEmpty()
                && (stack == linked(player, ItemTags.PICKAXES) || stack == linked(player, ItemTags.SHOVELS));
    }

    /** The highest tier carried, Mythril or better, then the most Efficiency. */
    private static ItemStack linked(Player player, TagKey<Item> kind) {
        ItemStack best = ItemStack.EMPTY;
        Comparator<ItemStack> order = Comparator.comparingInt((ItemStack stack) -> Oad2Items.TIERS.get(stack.getItem()).ordinal())
                .thenComparingInt(stack -> efficiency(player, stack));
        for (ItemStack stack : Oad2Inventory.stacks(player.getInventory())) {
            if (stack.is(kind) && ResearchUpgrade.SYMBIOSIS.meetsGear(stack) && (best.isEmpty() || order.compare(stack, best) > 0)) {
                best = stack;
            }
        }
        return best;
    }

    private static int efficiency(Player player, ItemStack tool) {
        return EnchantmentHelper.getItemEnchantmentLevel(player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.EFFICIENCY), tool);
    }

    private static double miningEfficiency(Player player, ItemStack tool) {
        double[] total = {Oad2Bonuses.itemBonuses(player, tool).getOrDefault(Attributes.MINING_EFFICIENCY, 0.0)};
        tool.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.is(Attributes.MINING_EFFICIENCY)) {
                total[0] += modifier.amount();
            }
        });
        return total[0];
    }
}
