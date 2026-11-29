package squidsword.oad2;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

import java.util.function.BiFunction;

public enum Oad2ToolType {
    SWORD("sword", (properties, material) -> properties.sword(material, 3.0F, -2.4F)),
    SHOVEL("shovel", (properties, material) -> properties.shovel(material, 1.5F, -3.0F)),
    PICKAXE("pickaxe", (properties, material) -> properties.pickaxe(material, 1.0F, -2.8F)),
    AXE("axe", (properties, material) -> properties.axe(material, 5.0F, -3.0F)),
    HOE("hoe", (properties, material) -> properties.hoe(material, -material.attackDamageBonus(), 0.0F)),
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
}
