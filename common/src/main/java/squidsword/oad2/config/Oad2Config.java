package squidsword.oad2.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.research.ResearchUpgrade;

import net.minecraft.network.chat.Component;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * OAD2's server config, config/oad2-server.toml, which syncs to every client. A copy in a world's serverconfig/ (Fabric) or syncedconfig/
 * (NeoForge) folder overrides it for that world. Every default is the value the mod shipped with, so a fresh file
 * changes nothing. Gameplay reads each value through {@link Setting}, which falls back to the default whenever no server config is
 * loaded: in unit tests, during startup, and on the title screen.
 */
public final class Oad2Config {

    public static final ModConfigSpec SPEC;
    private static final List<ModConfigSpec.ConfigValue<?>> VALUES = new ArrayList<>();

    private static final Map<Oad2Tier, TierSettings> TIERS = new EnumMap<>(Oad2Tier.class);

    public static final Setting<Double> ARMOR_CAP;
    public static final Setting<Double> ARMOR_TOUGHNESS_CAP;
    public static final Setting<Double> BLOCK_REACH_CAP;
    public static final Setting<Double> ENTITY_REACH_CAP;

    public static final Setting<Double> MIN_RARITY;
    public static final Setting<Double> MAX_RARITY;
    public static final Setting<Double> RARITY_CURVE;
    public static final Setting<Integer> MINED_CAP;
    public static final Setting<Integer> MIN_VEIN_SIZE;
    public static final Setting<Integer> STARTING_MAX_VEIN_SIZE;
    public static final Setting<List<? extends Integer>> VEIN_SIZE_STEPS;
    public static final Setting<Double> ORE_DENSITY;

    public static final Setting<Integer> SHOW_RADIUS;
    public static final Setting<Integer> HIDE_RADIUS;
    public static final Setting<Integer> RESEARCH_RADIUS;
    public static final Setting<Integer> VEIN_UPDATE_TICKS;
    public static final Setting<Boolean> SHOW_BURIED;

    public static final Setting<Integer> DISCOVER_PRICE;
    public static final Setting<List<? extends Integer>> OWN_GEM_PRICE_STEPS;
    public static final Setting<List<? extends Integer>> OWN_GEM_COSTS;

    public static final Setting<Double> SINGULARITY_SCALE;
    public static final Setting<Double> SINGULARITY_EXPONENT;
    public static final Setting<Double> SINGULARITY_WEIGHT_GROWTH;
    public static final Setting<Integer> CONSUME_HOLD_GAP;
    public static final Setting<Integer> CONSUME_FIRST_DOUBLING;
    public static final Setting<Integer> CONSUME_DOUBLING_SPEEDUP;
    public static final Setting<Integer> CONSUME_FASTEST_DOUBLING;

    public static final Setting<Double> COLLECTION_PERCENT_EACH;

    private static final Map<ResearchUpgrade, Setting<Boolean>> ENABLED = new EnumMap<>(ResearchUpgrade.class);
    private static final Map<ResearchUpgrade, Supplier<List<? extends Integer>>> PRICES = new EnumMap<>(ResearchUpgrade.class);
    private static final Map<String, Setting<Double>> STEPS = new HashMap<>();
    private static final Map<ResearchUpgrade, Tuned> TUNED = new EnumMap<>(ResearchUpgrade.class);

