package squidsword.oad2.research;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;

/** Research reductions applied after armor and protection, where vanilla's getDamageAfterMagicAbsorb ends. */
public final class ResearchDamage {

    /** Resilience's damage reduction for every OAD2 armor piece a player wears, each counting research up to its own tier. */
    public static float reduce(LivingEntity entity, float damage) {
        if (!(entity instanceof Player player) || damage <= 0) {
            return damage;
        }
        return (float) (damage * Math.max(0, 1 - percent(player) / 100));
    }

    static double percent(Player player) {
        ResearchData research = Services.PLATFORM.getResearch(player);
        double percent = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack piece = player.getItemBySlot(slot);
            Oad2Tier tier = Oad2Items.TIERS.get(piece.getItem());
            if (tier != null && Oad2Bonuses.isArmorIn(piece, slot)) {
                percent += research.value(ResearchUpgrade.DAMAGE_REDUCTION, 0, tier);
            }
        }
        return percent;
    }
}
