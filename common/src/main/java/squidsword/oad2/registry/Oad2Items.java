package squidsword.oad2.registry;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.Oad2ToolType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.equipment.ArmorMaterial;
import squidsword.oad2.mixin.ItemPropertiesAccessor;
import java.util.Optional;
import java.util.function.UnaryOperator;

public final class Oad2Items {

    private static final List<ArmorType> ARMOR_TYPES = List.of(ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS);

    public static Item RESEARCH_TABLE;
    public static final Map<Oad2Tier, Item> ORES = new EnumMap<>(Oad2Tier.class);
    public static final Map<Oad2Tier, Item> MATERIALS = new EnumMap<>(Oad2Tier.class);
    public static final Map<Oad2Tier, Item> UPGRADE_TEMPLATES = new EnumMap<>(Oad2Tier.class);
    public static final Map<Oad2Tier, Map<Oad2ToolType, Item>> TOOLS = new EnumMap<>(Oad2Tier.class);
    public static final Map<Oad2Tier, Map<ArmorType, Item>> ARMOR = new EnumMap<>(Oad2Tier.class);
    public static final Map<Item, Oad2Tier> TIERS = new HashMap<>();
    public static final List<Item> ALL = new ArrayList<>();

    public static void register(BiConsumer<Identifier, Item> registrar) {
        RESEARCH_TABLE = item(registrar, "research_table", props -> new BlockItem(Oad2Blocks.RESEARCH_TABLE, props), new Item.Properties().useBlockDescriptionPrefix());

        for (Oad2Tier tier : Oad2Tier.values()) {
            MATERIALS.put(tier, item(registrar, tier, tier.id(), Item::new, new Item.Properties()));
            blockItem(registrar, tier, Oad2Blocks.GEM_BLOCKS.get(tier));
            ORES.put(tier, blockItem(registrar, tier, Oad2Blocks.ORES.get(tier)));
            blockItem(registrar, tier, Oad2Blocks.DEEPSLATE_ORES.get(tier));

            UPGRADE_TEMPLATES.put(tier, item(registrar, tier, tier.id() + "_upgrade_smithing_template", properties -> upgradeTemplate(tier, properties), new Item.Properties()));
            Map<Oad2ToolType, Item> tools = new EnumMap<>(Oad2ToolType.class);
            for (Oad2ToolType type : Oad2ToolType.values()) {
                tools.put(type, item(registrar, tier, tier.id() + "_" + type.id(), Item::new, tracked(type.properties(tier.toolMaterial()).fireResistant(), tool(tier, type))));
            }
            TOOLS.put(tier, tools);

            Map<ArmorType, Item> armor = new EnumMap<>(ArmorType.class);
            for (ArmorType type : ARMOR_TYPES) {
                armor.put(type, item(registrar, tier, tier.id() + "_" + type.getName(), Item::new,
                        tracked(new Item.Properties().humanoidArmor(tier.armorMaterial(), type).fireResistant(), armor(tier, type))));
            }
            ARMOR.put(tier, armor);
        }
    }

    /**
     * Gear components are built from the tier's stats whenever the game builds item components, not only at startup, since the server's
     * stats arrive later. Each build runs the startup properties, then swaps in the current stats.
     */
    private static Item.Properties tracked(Item.Properties properties, UnaryOperator<DataComponentMap> retune) {
        ItemPropertiesAccessor accessor = (ItemPropertiesAccessor) properties;
        DataComponentInitializers.Initializer<Item> startup = accessor.oad2$componentInitializer();
        accessor.oad2$setComponentInitializer((components, context, key) -> {
            DataComponentMap.Builder built = DataComponentMap.builder();
            startup.run(built, context, key);
            components.addAll(retune.apply(built.build()));
        });
        return properties;
    }

    private static UnaryOperator<DataComponentMap> armor(Oad2Tier tier, ArmorType type) {
        return components -> {
            ArmorMaterial material = tier.armorMaterial();
            return DataComponentMap.builder().addAll(components)
                    .set(DataComponents.MAX_DAMAGE, type.getDurability(material.durability()))
                    .set(DataComponents.ENCHANTABLE, new Enchantable(material.enchantmentValue()))
                    .set(DataComponents.ATTRIBUTE_MODIFIERS, material.createAttributes(type))
                    .build();
        };
    }