    public static final Setting<Integer> SKYBORNE_ANVIL_COST;
    public static final Setting<Integer> MOLTEN_EDGE_BURN_INTERVAL;
    public static final Setting<Double> RAVENOUS_SPEED;
    public static final Setting<Double> BARBED_DAMAGE;
    public static final Setting<Integer> PLUNDER_MAX_LOOTING;
    public static final Setting<Integer> PROSPECTOR_MAX_FORTUNE;
    public static final Setting<Double> HERDER_RANGE;
    public static final Setting<Double> DEEPDELVE_SPEED;
    public static final Setting<Double> MARKSMAN_DRAW_SPEED;
    public static final Setting<Double> SALVAGE_REFUND;
    public static final Setting<Double> GOURMAND_SPEED;
    public static final Setting<Double> QUICKFIRE_SPEED;
    public static final Setting<Double> EVERBURN_DURATION;
    public static final Setting<Integer> MOLTEN_CORE_SPRINT_LEVEL;
    public static final Setting<Double> BURROWER_SPEED;
    public static final Setting<Integer> PRISMATIC_MENDING_REPAIR;
    public static final Setting<Double> EVERSTRIDE_STEP;
    public static final Setting<Double> WORLDBREAKER_HARDNESS;
    public static final Setting<Double> PACIFY_RADIUS;
    public static final Setting<Double> SIPHON_EXPERIENCE;
    public static final Setting<Double> SIPHON_RANGE;
    public static final Setting<Double> UNDYING_SAVE_CHANCE;
    public static final Setting<Double> SKYWARD_SAVE_CHANCE;

    /** Read once a world starts, then fixed until it stops, since gear stats are baked into item components. */
    private record TierSettings(Setting<Integer> helmetArmor, Setting<Integer> chestplateArmor, Setting<Integer> leggingsArmor, Setting<Integer> bootsArmor,
                                Setting<Double> toughness, Setting<Double> knockbackResistance, Setting<Integer> armorDurability, Setting<Integer> toolDurability,
                                Setting<Double> miningSpeed, Setting<Double> attackDamage, Setting<Integer> enchantability) {

        Oad2Tier.Stats stats() {
            return new Oad2Tier.Stats(helmetArmor.get(), chestplateArmor.get(), leggingsArmor.get(), bootsArmor.get(), toughness.get().floatValue(),
                    knockbackResistance.get().floatValue(), armorDurability.get(), toolDurability.get(), miningSpeed.get().floatValue(),
                    attackDamage.get().floatValue(), enchantability.get());
        }
    }

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Each tier's armor and tools. A world reads these when it starts, so changes take a restart.").push("tiers");
        for (Oad2Tier tier : Oad2Tier.values()) {
            Oad2Tier.Stats stats = tier.defaults();
            builder.push(tier.id());
            TIERS.put(tier, new TierSettings(
                    define(builder.comment("Armor points on the helmet").worldRestart(), "helmet_armor", stats.helmetArmor(), 0, 1024),
                    define(builder.comment("Armor points on the chestplate").worldRestart(), "chestplate_armor", stats.chestplateArmor(), 0, 1024),
                    define(builder.comment("Armor points on the leggings").worldRestart(), "leggings_armor", stats.leggingsArmor(), 0, 1024),
                    define(builder.comment("Armor points on the boots").worldRestart(), "boots_armor", stats.bootsArmor(), 0, 1024),
                    define(builder.comment("Armor toughness on each piece").worldRestart(), "armor_toughness", stats.toughness(), 0, 1024),
                    define(builder.comment("Knockback resistance on each piece. 0.1 is 10%").worldRestart(), "knockback_resistance", stats.knockbackResistance(), 0, 1),
                    define(builder.comment("Armor durability, which vanilla multiplies by each slot's base: 11 for helmets, 16 chestplates, 15 leggings, 13 boots")
                            .worldRestart(), "armor_durability", stats.armorDurability(), 1, 1_000_000),
                    define(builder.comment("Uses before a tool breaks").worldRestart(), "tool_durability", stats.toolDurability(), 1, 100_000_000),
                    define(builder.comment("Mining speed on the blocks a tool is for").worldRestart(), "mining_speed", stats.miningSpeed(), 0, 1024),
                    define(builder.comment("Attack damage each weapon adds on top of its base, like Netherite's 4").worldRestart(), "attack_damage", stats.attackDamage(), -1024, 1024),
                    define(builder.comment("Enchantability of armor and tools. Higher rolls better enchantments").worldRestart(), "enchantability", stats.enchantability(), 1, 1024)));
            builder.pop();
        }
        builder.pop();

