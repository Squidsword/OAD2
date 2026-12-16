package squidsword.oad2;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

import java.util.function.BiFunction;

public enum Oad2ToolType {
    SWORD("sword", (material, properties) -> new SwordItem(material, properties.attributes(SwordItem.createAttributes(material, 3, -2.4F)))),
    SHOVEL("shovel", (material, properties) -> new ShovelItem(material, properties.attributes(DiggerItem.createAttributes(material, 1.5F, -3.0F)))),
    PICKAXE("pickaxe", (material, properties) -> new PickaxeItem(material, properties.attributes(DiggerItem.createAttributes(material, 1.0F, -2.8F)))),
    AXE("axe", (material, properties) -> new AxeItem(material, properties.attributes(DiggerItem.createAttributes(material, 5.0F, -3.0F)))),
    /** Hoes have no damage of their own, so they keep only Netherite's +1. */
    HOE("hoe", (material, properties) -> new HoeItem(material, properties.attributes(DiggerItem.createAttributes(material, 1 - material.getAttackDamageBonus(), 0.0F))));

    private final String id;
    private final BiFunction<Tier, Item.Properties, Item> factory;

    Oad2ToolType(String id, BiFunction<Tier, Item.Properties, Item> factory) {
        this.id = id;
        this.factory = factory;
    }

    public String id() {
        return id;
    }

    public Item create(Tier material, Item.Properties properties) {
        return factory.apply(material, properties);
    }
}
