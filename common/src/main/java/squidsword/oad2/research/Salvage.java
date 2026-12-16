package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import squidsword.oad2.registry.Oad2Components;
import squidsword.oad2.config.Oad2Config;

/** Pink Sapphire's Signature upgrade, worn with Pink Sapphire boots or better: grindstones give back 60% of the experience spent on an item. */
public final class Salvage {


    /** On top of vanilla's roll, so loot with no record pays as usual. */
    public static int experience(Player player, ItemStack top, ItemStack bottom, int vanilla) {
        return ResearchUpgrade.SALVAGE.isActive(player) ? vanilla + (int) Math.round((spent(top) + spent(bottom)) * Oad2Config.SALVAGE_REFUND.get()) : vanilla;
    }

    /** Shown only at a grindstone, and only for items with a record. */
    public static int shownRefund(ItemStack stack, @Nullable Player player) {
        return player != null && player.containerMenu instanceof GrindstoneMenu && ResearchUpgrade.SALVAGE.isActive(player) ? (int) Math.round(spent(stack) * Oad2Config.SALVAGE_REFUND.get()) : 0;
    }

    /** Adds the levels a player is about to pay on an item to its record, as points at their current level. */
    public static void record(ItemStack stack, Player player, int levels) {
        stack.set(Oad2Components.EXPERIENCE_SPENT, spent(stack) + points(player.experienceLevel, levels));
    }

    public static int spent(ItemStack stack) {
        return stack.getOrDefault(Oad2Components.EXPERIENCE_SPENT, 0);
    }

    private static int points(int level, int levels) {
        int points = 0;
        for (int i = Math.max(0, level - levels); i < level; i++) {
            points += needed(i);
        }
        return points;
    }

    private static int needed(int level) {
        if (level >= 30) {
            return 112 + (level - 30) * 9;
        }
        return level >= 15 ? 37 + (level - 15) * 5 : 7 + level * 2;
    }
}
