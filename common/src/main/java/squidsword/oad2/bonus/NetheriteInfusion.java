package squidsword.oad2.bonus;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import squidsword.oad2.registry.Oad2Items;

import java.util.Map;

/** Every OAD2 tool and armor piece is smithed from Netherite and keeps its bonuses on top of the tier's own. */
public final class NetheriteInfusion {

    private static final Map<Holder<Attribute>, Double> ARMOR_BONUSES = Map.of(Attributes.ARMOR_TOUGHNESS, 1.0, Attributes.KNOCKBACK_RESISTANCE, 0.1);
    private static final Map<Holder<Attribute>, Double> TOOL_BONUSES = Map.of(Attributes.ATTACK_DAMAGE, 1.0, Attributes.MINING_EFFICIENCY, 1.0);
    private static final Map<Holder<Attribute>, Double> WEAPON_BONUSES = Map.of(Attributes.ATTACK_DAMAGE, 1.0);

    public static Map<Holder<Attribute>, Double> bonuses(ItemStack stack, EquipmentSlot slot) {
        if (!Oad2Items.TIERS.containsKey(stack.getItem())) {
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

    public static EquipmentSlot slotFor(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null ? equippable.slot() : EquipmentSlot.MAINHAND;
    }
}
