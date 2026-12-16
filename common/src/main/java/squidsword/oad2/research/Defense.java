package squidsword.oad2.research;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import squidsword.oad2.config.Oad2Config;

/** Worn defense totals, and what a raw hit leaves of them step for step with the damage pipeline: armor, then Protection, then Final Damage Reduction. */
public record Defense(int armor, float toughness, float protection, double reduction) {

    public static Defense of(Player player) {
        return new Defense(player.getArmorValue(), (float) player.getAttributeValue(Attributes.ARMOR_TOUGHNESS), protection(player), ResearchDamage.percent(player));
    }

    /** Protection's points from the worn armor, as vanilla's getDamageProtection sums them. Its condition holds for any hit that armor stops. */
    private static float protection(Player player) {
        float total = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : player.getItemBySlot(slot).getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet()) {
                Enchantment enchantment = entry.getKey().value();
                if (entry.getKey().is(Enchantments.PROTECTION) && enchantment.matchingSlot(slot)) {
                    for (ConditionalEffect<EnchantmentValueEffect> effect : enchantment.getEffects(EnchantmentEffectComponents.DAMAGE_PROTECTION)) {
                        total = effect.effect().process(entry.getIntValue(), player.getRandom(), total);
                    }
                }
            }
        }
        return total;
    }

    /** Damage it takes to wear one point off the armor, vanilla's 2 + toughness / 4. */
    float penetrationResistance() {
        return CombatRules.BASE_ARMOR_TOUGHNESS + toughness / 4;
    }

    /** Armor's share of a hit blocked before toughness, capped at {@link Oad2Config#ARMOR_CAP}. */
    float armorBlocked() {
        return Math.min(armor, Oad2Config.ARMOR_CAP.get().floatValue()) / CombatRules.ARMOR_PROTECTION_DIVIDER;
    }

    float protectionBlocked() {
        return Mth.clamp(protection, 0, CombatRules.MAX_ARMOR) / CombatRules.ARMOR_PROTECTION_DIVIDER;
    }

    float afterArmor(float damage) {
        float realArmor = Mth.clamp(armor - damage / penetrationResistance(), armor * CombatRules.MIN_ARMOR_RATIO, Oad2Config.ARMOR_CAP.get().floatValue());
        return damage * (1 - realArmor / CombatRules.ARMOR_PROTECTION_DIVIDER);
    }

    float afterProtection(float damage) {
        return protection > 0 ? CombatRules.getDamageAfterMagicAbsorb(afterArmor(damage), protection) : afterArmor(damage);
    }

    public float taken(float damage) {
        return (float) (afterProtection(damage) * Math.max(0, 1 - reduction / 100));
    }
}