        builder.comment("Limits on player stats").push("caps");
        ARMOR_CAP = define(builder.comment("Armor that counts toward damage reduction. Each point is 4%, so 23 is 92%. Vanilla's is 20"), "armor", 23.0, 0, 25);
        ARMOR_TOUGHNESS_CAP = define(builder.comment("Highest armor toughness. Vanilla's is 20"), "armor_toughness", 1024.0, 0, 1_000_000);
        BLOCK_REACH_CAP = define(builder.comment("Highest block reach. Vanilla's is 64"), "block_reach", 1024.0, 0, 1_000_000);
        ENTITY_REACH_CAP = define(builder.comment("Highest attack reach. Vanilla's is 64"), "entity_reach", 1024.0, 0, 1_000_000);
        builder.pop();

        builder.comment("How Discovery research makes each ore more common, and its veins bigger, as you mine the ore before it").push("discovery");
        MIN_RARITY = define(builder.comment("How many times rarer than the previous ore a fully researched ore is"), "min_rarity", Math.sqrt(2), 1, 1024);
        MAX_RARITY = define(builder.comment("How many times rarer than the previous ore a freshly discovered ore is"), "max_rarity", 8.0, 1, 1024);
        RARITY_CURVE = define(builder.comment("How front-loaded the spawn chance gains are. Smaller pays out sooner"), "rarity_curve", 384.0, 1, 1_000_000);
        MINED_CAP = define(builder.comment("Ores mined past this count no longer help"), "mined_cap", 512, 1, 1_000_000);
        MIN_VEIN_SIZE = define(builder.comment("Fewest blocks in a vein"), "min_vein_size", 2, 1, 64);
        STARTING_MAX_VEIN_SIZE = define(builder.comment("Most blocks in a vein before any vein size steps"), "starting_max_vein_size", 4, 1, 64);
        VEIN_SIZE_STEPS = defineList(builder.comment("Mined counts that each add one block to the biggest vein size, in order"), "vein_size_steps", List.of(32, 64, 128, 256), 0);
        ORE_DENSITY = define(builder.comment("Hidden veins per vanilla diamond vein. Enough room for every tier at full research. Changing it moves veins"),
                "ore_density", 2.25, 0.01, 1024);
        builder.pop();

        builder.comment("Hidden veins show as ore near players").push("veins");
        SHOW_RADIUS = define(builder.comment("Veins this close to a player can show"), "show_radius", 96, 1, 1024);
        HIDE_RADIUS = define(builder.comment("Veins turn back to stone once no player is this close"), "hide_radius", 112, 1, 1024);
        RESEARCH_RADIUS = define(builder.comment("Players this close to a vein lend it their research"), "research_radius", 128, 1, 1024);
        VEIN_UPDATE_TICKS = define(builder.comment("Ticks between vein checks"), "update_ticks", 20, 1, 1200);
        SHOW_BURIED = define(builder.comment("Show veins near players even while buried, so x-ray mods can find them. Off shows a vein only once it's uncovered"),
                "show_buried", false);
        builder.pop();

        builder.comment("Research Table prices").push("research_table");
        DISCOVER_PRICE = define(builder.comment("Previous gems to discover a tier"), "discover_price", 24, 0, 2304);
        OWN_GEM_PRICE_STEPS = defineList(builder.comment("Price steps for own gems: a level priced at most the first step costs the first own gem count, and so on"),
                "own_gem_price_steps", List.of(4, 12, 30), 0);
        OWN_GEM_COSTS = defineList(builder.comment("Own gems a level costs, one per price step plus one for prices above the last"), "own_gem_costs", List.of(1, 2, 4, 6), 1);
        builder.pop();