    /** Shifts the startup attack damage by the change in the tier's, and points mining rules at its speed. Hoes keep their flat damage, and swords mine at their own speeds. */
    private static UnaryOperator<DataComponentMap> tool(Oad2Tier tier, Oad2ToolType type) {
        float startupDamage = tier.stats().attackDamage();
        return components -> {
            ToolMaterial material = tier.toolMaterial();
            float shift = type == Oad2ToolType.HOE ? 0 : material.attackDamageBonus() - startupDamage;
            List<ItemAttributeModifiers.Entry> attributes = components.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers().stream()
                    .map(entry -> entry.modifier().is(Item.BASE_ATTACK_DAMAGE_ID) ? new ItemAttributeModifiers.Entry(entry.attribute(),
                            new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, entry.modifier().amount() + shift, entry.modifier().operation()), entry.slot(), entry.display()) : entry)
                    .toList();
            DataComponentMap.Builder retuned = DataComponentMap.builder().addAll(components)
                    .set(DataComponents.MAX_DAMAGE, material.durability())
                    .set(DataComponents.ENCHANTABLE, new Enchantable(material.enchantmentValue()))
                    .set(DataComponents.ATTRIBUTE_MODIFIERS, new ItemAttributeModifiers(attributes));
            Tool tool = components.get(DataComponents.TOOL);
            if (tool != null && type != Oad2ToolType.SWORD) {
                retuned.set(DataComponents.TOOL, new Tool(tool.rules().stream()
                        .map(rule -> rule.speed().isPresent() ? new Tool.Rule(rule.blocks(), Optional.of(material.speed()), rule.correctForDrops()) : rule).toList(),
                        tool.defaultMiningSpeed(), tool.damagePerBlock(), tool.canDestroyBlocksInCreative()));
            }
            return retuned.build();
        };
    }

    /** Rebuilds every item's components once a world's own stats apply, since the world loaded them with the startup ones. */
    public static void rebuildComponents(MinecraftServer server) {
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(server.registryAccess()).stream()
                .filter(pending -> pending.key().equals(Registries.ITEM))
                .forEach(DataComponentInitializers.PendingComponents::apply);
    }

    private static final List<Identifier> UPGRADE_BASE_ICONS = Stream.of("helmet", "sword", "chestplate", "pickaxe", "leggings", "axe", "boots", "hoe", "shovel", "spear")
            .map(slot -> Identifier.withDefaultNamespace("container/slot/" + slot))
            .toList();

    private static Item upgradeTemplate(Oad2Tier tier, Item.Properties properties) {
        Component previous = tier.previous().map(Oad2Items::name).orElse(Component.translatable("smithing_template.oad2.upgrade.netherite"));
        return new SmithingTemplateItem(
                Component.translatable("smithing_template.oad2.upgrade.applies_to", previous).withStyle(ChatFormatting.BLUE),
                name(tier).withStyle(ChatFormatting.BLUE),
                Component.translatable("smithing_template.oad2.upgrade.base_slot_description", previous),
                Component.translatable("smithing_template.oad2.upgrade.additions_slot_description", name(tier)),
                UPGRADE_BASE_ICONS,
                List.of(Identifier.withDefaultNamespace("container/slot/diamond")),
                properties);
    }

    private static MutableComponent name(Oad2Tier tier) {
        return Component.translatable(MATERIALS.get(tier).getDescriptionId());
    }

    private static Item blockItem(BiConsumer<Identifier, Item> registrar, Oad2Tier tier, Block block) {
        return item(registrar, tier, BuiltInRegistries.BLOCK.getKey(block).getPath(), props -> new BlockItem(block, props),
                new Item.Properties().useBlockDescriptionPrefix());
    }

    private static Item item(BiConsumer<Identifier, Item> registrar, Oad2Tier tier, String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        Item item = item(registrar, name, factory, properties.component(DataComponents.TOOLTIP_STYLE, tier.tooltipStyle()));
        TIERS.put(item, tier);
        return item;
    }

    private static Item item(BiConsumer<Identifier, Item> registrar, String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        Identifier id = Constants.id(name);
        Item item = factory.apply(properties.setId(ResourceKey.create(Registries.ITEM, id)));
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
