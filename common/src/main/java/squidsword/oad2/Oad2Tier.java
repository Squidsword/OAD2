package squidsword.oad2;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import squidsword.oad2.config.Oad2Config;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public enum Oad2Tier implements StringRepresentable {
    PINK_SAPPHIRE("pink_sapphire", 0xCD73F0, 0xF0C3FF, 0xF0C3FF, "I", 0, 35, UniformInt.of(4, 8)),
    BLACK_OPAL("black_opal", 0xAA78E0, 0x27C8D2, 0x27C8D2, "II", 0, 15, UniformInt.of(5, 9)),
    MYTHRIL("mythril", 0xD2E0F5, 0x78DCAA, 0x78DCAA, "III", 0.05F, 20, UniformInt.of(6, 10)),
    AETHERITE("aetherite", 0x84B1FA, 0x54E5FC, 0x54E5FC, "IV", 0.1F, 18, UniformInt.of(7, 11)),
    EMPYRIUM("empyrium", 0xF98E05, 0xFDEF76, 0xFDEF76, "V", 0.15F, 15, UniformInt.of(8, 12)),
    ETERNIUM("eternium", 0xFEAEF9, 0xC3ECFD, 0xFED7B9, "VI", 0.2F, 25, UniformInt.of(9, 13));

    private static final int NETHERITE_ARMOR_DURABILITY = 37;

    public static final Codec<Oad2Tier> CODEC = StringRepresentable.fromEnum(Oad2Tier::values);

    /** The stats in play, the server's snapshot or what it sent this client. Unset, they come from the config. */
    @Nullable
    private static List<Stats> applied;

    private final String id;
    private final int nameColor;
    private final int subColor;
    private final int researchColor;
    private final String numeral;
    private final float knockbackResistance;
    private final int enchantability;
    private final IntProvider oreExperience;
    private final TagKey<Item> armorRepairs;
    private final TagKey<Block> incorrectBlocks;
    private final TagKey<Item> toolMaterials;

    /** A tier's gear numbers. Armor durability is the multiplier vanilla scales each slot's base by. */
    public record Stats(int helmetArmor, int chestplateArmor, int leggingsArmor, int bootsArmor, float toughness, float knockbackResistance,
                        int armorDurability, int toolDurability, float miningSpeed, float attackDamage, int enchantability) {

        public static final Codec<Stats> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("helmet_armor").forGetter(Stats::helmetArmor),
                Codec.INT.fieldOf("chestplate_armor").forGetter(Stats::chestplateArmor),
                Codec.INT.fieldOf("leggings_armor").forGetter(Stats::leggingsArmor),
                Codec.INT.fieldOf("boots_armor").forGetter(Stats::bootsArmor),
                Codec.FLOAT.fieldOf("toughness").forGetter(Stats::toughness),
                Codec.FLOAT.fieldOf("knockback_resistance").forGetter(Stats::knockbackResistance),
                Codec.INT.fieldOf("armor_durability").forGetter(Stats::armorDurability),
                Codec.INT.fieldOf("tool_durability").forGetter(Stats::toolDurability),
                Codec.FLOAT.fieldOf("mining_speed").forGetter(Stats::miningSpeed),
                Codec.FLOAT.fieldOf("attack_damage").forGetter(Stats::attackDamage),
                Codec.INT.fieldOf("enchantability").forGetter(Stats::enchantability)
        ).apply(instance, Stats::new));

        public Map<ArmorItem.Type, Integer> defense() {
            Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorMaterials.NETHERITE.value().defense());
            defense.put(ArmorItem.Type.HELMET, helmetArmor);
            defense.put(ArmorItem.Type.CHESTPLATE, chestplateArmor);
            defense.put(ArmorItem.Type.LEGGINGS, leggingsArmor);
            defense.put(ArmorItem.Type.BOOTS, bootsArmor);
            return defense;
        }
    }

    Oad2Tier(String id, int nameColor, int subColor, int researchColor, String numeral, float knockbackResistance, int enchantability, IntProvider oreExperience) {
        this.id = id;
        this.nameColor = nameColor;
        this.subColor = subColor;
        this.researchColor = researchColor;
        this.numeral = numeral;
        this.knockbackResistance = knockbackResistance;
        this.enchantability = enchantability;
        this.oreExperience = oreExperience;
        this.armorRepairs = TagKey.create(Registries.ITEM, Constants.id("repairs_" + id + "_armor"));
        this.incorrectBlocks = TagKey.create(Registries.BLOCK, Constants.id("incorrect_for_" + id + "_tool"));
        this.toolMaterials = TagKey.create(Registries.ITEM, Constants.id(id + "_tool_materials"));
    }

    /** The stats the mod ships with, built on Netherite. */
    public Stats defaults() {
        int level = ordinal() + 1;
        Map<ArmorItem.Type, Integer> defense = defense(ordinal());
        return new Stats(defense.get(ArmorItem.Type.HELMET), defense.get(ArmorItem.Type.CHESTPLATE), defense.get(ArmorItem.Type.LEGGINGS), defense.get(ArmorItem.Type.BOOTS),
                toughness(ordinal()), ArmorMaterials.NETHERITE.value().knockbackResistance() + knockbackResistance,
                durability(NETHERITE_ARMOR_DURABILITY, level), durability(ToolMaterial.NETHERITE.durability(), level),
                ToolMaterial.NETHERITE.speed() + 2 * level, ToolMaterial.NETHERITE.attackDamageBonus() + level, enchantability);
    }

    public Stats stats() {
        return applied == null ? Oad2Config.stats(this) : applied.get(ordinal());
    }

    /** Every tier's stats in play, in tier order. */
    public static List<Stats> allStats() {
        return Arrays.stream(values()).map(Oad2Tier::stats).toList();
    }

    /** Fixes every tier's stats for a running world, or clears them with null once it ends. */
    public static void apply(@Nullable List<Stats> stats) {
        applied = stats;
    }

    /** Each tier lasts 1.2× as long as the one before it, starting one step above Netherite. */
    private static int durability(int netherite, int level) {
        return (int) Math.round(netherite * Math.pow(1.2, level));
    }

    /**
     * Tiers alternate on top of Netherite: Pink Sapphire adds +1 toughness per piece, Black Opal one armor point, and so on. Armor points land on the
     * chestplate, then leggings, then helmet. The order lives here, not in a static field, because enum constants are built before
     * the enum's static fields are set.
     */
    private static Map<ArmorItem.Type, Integer> defense(int tier) {
        List<ArmorItem.Type> order = List.of(ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.HELMET);
        Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorMaterials.NETHERITE.value().defense());
        for (ArmorItem.Type type : order.subList(0, (tier + 1) / 2)) {
            defense.merge(type, 1, Integer::sum);
        }
        return defense;
    }

    private static float toughness(int tier) {
        return ArmorMaterials.NETHERITE.value().toughness() + (tier + 2) / 2;
    }

    public String id() {
        return id;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public int nameColor() {
        return nameColor;
    }

    public int subColor() {
        return subColor;
    }

    public int researchColor() {
        return researchColor;
    }

    public String numeral() {
        return numeral;
    }

    public ResourceLocation tooltipStyle() {
        return Constants.id(id);
    }

    public Optional<Oad2Tier> previous() {
        return ordinal() == 0 ? Optional.empty() : Optional.of(values()[ordinal() - 1]);
    }

    public Optional<Oad2Tier> next() {
        return ordinal() + 1 < values().length ? Optional.of(values()[ordinal() + 1]) : Optional.empty();
    }

    /** Armor points a full set has past vanilla's cap of 20. */
    public int overloadedArmor() {
        return Arrays.stream(ArmorItem.Type.values()).filter(type -> type != ArmorItem.Type.BODY).mapToInt(type -> stats().defense().get(type)).sum() - 20;
    }

    public ArmorMaterial armorMaterial() {
        Stats stats = stats();
        return new ArmorMaterial(stats.defense(), stats.enchantability(), SoundEvents.ARMOR_EQUIP_DIAMOND, () -> Ingredient.of(armorRepairs),
                List.of(new ArmorMaterial.Layer(Constants.id(id))), stats.toughness(), stats.knockbackResistance());
    }

    /** The base each armor piece's durability scales from, like vanilla's 37 for Netherite. */
    public int armorDurability() {
        return stats().armorDurability();
    }

    public ToolMaterial toolMaterial() {
        Stats stats = stats();
        return new ToolMaterial(incorrectBlocks, stats.toolDurability(), stats.miningSpeed(), stats.attackDamage(), stats.enchantability(), toolMaterials);
    }

    public IntProvider oreExperience() {
        return oreExperience;
    }
}
