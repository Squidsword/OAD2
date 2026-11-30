package squidsword.oad2;

import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.function.BiFunction;

public enum Oad2ToolType {
    SWORD("sword", (properties, material) -> properties.sword(material, 3.0F, -2.4F)),
    SHOVEL("shovel", (properties, material) -> digger(properties, material, Item.Properties::shovel, 1.5F, -3.0F)),
    PICKAXE("pickaxe", (properties, material) -> digger(properties, material, Item.Properties::pickaxe, 1.0F, -2.8F)),
    AXE("axe", (properties, material) -> digger(properties, material, Item.Properties::axe, 5.0F, -3.0F)),
    /** Hoes have no damage of their own, so they keep only Netherite's +1. */
    HOE("hoe", (properties, material) -> digger(properties, material, Item.Properties::hoe, 1 - material.attackDamageBonus(), 0.0F)),
    SPEAR("spear", (properties, material) -> properties.spear(material, 1.15F, 1.2F, 0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F));

    private final String id;
    private final BiFunction<Item.Properties, ToolMaterial, Item.Properties> properties;

    Oad2ToolType(String id, BiFunction<Item.Properties, ToolMaterial, Item.Properties> properties) {
        this.id = id;
        this.properties = properties;
    }

    public String id() {
        return id;
    }

    public Item.Properties properties(ToolMaterial material) {
        return properties.apply(new Item.Properties(), material);
    }

    /** Vanilla's tool attributes plus Netherite's +1 mining efficiency. */
    private static Item.Properties digger(Item.Properties properties, ToolMaterial material, ToolProperties tool, float attackDamage, float attackSpeed) {
        return tool.properties(properties, material, attackDamage, attackSpeed).attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamage + material.attackDamageBonus(), AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.MINING_EFFICIENCY, new AttributeModifier(Constants.id("netherite"), 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build());
    }

    private interface ToolProperties {
        Item.Properties properties(Item.Properties properties, ToolMaterial material, float attackDamage, float attackSpeed);
    }
}