        builder.comment("The Singularity: each material consumed adds scale * (weight * count)^exponent percent to every research bonus").push("singularity");
        SINGULARITY_SCALE = define(builder.comment("Percent scale of each material's bonus"), "scale", 0.5, 0, 1024);
        SINGULARITY_EXPONENT = define(builder.comment("How much each consumed gem helps less than the last. 1 is no falloff"), "exponent", 0.4, 0, 1);
        SINGULARITY_WEIGHT_GROWTH = define(builder.comment("Each material weighs this many times the one before it: Diamond 1, then Pink Sapphire and on"),
                "weight_growth", Math.sqrt(2), 0, 1024);
        CONSUME_HOLD_GAP = define(builder.comment("Ticks after a consume that still count as holding the button"), "hold_gap_ticks", 10, 0, 1200);
        CONSUME_FIRST_DOUBLING = define(builder.comment("Ticks of holding before each consume takes twice as many gems"), "first_doubling_ticks", 60, 1, 12000);
        CONSUME_DOUBLING_SPEEDUP = define(builder.comment("Each doubling comes this many ticks sooner than the last"), "doubling_speedup_ticks", 2, 0, 12000);
        CONSUME_FASTEST_DOUBLING = define(builder.comment("Fewest ticks between doublings"), "fastest_doubling_ticks", 10, 1, 12000);
        builder.pop();

        builder.comment("Every Signature owned adds to five final multipliers: damage, experience, crop growth, mob loot and ore drops").push("signature_collection");
        COLLECTION_PERCENT_EACH = define(builder.comment("Percent each Signature adds"), "percent_each", 1.0, 0, 1024);
        builder.pop();

