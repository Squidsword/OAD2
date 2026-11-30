package squidsword.oad2.research;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;

/** Pink Sapphire's Signature upgrade: Fortune on a Pink Sapphire pickaxe or better can be combined up to IV at an anvil. */
public final class Prospector {

    public static final int MAX_FORTUNE = 4;

    public static int maxLevel(Player player, ItemStack pickaxe, Enchantment enchantment, int max) {
        boolean fortune = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE).value() == enchantment;
        return fortune && ResearchUpgrade.PROSPECTOR.meetsGear(pickaxe) && Services.PLATFORM.getResearch(player).has(ResearchUpgrade.PROSPECTOR, Oad2Tier.PINK_SAPPHIRE)
                ? MAX_FORTUNE : max;
    }
}
