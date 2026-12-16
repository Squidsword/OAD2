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
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;
import squidsword.oad2.ToolMaterial;
import squidsword.oad2.mixin.ItemComponentsAccessor;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2ArmorItem;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.Oad2ToolType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;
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
                tools.put(type, retunable(item(registrar, tier, tier.id() + "_" + type.id(), properties -> type.create(new LiveTier(tier), properties), new Item.Properties().fireResistant()),
                        tool(tier, type)));
            }
            TOOLS.put(tier, tools);

            Map<ArmorItem.Type, Item> armor = new EnumMap<>(ArmorItem.Type.class);
            for (ArmorItem.Type type : ARMOR_TYPES) {
                armor.put(type, retunable(item(registrar, tier, tier.id() + "_" + type.getName(), properties -> new Oad2ArmorItem(tier, armorMaterial(tier), type, properties),
                        new Item.Properties().durability(type.getDurability(tier.armorDurability())).fireResistant()), armor(tier, type)));
            }
            ARMOR.put(tier, armor);
        }
    }

    /**
     * Gear components follow the tier's stats in play, which a world only fixes once it starts. Every stack keeps the component map its item
     * had when the stack was made, so rather than swap that map, the map itself reads the latest stats.
     */
    private static final class Retunable implements DataComponentMap {

        private final DataComponentMap startup;
        private final UnaryOperator<DataComponentMap> retune;
        private volatile DataComponentMap current;

        Retunable(DataComponentMap startup, UnaryOperator<DataComponentMap> retune) {
            this.startup = startup;
            this.retune = retune;
            this.current = retune.apply(startup);
        }

        @Override
        @Nullable
        public <T> T get(DataComponentType<? extends T> type) {
            return current.get(type);
        }

        @Override
        public Set<DataComponentType<?>> keySet() {
            return current.keySet();
        }

        void rebuild() {
            current = retune.apply(startup);
        }
    }

    private static final List<Retunable> RETUNABLE = new ArrayList<>();

    private static Item retunable(Item item, UnaryOperator<DataComponentMap> retune) {
        Retunable components = new Retunable(item.components(), retune);
        ((ItemComponentsAccessor) item).oad2$setComponents(components);
        RETUNABLE.add(components);
        return item;
    }

    /** Points every piece of gear at the tier stats in play. Run once a world's stats apply, and again once they clear. */
    public static void rebuildComponents() {
        RETUNABLE.forEach(Retunable::rebuild);
    }

    private static UnaryOperator<DataComponentMap> armor(Oad2Tier tier, ArmorItem.Type type) {
        return components -> DataComponentMap.builder().addAll(components)
                .set(DataComponents.MAX_DAMAGE, type.getDurability(tier.armorDurability()))
                .set(DataComponents.ATTRIBUTE_MODIFIERS, Oad2ArmorItem.attributes(tier.armorMaterial(), type))
                .build();
    }

    /** Shifts the startup attack damage by the change in the tier's, and points mining rules at its speed. Hoes keep their flat damage, and swords mine at their own speeds. */
    private static UnaryOperator<DataComponentMap> tool(Oad2Tier tier, Oad2ToolType type) {
        float startupDamage = tier.stats().attackDamage();
        return components -> {
            ToolMaterial material = tier.toolMaterial();
            float shift = type == Oad2ToolType.HOE ? 0 : material.attackDamageBonus() - startupDamage;
            ItemAttributeModifiers startup = components.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
            List<ItemAttributeModifiers.Entry> attributes = startup.modifiers().stream()
                    .map(entry -> entry.attribute().is(Attributes.ATTACK_DAMAGE) ? new ItemAttributeModifiers.Entry(entry.attribute(),
                            new AttributeModifier(entry.modifier().id(), entry.modifier().amount() + shift, entry.modifier().operation()), entry.slot()) : entry)
                    .toList();
            DataComponentMap.Builder retuned = DataComponentMap.builder().addAll(components)
                    .set(DataComponents.MAX_DAMAGE, material.durability())
                    .set(DataComponents.ATTRIBUTE_MODIFIERS, new ItemAttributeModifiers(attributes, startup.showInTooltip()));
            Tool tool = components.get(DataComponents.TOOL);
            if (tool != null && type != Oad2ToolType.SWORD) {
                retuned.set(DataComponents.TOOL, new Tool(tool.rules().stream()
                        .map(rule -> rule.speed().isPresent() ? new Tool.Rule(rule.blocks(), Optional.of(material.speed()), rule.correctForDrops()) : rule).toList(),
                        tool.defaultMiningSpeed(), tool.damagePerBlock()));
            }
            return retuned.build();
        };
    }

    /** A tool's Tier that reads the tier's stats on each call, so enchantability and repairs follow the world's config. */
    private record LiveTier(Oad2Tier tier) implements Tier {

        @Override
        public int getUses() {
            return tier.toolMaterial().getUses();
        }

        @Override
        public float getSpeed() {
            return tier.toolMaterial().getSpeed();
        }

        @Override
        public float getAttackDamageBonus() {
            return tier.toolMaterial().getAttackDamageBonus();
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return tier.toolMaterial().getIncorrectBlocksForDrops();
        }

        @Override
        public int getEnchantmentValue() {
            return tier.toolMaterial().getEnchantmentValue();
        }

        @Override
        public Ingredient getRepairIngredient() {
            return tier.toolMaterial().getRepairIngredient();
        }
    }

    private static final List<ResourceLocation> UPGRADE_BASE_ICONS = Stream.of("armor_slot_helmet", "slot_sword", "armor_slot_chestplate", "slot_pickaxe",
                    "armor_slot_leggings", "slot_axe", "armor_slot_boots", "slot_hoe", "slot_shovel")
            .map(slot -> ResourceLocation.withDefaultNamespace("item/empty_" + slot))
            .toList();

    /** Registered by each loader before items, so the armor can hold it. */
    /** Direct holders, since the armor material registry fills after items. ArmorItem never looks a material up by id. */
    private static final Map<Oad2Tier, Holder<ArmorMaterial>> ARMOR_MATERIALS = new EnumMap<>(Oad2Tier.class);

    private static Holder<ArmorMaterial> armorMaterial(Oad2Tier tier) {
        return ARMOR_MATERIALS.computeIfAbsent(tier, t -> Holder.direct(t.armorMaterial()));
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
