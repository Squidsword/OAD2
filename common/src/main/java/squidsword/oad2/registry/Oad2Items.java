package squidsword.oad2.registry;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.level.block.Block;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2ArmorItem;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.Oad2ToolType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

public final class Oad2Items {

    private static final List<ArmorItem.Type> ARMOR_TYPES = List.of(ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS);

    public static Item RESEARCH_TABLE;
    public static final Map<Oad2Tier, Item> ORES = new EnumMap<>(Oad2Tier.class);
    public static final Map<Oad2Tier, Item> MATERIALS = new EnumMap<>(Oad2Tier.class);
    public static final Map<Oad2Tier, Item> UPGRADE_TEMPLATES = new EnumMap<>(Oad2Tier.class);
    public static final Map<Oad2Tier, Map<Oad2ToolType, Item>> TOOLS = new EnumMap<>(Oad2Tier.class);
    public static final Map<Oad2Tier, Map<ArmorItem.Type, Item>> ARMOR = new EnumMap<>(Oad2Tier.class);
    public static final Map<Item, Oad2Tier> TIERS = new HashMap<>();
    public static final List<Item> ALL = new ArrayList<>();

    public static void register(BiConsumer<ResourceLocation, Item> registrar) {
        RESEARCH_TABLE = item(registrar, "research_table", props -> new BlockItem(Oad2Blocks.RESEARCH_TABLE, props), new Item.Properties());

        for (Oad2Tier tier : Oad2Tier.values()) {
            MATERIALS.put(tier, item(registrar, tier, tier.id(), Item::new, new Item.Properties()));
            blockItem(registrar, tier, Oad2Blocks.GEM_BLOCKS.get(tier));
            ORES.put(tier, blockItem(registrar, tier, Oad2Blocks.ORES.get(tier)));
            blockItem(registrar, tier, Oad2Blocks.DEEPSLATE_ORES.get(tier));

            UPGRADE_TEMPLATES.put(tier, item(registrar, tier, tier.id() + "_upgrade_smithing_template", properties -> upgradeTemplate(tier), new Item.Properties()));
            Map<Oad2ToolType, Item> tools = new EnumMap<>(Oad2ToolType.class);
            for (Oad2ToolType type : Oad2ToolType.values()) {
                tools.put(type, item(registrar, tier, tier.id() + "_" + type.id(), properties -> type.create(tier.toolMaterial(), properties), new Item.Properties().fireResistant()));
            }
            TOOLS.put(tier, tools);

            Map<ArmorItem.Type, Item> armor = new EnumMap<>(ArmorItem.Type.class);
            for (ArmorItem.Type type : ARMOR_TYPES) {
                armor.put(type, item(registrar, tier, tier.id() + "_" + type.getName(), properties -> new Oad2ArmorItem(armorMaterial(tier), type, properties),
                        new Item.Properties().durability(type.getDurability(tier.armorDurability())).fireResistant()));
            }
            ARMOR.put(tier, armor);
        }
    }

    private static final List<ResourceLocation> UPGRADE_BASE_ICONS = Stream.of("armor_slot_helmet", "slot_sword", "armor_slot_chestplate", "slot_pickaxe",
                    "armor_slot_leggings", "slot_axe", "armor_slot_boots", "slot_hoe", "slot_shovel")
            .map(slot -> ResourceLocation.withDefaultNamespace("item/empty_" + slot))
            .toList();

    /** Registered by each loader before items, so the armor can hold it. */
    public static final Map<Oad2Tier, Holder<ArmorMaterial>> ARMOR_MATERIALS = new EnumMap<>(Oad2Tier.class);

    public static void registerArmorMaterials(BiFunction<ResourceLocation, ArmorMaterial, Holder<ArmorMaterial>> registrar) {
        for (Oad2Tier tier : Oad2Tier.values()) {
            ARMOR_MATERIALS.put(tier, registrar.apply(Constants.id(tier.id()), tier.armorMaterial()));
        }
    }

    private static Holder<ArmorMaterial> armorMaterial(Oad2Tier tier) {
        return ARMOR_MATERIALS.getOrDefault(tier, Holder.direct(tier.armorMaterial()));
    }

    private static Item upgradeTemplate(Oad2Tier tier) {
        Component previous = tier.previous().map(Oad2Items::name).orElse(Component.translatable("smithing_template.oad2.upgrade.netherite"));
        return new SmithingTemplateItem(
                Component.translatable("smithing_template.oad2.upgrade.applies_to", previous).withStyle(ChatFormatting.BLUE),
                name(tier).withStyle(ChatFormatting.BLUE),
                Component.translatable("item.minecraft.smithing_template").withStyle(ChatFormatting.GRAY),
                Component.translatable("smithing_template.oad2.upgrade.base_slot_description", previous),
                Component.translatable("smithing_template.oad2.upgrade.additions_slot_description", name(tier)),
                UPGRADE_BASE_ICONS,
                List.of(ResourceLocation.withDefaultNamespace("item/empty_slot_diamond")));
    }

    private static MutableComponent name(Oad2Tier tier) {
        return Component.translatable(MATERIALS.get(tier).getDescriptionId());
    }

    private static Item blockItem(BiConsumer<ResourceLocation, Item> registrar, Oad2Tier tier, Block block) {
        return item(registrar, tier, BuiltInRegistries.BLOCK.getKey(block).getPath(), props -> new BlockItem(block, props),
                new Item.Properties());
    }

    private static Item item(BiConsumer<ResourceLocation, Item> registrar, Oad2Tier tier, String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        Item item = item(registrar, name, factory, properties);
        TIERS.put(item, tier);
        return item;
    }

    private static Item item(BiConsumer<ResourceLocation, Item> registrar, String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceLocation id = Constants.id(name);
        Item item = factory.apply(properties);
        registrar.accept(id, item);
        ALL.add(item);
        return item;
    }

    public static Item previousMaterial(Oad2Tier tier) {
        return tier.previous().map(MATERIALS::get).orElse(Items.DIAMOND);
    }

    /** The pickaxe that mines this tier's ore: the previous tier's, or Netherite's for the first. */
    public static Item previousPickaxe(Oad2Tier tier) {
        return tier.previous().map(previous -> TOOLS.get(previous).get(Oad2ToolType.PICKAXE)).orElse(Items.NETHERITE_PICKAXE);
    }
}
