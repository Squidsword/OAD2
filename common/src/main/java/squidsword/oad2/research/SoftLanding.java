package squidsword.oad2.research;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** Aetherite's Economy upgrade, worn as Aetherite boots or better: Feather Falling on them also keeps you from trampling farmland. */
public final class SoftLanding {

    public static boolean protects(Entity entity) {
        if (!(entity instanceof Player player) || !ResearchUpgrade.SOFT_LANDING.isActive(player)) {
            return false;
        }
        var featherFalling = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FEATHER_FALLING);
        return EnchantmentHelper.getItemEnchantmentLevel(featherFalling, player.getItemBySlot(EquipmentSlot.FEET)) > 0;
    }
}
