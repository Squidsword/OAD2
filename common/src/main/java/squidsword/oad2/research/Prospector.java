package squidsword.oad2.research;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;
import squidsword.oad2.config.Oad2Config;

/**
 * Pink Sapphire's Signature upgrade: Fortune combines up to IV at an anvil, on books or a Pink Sapphire pickaxe or better. A Fortune IV
 * book applies anywhere, by anyone, so the research can be shared.
 */
public final class Prospector {


    public static int maxLevel(Player player, ItemStack left, ItemStack right, Enchantment enchantment, int max) {
        Holder<Enchantment> fortune = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        if (fortune.value() != enchantment) {
            return max;
        }
        boolean researched = Services.PLATFORM.getResearch(player).has(ResearchUpgrade.PROSPECTOR, Oad2Tier.PINK_SAPPHIRE)
                && (left.is(Items.ENCHANTED_BOOK) || ResearchUpgrade.PROSPECTOR.meetsGear(left));
        return researched || EnchantmentHelper.getEnchantmentsForCrafting(right).getLevel(fortune) >= Oad2Config.PROSPECTOR_MAX_FORTUNE.get() ? Oad2Config.PROSPECTOR_MAX_FORTUNE.get() : max;
    }
}
