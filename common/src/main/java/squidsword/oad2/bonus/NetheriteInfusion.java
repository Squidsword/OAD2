package squidsword.oad2.bonus;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Unit;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DamageResistant;
import net.minecraft.world.item.equipment.Equippable;
import squidsword.oad2.registry.Oad2Components;

import java.util.Map;

public final class NetheriteInfusion {

    private static final float DURABILITY_SKIP_CHANCE = 0.2F;
    private static final Map<Holder<Attribute>, Double> ARMOR_BONUSES = Map.of(Attributes.ARMOR_TOUGHNESS, 1.0, Attributes.KNOCKBACK_RESISTANCE, 0.1);
    private static final Map<Holder<Attribute>, Double> TOOL_BONUSES = Map.of(Attributes.ATTACK_DAMAGE, 1.0, Attributes.MINING_EFFICIENCY, 1.0);
    private static final Map<Holder<Attribute>, Double> WEAPON_BONUSES = Map.of(Attributes.ATTACK_DAMAGE, 1.0);

    public static Map<Holder<Attribute>, Double> bonuses(ItemStack stack, EquipmentSlot slot) {
        if (!stack.has(Oad2Components.NETHERITE_INFUSED)) {
            return Map.of();
        }
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable != null) {
            return equippable.slot() == slot ? ARMOR_BONUSES : Map.of();
        }
        if (slot != EquipmentSlot.MAINHAND || !(stack.has(DataComponents.TOOL) || stack.has(DataComponents.WEAPON))) {
            return Map.of();
        }
        return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.SPEARS) ? WEAPON_BONUSES : TOOL_BONUSES;
    }

    public static ItemStack infuse(ItemStack stack, HolderLookup.Provider registries) {
        stack.set(Oad2Components.NETHERITE_INFUSED, Unit.INSTANCE);
        stack.set(DataComponents.DAMAGE_RESISTANT, new DamageResistant(registries.lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypeTags.IS_FIRE)));
        return stack;
    }

    public static EquipmentSlot slotFor(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null ? equippable.slot() : EquipmentSlot.MAINHAND;
    }

    public static int durabilityDamage(ItemStack stack, int damage, RandomSource random) {
        if (!stack.has(Oad2Components.NETHERITE_INFUSED)) {
            return damage;
        }
        int kept = 0;
        for (int i = 0; i < damage; i++) {
            if (random.nextFloat() >= DURABILITY_SKIP_CHANCE) {
                kept++;
            }
        }
        return kept;
    }
}
