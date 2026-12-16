package squidsword.oad2.research;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** Aetherite's Signature upgrade, on any bow or crossbow: Infinity also spares tipped and spectral arrows, and goes on a crossbow at an anvil. */
public final class Fletcher {

    public static boolean spares(LivingEntity holder, ItemStack weapon, ItemStack ammo) {
        if (!(ammo.is(Items.TIPPED_ARROW) || ammo.is(Items.SPECTRAL_ARROW)) || !(holder instanceof Player player) || !ResearchUpgrade.FLETCHER.isActive(player)) {
            return false;
        }
        var infinity = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.INFINITY);
        return EnchantmentHelper.getItemEnchantmentLevel(infinity, weapon) > 0;
    }

    public static boolean takesInfinity(Player player, ItemStack weapon, Enchantment enchantment) {
        return weapon.is(Items.CROSSBOW) && player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.INFINITY).value() == enchantment
                && ResearchUpgrade.FLETCHER.isActive(player);
    }
}
