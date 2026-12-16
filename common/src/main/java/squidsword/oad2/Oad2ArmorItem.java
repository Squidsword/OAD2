package squidsword.oad2;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import squidsword.oad2.research.Skyborne;

/** OAD2 armor. The Elytra hooks are NeoForge's IItemExtension methods; Fabric glides through EntityElytraEvents instead. */
public class Oad2ArmorItem extends ArmorItem {

    private final Oad2Tier tier;

    /** The material holder only names the texture layers. Stats come from the tier, since a world's config can change them. */
    public Oad2ArmorItem(Oad2Tier tier, Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
        this.tier = tier;
    }

    /** Vanilla's armor modifiers for a material, which ArmorItem builds once and keeps. */
    public static ItemAttributeModifiers attributes(ArmorMaterial material, Type type) {
        EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(type.getSlot());
        ResourceLocation id = ResourceLocation.withDefaultNamespace("armor." + type.getName());
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(id, material.getDefense(type), AttributeModifier.Operation.ADD_VALUE), slot)
                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, material.toughness(), AttributeModifier.Operation.ADD_VALUE), slot);
        if (material.knockbackResistance() > 0) {
            builder.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, material.knockbackResistance(), AttributeModifier.Operation.ADD_VALUE), slot);
        }
        return builder.build();
    }

    @Override
    public int getEnchantmentValue() {
        return tier.stats().enchantability();
    }

    @Override
    public int getDefense() {
        return tier.armorMaterial().getDefense(getType());
    }

    @Override
    public float getToughness() {
        return tier.stats().toughness();
    }

    public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
        return Skyborne.canGlide(stack);
    }

    public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
        return Skyborne.flightTick(stack, entity, flightTicks);
    }
}
