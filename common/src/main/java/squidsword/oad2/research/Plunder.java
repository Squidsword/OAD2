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
 * Empyrium's Signature upgrade: Looting combines up to IV at an anvil, on books or an Empyrium weapon or better. A Looting IV
 * book applies anywhere, by anyone, so the research can be shared.
 */
public final class Plunder {


    public static int maxLevel(Player player, ItemStack left, ItemStack right, Enchantment enchantment, int max) {
        Holder<Enchantment> looting = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
        if (looting.value() != enchantment) {
            return max;
        }
        boolean researched = Services.PLATFORM.getResearch(player).has(ResearchUpgrade.PLUNDER, Oad2Tier.EMPYRIUM)
                && (left.is(Items.ENCHANTED_BOOK) || ResearchUpgrade.PLUNDER.meetsGear(left));
        return researched || EnchantmentHelper.getEnchantmentsForCrafting(right).getLevel(looting) >= Oad2Config.PLUNDER_MAX_LOOTING.get() ? Oad2Config.PLUNDER_MAX_LOOTING.get() : max;
    }
}
