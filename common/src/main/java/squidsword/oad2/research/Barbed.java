package squidsword.oad2.research;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantments;
import squidsword.oad2.config.Oad2Config;

/** Black Opal's Signature upgrade, worn with a Black Opal chestplate or better: Thorns deals double damage and no longer wears down armor. */
public final class Barbed {


    public static float damage(DamageSource source, float damage) {
        return source.is(DamageTypes.THORNS) && source.getEntity() instanceof Player wearer && ResearchUpgrade.BARBED.isActive(wearer) ? damage * Oad2Config.BARBED_DAMAGE.get().floatValue() : damage;
    }

    /** Thorns charges the wearer's armor while hitting back the attacker; Soul Speed and Lunge charge their own user. */
    public static boolean sparesDurability(EnchantedItemInUse item, Entity target) {
        return target != item.owner() && item.owner() instanceof Player wearer && ResearchUpgrade.BARBED.isActive(wearer)
                && item.itemStack().getEnchantments().keySet().stream().anyMatch(enchantment -> enchantment.is(Enchantments.THORNS));
    }
}