        builder.comment("Each research upgrade. A disabled one leaves the table and does nothing. Players keep their levels in it for when it comes back")
                .push("upgrades");
        for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
            builder.comment(title(upgrade)).push(upgrade.getSerializedName());
            ENABLED.put(upgrade, define(builder.comment("Whether this upgrade can be researched and works"), "enabled", true));
            if (upgrade.onlyAt().isPresent()) {
                Setting<Integer> price = define(builder.comment("Previous gems it costs"), "price", upgrade.defaultCosts().getFirst(), 0, 2304);
                PRICES.put(upgrade, () -> List.of(price.get()));
            } else {
                PRICES.put(upgrade, defineList(builder.comment("Previous gems each level costs, one entry per level"), "prices", upgrade.defaultCosts(), 1));
            }
            for (ResearchUpgrade.Effect effect : upgrade.effects()) {
                STEPS.put(effect.id(), define(builder.comment("What each level adds" + (effect.percent() ? ", in percent" : "")), effect.id() + "_per_level",
                        effect.defaultStep(), -1024, 1024));
            }
            builder.pop();
        }
        builder.pop();

        SKYBORNE_ANVIL_COST = upgrade(builder, ResearchUpgrade.SKYBORNE, () -> define(builder.comment("Levels the anvil charges to fuse an Elytra"), "anvil_cost", 5, 0, 1024));
        MOLTEN_EDGE_BURN_INTERVAL = upgrade(builder, ResearchUpgrade.MOLTEN_EDGE,
                () -> define(builder.comment("Ticks between burn damage. Vanilla's is 20"), "burn_interval_ticks", 14, 1, 1200));
        RAVENOUS_SPEED = upgrade(builder, ResearchUpgrade.RAVENOUS,
                () -> define(builder.comment("Share of speed kept while eating. Vanilla keeps 0.2"), "speed_kept", 0.7, 0, 1));
        BARBED_DAMAGE = upgrade(builder, ResearchUpgrade.BARBED, () -> define(builder.comment("Thorns damage multiplier"), "thorns_multiplier", 2.0, 0, 1024));
        PLUNDER_MAX_LOOTING = upgrade(builder, ResearchUpgrade.PLUNDER, () -> define(builder.comment("Highest Looting an anvil combines to"), "max_looting", 4, 1, 255));
        PROSPECTOR_MAX_FORTUNE = upgrade(builder, ResearchUpgrade.PROSPECTOR, () -> define(builder.comment("Highest Fortune an anvil combines to"), "max_fortune", 4, 1, 255));
        HERDER_RANGE = upgrade(builder, ResearchUpgrade.HERDER, () -> define(builder.comment("How many times farther animals follow your food"), "range_multiplier", 3.0, 1, 64));
        DEEPDELVE_SPEED = upgrade(builder, ResearchUpgrade.DEEPDELVE,
                () -> define(builder.comment("Mining speed multiplier on deepslate and obsidian"), "speed_multiplier", 2.0, 0, 1024));
        MARKSMAN_DRAW_SPEED = upgrade(builder, ResearchUpgrade.MARKSMAN, () -> define(builder.comment("Draw speed multiplier"), "draw_speed_multiplier", 1.4, 0.01, 1024));
        SALVAGE_REFUND = upgrade(builder, ResearchUpgrade.SALVAGE, () -> define(builder.comment("Share of spent experience refunded"), "refund", 0.6, 0, 1024));
        GOURMAND_SPEED = upgrade(builder, ResearchUpgrade.GOURMAND, () -> define(builder.comment("Eating speed multiplier"), "speed_multiplier", 1.4, 0.01, 1024));
        QUICKFIRE_SPEED = upgrade(builder, ResearchUpgrade.QUICKFIRE, () -> define(builder.comment("Smelting speed multiplier"), "speed_multiplier", 1.4, 0.01, 1024));
        EVERBURN_DURATION = upgrade(builder, ResearchUpgrade.EVERBURN, () -> define(builder.comment("Fuel duration multiplier"), "duration_multiplier", 1.4, 0, 1024));
        MOLTEN_CORE_SPRINT_LEVEL = upgrade(builder, ResearchUpgrade.MOLTEN_CORE,
                () -> define(builder.comment("Sprinting needs more food than this. Vanilla's is 6"), "sprint_food_level", 2, 0, 20));
        BURROWER_SPEED = upgrade(builder, ResearchUpgrade.BURROWER, () -> define(builder.comment("Crawling speed multiplier"), "speed_multiplier", 2.0, 0, 1024));
        PRISMATIC_MENDING_REPAIR = upgrade(builder, ResearchUpgrade.PRISMATIC_MENDING,
                () -> define(builder.comment("Mending repair multiplier"), "repair_multiplier", 2, 0, 1024));
        EVERSTRIDE_STEP = upgrade(builder, ResearchUpgrade.EVERSTRIDE,
                () -> define(builder.comment("Step height added to vanilla's 0.6"), "step_height_bonus", 0.4, 0, 64));
        WORLDBREAKER_HARDNESS = upgrade(builder, ResearchUpgrade.WORLDBREAKER,
                () -> define(builder.comment("How hard bedrock mines. Obsidian is 50"), "bedrock_hardness", 500.0, 0.01, 1_000_000));
        PACIFY_RADIUS = upgrade(builder, ResearchUpgrade.PACIFY, () -> define(builder.comment("Blocks from the wearer that creeper blasts are spared"), "radius", 16.0, 0, 1024));
        SIPHON_EXPERIENCE = upgrade(builder, ResearchUpgrade.SIPHON, () -> define(builder.comment("Experience multiplier"), "experience_multiplier", 1.2, 0, 1024));
        SIPHON_RANGE = upgrade(builder, ResearchUpgrade.SIPHON, () -> define(builder.comment("Experience pickup range. Vanilla's is 8"), "pickup_range", 16.0, 8, 64));
        UNDYING_SAVE_CHANCE = upgrade(builder, ResearchUpgrade.UNDYING, () -> define(builder.comment("Chance a totem isn't used up"), "save_chance", 0.4, 0, 1));
        SKYWARD_SAVE_CHANCE = upgrade(builder, ResearchUpgrade.SKYWARD, () -> define(builder.comment("Chance a firework isn't used up"), "save_chance", 0.4, 0, 1));

        tuned(ResearchUpgrade.SKYWARD, () -> new Object[]{percent(SKYWARD_SAVE_CHANCE.get())}, SKYWARD_SAVE_CHANCE);
        tuned(ResearchUpgrade.UNDYING, () -> new Object[]{percent(UNDYING_SAVE_CHANCE.get())}, UNDYING_SAVE_CHANCE);
        tuned(ResearchUpgrade.MARKSMAN, () -> new Object[]{percent(MARKSMAN_DRAW_SPEED.get() - 1)}, MARKSMAN_DRAW_SPEED);
        tuned(ResearchUpgrade.QUICKFIRE, () -> new Object[]{percent(QUICKFIRE_SPEED.get() - 1)}, QUICKFIRE_SPEED);
        tuned(ResearchUpgrade.EVERBURN, () -> new Object[]{percent(EVERBURN_DURATION.get() - 1)}, EVERBURN_DURATION);
        tuned(ResearchUpgrade.GOURMAND, () -> new Object[]{percent(GOURMAND_SPEED.get() - 1)}, GOURMAND_SPEED);
        tuned(ResearchUpgrade.SALVAGE, () -> new Object[]{percent(SALVAGE_REFUND.get())}, SALVAGE_REFUND);
        tuned(ResearchUpgrade.MOLTEN_EDGE, () -> new Object[]{percent(20.0 / MOLTEN_EDGE_BURN_INTERVAL.get() - 1)}, MOLTEN_EDGE_BURN_INTERVAL);
        tuned(ResearchUpgrade.BURROWER, () -> new Object[]{number(BURROWER_SPEED.get())}, BURROWER_SPEED);
        tuned(ResearchUpgrade.HERDER, () -> new Object[]{number(HERDER_RANGE.get())}, HERDER_RANGE);
        tuned(ResearchUpgrade.MOLTEN_CORE, () -> new Object[]{number(MOLTEN_CORE_SPRINT_LEVEL.get() / 2.0)}, MOLTEN_CORE_SPRINT_LEVEL);
        tuned(ResearchUpgrade.BARBED, () -> new Object[]{number(BARBED_DAMAGE.get())}, BARBED_DAMAGE);
        tuned(ResearchUpgrade.SIPHON, () -> new Object[]{number(SIPHON_RANGE.get() / 8), percent(SIPHON_EXPERIENCE.get() - 1)}, SIPHON_RANGE, SIPHON_EXPERIENCE);
        tuned(ResearchUpgrade.DEEPDELVE, () -> new Object[]{number(DEEPDELVE_SPEED.get())}, DEEPDELVE_SPEED);
        tuned(ResearchUpgrade.PRISMATIC_MENDING, () -> new Object[]{number(PRISMATIC_MENDING_REPAIR.get())}, PRISMATIC_MENDING_REPAIR);
        tuned(ResearchUpgrade.PLUNDER, () -> new Object[]{Component.translatable("enchantment.level." + PLUNDER_MAX_LOOTING.get())}, PLUNDER_MAX_LOOTING);
        tuned(ResearchUpgrade.PROSPECTOR, () -> new Object[]{Component.translatable("enchantment.level." + PROSPECTOR_MAX_FORTUNE.get())}, PROSPECTOR_MAX_FORTUNE);
        tuned(ResearchUpgrade.EVERSTRIDE, () -> new Object[]{number(0.6 + EVERSTRIDE_STEP.get())}, EVERSTRIDE_STEP);

        SPEC = builder.build();
    }

    /** The numbers an upgrade's description names, once any of them is off its default. */
    private record Tuned(List<Setting<?>> settings, Supplier<Object[]> args) {
    }

    private static void tuned(ResearchUpgrade upgrade, Supplier<Object[]> args, Setting<?>... settings) {
        TUNED.put(upgrade, new Tuned(List.of(settings), args));
    }

    /**
     * Arguments for an upgrade's ".tuned" description, or empty while its numbers are at their defaults, so the shipped wording stays.
     */
    public static Optional<Object[]> descriptionArgs(ResearchUpgrade upgrade) {
        Tuned tuned = TUNED.get(upgrade);
        if (tuned == null || tuned.settings().stream().allMatch(Setting::isDefault)) {
            return Optional.empty();
        }
        return Optional.of(tuned.args().get());
    }

    private static String percent(double fraction) {
        return number(fraction * 100) + "%";
    }

    private static String number(double value) {
        return new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(value);
    }

    /** One value from the file, or its default while no server config is loaded. */
    public record Setting<T>(ModConfigSpec.ConfigValue<T> value) implements Supplier<T> {

        @Override
        public T get() {
            return SPEC.isLoaded() ? value.get() : value.getDefault();
        }

        public boolean isDefault() {
            return get().equals(value.getDefault());
        }
    }

    public static Oad2Tier.Stats stats(Oad2Tier tier) {
        return TIERS.get(tier).stats();
    }

    public static boolean enabled(ResearchUpgrade upgrade) {
        return ENABLED.get(upgrade).get();
    }

    public static List<? extends Integer> prices(ResearchUpgrade upgrade) {
        return PRICES.get(upgrade).get();
    }

    public static float step(ResearchUpgrade.Effect effect) {
        return STEPS.get(effect.id()).get().floatValue();
    }

    /** Every value, for {@link ConfigEvents#reload}. */
    static List<ModConfigSpec.ConfigValue<?>> values() {
        return VALUES;
    }

    /** "Molten Edge: an Empyrium Signature" or "Combat: generic", from the upgrade's id. */
    private static String title(ResearchUpgrade upgrade) {
        StringBuilder name = new StringBuilder();
        for (String word : upgrade.getSerializedName().split("_")) {
            name.append(name.isEmpty() ? "" : " ").append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
        }
        return name + upgrade.onlyAt().map(tier -> ": a " + tier.id().replace('_', ' ') + " Signature").orElse(": on every tier");
    }

    /** A value added to an upgrade's section after the loop that made it, for the upgrades that have their own numbers. */
    private static <T> T upgrade(ModConfigSpec.Builder builder, ResearchUpgrade upgrade, Supplier<T> define) {
        builder.push(List.of("upgrades", upgrade.getSerializedName()));
        T value = define.get();
        builder.pop(2);
        return value;
    }

    private static Setting<Boolean> define(ModConfigSpec.Builder builder, String key, boolean defaultValue) {
        return track(builder.define(key, defaultValue));
    }

    private static Setting<Integer> define(ModConfigSpec.Builder builder, String key, int defaultValue, int min, int max) {
        return track(builder.defineInRange(key, defaultValue, min, max));
    }

    /** Float defaults are written as their shortest decimal, which reads back as the same float. */
    private static Setting<Double> define(ModConfigSpec.Builder builder, String key, float defaultValue, double min, double max) {
        return define(builder, key, Double.parseDouble(Float.toString(defaultValue)), min, max);
    }

    private static Setting<Double> define(ModConfigSpec.Builder builder, String key, double defaultValue, double min, double max) {
        return track(builder.defineInRange(key, defaultValue, min, max));
    }

    private static Setting<List<? extends Integer>> defineList(ModConfigSpec.Builder builder, String key, List<Integer> defaultValue, int minSize) {
        return track(builder.defineList(List.of(key), () -> defaultValue, () -> 1, value -> value instanceof Integer number && number >= 0,
                ModConfigSpec.Range.of(minSize, 64)));
    }

    private static <T> Setting<T> track(ModConfigSpec.ConfigValue<T> value) {
        VALUES.add(value);
        return new Setting<>(value);
    }
}
