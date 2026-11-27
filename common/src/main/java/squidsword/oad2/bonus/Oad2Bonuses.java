package squidsword.oad2.bonus;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.Constants;

import java.util.List;
import java.util.Map;

public final class Oad2Bonuses {

    private static final List<Holder<Attribute>> ATTRIBUTES = List.of(
            Attributes.ARMOR_TOUGHNESS, Attributes.KNOCKBACK_RESISTANCE, Attributes.ATTACK_DAMAGE, Attributes.MINING_EFFICIENCY);

    public static void onEquipmentChange(LivingEntity entity, EquipmentSlot slot, ItemStack current) {
        Identifier id = Constants.id("netherite_infused/" + slot.getSerializedName());
        Map<Holder<Attribute>, Double> bonuses = NetheriteInfusion.bonuses(current, slot);
        for (Holder<Attribute> attribute : ATTRIBUTES) {
            AttributeInstance instance = entity.getAttribute(attribute);
            if (instance == null) {
                continue;
            }
            instance.removeModifier(id);
            Double amount = bonuses.get(attribute);
            if (amount != null) {
                instance.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
            }
        }
    }
}
