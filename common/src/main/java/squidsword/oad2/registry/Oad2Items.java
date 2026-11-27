package squidsword.oad2.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public final class Oad2Items {

    private static final List<ArmorType> ARMOR_TYPES = List.of(ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS);

    public static final Map<Oad2Tier, Item> MATERIALS = new EnumMap<>(Oad2Tier.class);
    public static final Map<Oad2Tier, Map<ArmorType, Item>> ARMOR = new EnumMap<>(Oad2Tier.class);
    public static final List<Item> ALL = new ArrayList<>();

    public static void register(BiConsumer<Identifier, Item> registrar) {
        for (Oad2Tier tier : Oad2Tier.values()) {
            MATERIALS.put(tier, item(registrar, tier.id(), Item::new, new Item.Properties()));
            blockItem(registrar, Oad2Blocks.ORES.get(tier));
            blockItem(registrar, Oad2Blocks.DEEPSLATE_ORES.get(tier));

            Map<ArmorType, Item> armor = new EnumMap<>(ArmorType.class);
            for (ArmorType type : ARMOR_TYPES) {
                armor.put(type, item(registrar, tier.id() + "_" + type.getName(), Item::new,
                        new Item.Properties().humanoidArmor(tier.armorMaterial(), type)));
            }
            ARMOR.put(tier, armor);
        }
    }

    private static void blockItem(BiConsumer<Identifier, Item> registrar, Block block) {
        item(registrar, BuiltInRegistries.BLOCK.getKey(block).getPath(), props -> new BlockItem(block, props),
                new Item.Properties().useBlockDescriptionPrefix());
    }

    private static Item item(BiConsumer<Identifier, Item> registrar, String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        Identifier id = Constants.id(name);
        Item item = factory.apply(properties.setId(ResourceKey.create(Registries.ITEM, id)));
        registrar.accept(id, item);
        ALL.add(item);
        return item;
    }
}
