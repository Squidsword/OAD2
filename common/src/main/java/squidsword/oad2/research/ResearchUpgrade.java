package squidsword.oad2.research;

import com.mojang.serialization.Codec;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.ArmorType;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.Oad2ToolType;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.config.Oad2Config;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;

/** Declared in the order the research pane lists them: Signature uniques by gear, then the generic sections. Saved by lowercase name. */
public enum ResearchUpgrade implements StringRepresentable {
    MOLTEN_EDGE(Oad2Tier.EMPYRIUM, Gear.ARSENAL, 12),
    PLUNDER(Oad2Tier.EMPYRIUM, Gear.WEAPONS, 20),
    SECOND_WIND(Oad2Tier.MYTHRIL, Gear.SPEAR, 12),
    BOWYER(Oad2Tier.BLACK_OPAL, Gear.RANGED, 8),
    FLETCHER(Oad2Tier.AETHERITE, Gear.RANGED, 20),
    MARKSMAN(Oad2Tier.AETHERITE, Gear.RANGED, 20),
    EVERDRAW(Oad2Tier.ETERNIUM, Gear.BOW, 20),
    TORCHBEARER(Oad2Tier.PINK_SAPPHIRE, Gear.PICKAXE, 4),
    PROSPECTOR(Oad2Tier.PINK_SAPPHIRE, Gear.PICKAXE, 30),
    DEEPDELVE(Oad2Tier.BLACK_OPAL, Gear.PICKAXE, 20),
    SYMBIOSIS(Oad2Tier.MYTHRIL, Gear.PICKAXE_OR_SHOVEL, 20),
    WORLDBREAKER(Oad2Tier.ETERNIUM, Gear.PICKAXE, 30),
    EVERLIT(Oad2Tier.EMPYRIUM, Gear.PICKAXE_CARRIED, 20),
    PRUNE(Oad2Tier.MYTHRIL, Gear.AXE, 12),
    WELLSPRING(Oad2Tier.MYTHRIL, Gear.HOE, 20),
    FORESIGHT(Oad2Tier.PINK_SAPPHIRE, Gear.HELMET, 20),
    SLEEPLESS(Oad2Tier.BLACK_OPAL, Gear.HELMET, 20),
    SKYWARD(Oad2Tier.AETHERITE, Gear.HELMET, 12),
    PACIFY(Oad2Tier.AETHERITE, Gear.HELMET, 12),
    MOLTEN_CROWN(Oad2Tier.EMPYRIUM, Gear.HELMET, 12),
    HERDER(Oad2Tier.MYTHRIL, Gear.HELMET, 12),
    PRISMATIC_MENDING(Oad2Tier.ETERNIUM, Gear.HELMET, 20),
    BARBED(Oad2Tier.BLACK_OPAL, Gear.CHESTPLATE, 12),
    KINSHIP(Oad2Tier.MYTHRIL, Gear.CHESTPLATE, 12),
    UNDYING(Oad2Tier.ETERNIUM, Gear.CHESTPLATE, 30),
    SKYBORNE(Oad2Tier.AETHERITE, Gear.CHESTPLATE, 45),
    MOLTEN_CORE(Oad2Tier.EMPYRIUM, Gear.CHESTPLATE, 20),
    GOURMAND(Oad2Tier.PINK_SAPPHIRE, Gear.CHESTPLATE, 12),
    EVERBURN(Oad2Tier.PINK_SAPPHIRE, Gear.CHESTPLATE, 12),
    LIMITLESS(Oad2Tier.ETERNIUM, Gear.LEGGINGS, 45),
    UNSHAKEN(Oad2Tier.EMPYRIUM, Gear.LEGGINGS, 12),
    QUICKFIRE(Oad2Tier.BLACK_OPAL, Gear.LEGGINGS, 12),
    BLACKSMITH(Oad2Tier.BLACK_OPAL, Gear.LEGGINGS, 12),
    WEIGHTLESS(Oad2Tier.AETHERITE, Gear.LEGGINGS, 30),
    BURROWER(Oad2Tier.MYTHRIL, Gear.LEGGINGS, 12),
    SIPHON(Oad2Tier.PINK_SAPPHIRE, Gear.LEGGINGS, 12),
    RAVENOUS(Oad2Tier.MYTHRIL, Gear.BOOTS, 20),
    VOIDSTEP(Oad2Tier.BLACK_OPAL, Gear.BOOTS, 12),
    MOLTEN_STRIDE(Oad2Tier.EMPYRIUM, Gear.BOOTS, 30),
    SOFT_LANDING(Oad2Tier.AETHERITE, Gear.BOOTS, 8),
    EVERSTRIDE(Oad2Tier.ETERNIUM, Gear.BOOTS, 30),
    SALVAGE(Oad2Tier.PINK_SAPPHIRE, Gear.BOOTS, 20),
    COMBAT(Gear.WEAPONS, ResearchSection.WORKMANSHIP, costs(8, 12),
            new Effect("combat_damage", 0.5F, false), new Effect("combat_reach", 0.2F, false, 3.0)),
    EXCAVATION(Gear.DIGGING, ResearchSection.WORKMANSHIP, costs(8, 12),
            new Effect("excavation_efficiency", 1, false), new Effect("excavation_reach", 0.2F, false, 4.5)),
    DAMAGE_REDUCTION(Gear.ARMOR, ResearchSection.RESILIENCE, costs(8, 12), new Effect("damage_reduction", 1, true)),
    TOUGHNESS(Gear.ARMOR, ResearchSection.RESILIENCE, costs(20), new Effect("toughness", 1, false)),
    CROP_HARVEST(Gear.HOE, ResearchSection.GATHERING, costs(8, 12), new Effect("crop_growth", 8, true), new Effect("experience", 4, true)),
    BONUS_ORE(Gear.GATHERING, ResearchSection.GATHERING, costs(8, 12), new Effect("bonus_ore", 3, true));

    public static final Codec<ResearchUpgrade> CODEC = StringRepresentable.fromEnum(ResearchUpgrade::values);

    /** The gear an upgrade works through, shown as icons on its research row. */
    public enum Gear {
        NONE, WEAPONS, ARSENAL, SPEAR, BOW, RANGED, PICKAXE, PICKAXE_CARRIED, PICKAXE_OR_SHOVEL, DIGGING, GATHERING, AXE, HOE, ARMOR, HELMET, CHESTPLATE, LEGGINGS, BOOTS;

        public List<Item> items(Oad2Tier tier) {
            Map<Oad2ToolType, Item> tools = Oad2Items.TOOLS.get(tier);
            Map<ArmorType, Item> armor = Oad2Items.ARMOR.get(tier);
            return switch (this) {
                case NONE -> List.of();
                case WEAPONS -> List.of(tools.get(Oad2ToolType.SWORD), tools.get(Oad2ToolType.AXE), tools.get(Oad2ToolType.SPEAR));
                case ARSENAL -> List.of(tools.get(Oad2ToolType.SWORD), tools.get(Oad2ToolType.AXE), tools.get(Oad2ToolType.SPEAR), Items.BOW);
                case SPEAR -> List.of(tools.get(Oad2ToolType.SPEAR));
                case BOW -> List.of(Items.BOW);
                case RANGED -> List.of(Items.BOW, Items.CROSSBOW);
                case PICKAXE, PICKAXE_CARRIED -> List.of(tools.get(Oad2ToolType.PICKAXE));
                case PICKAXE_OR_SHOVEL -> List.of(tools.get(Oad2ToolType.PICKAXE), tools.get(Oad2ToolType.SHOVEL));
                case DIGGING -> List.of(tools.get(Oad2ToolType.PICKAXE), tools.get(Oad2ToolType.AXE), tools.get(Oad2ToolType.SHOVEL));
                case GATHERING -> List.of(tools.get(Oad2ToolType.PICKAXE), tools.get(Oad2ToolType.AXE));
                case AXE -> List.of(tools.get(Oad2ToolType.AXE));
                case HOE -> List.of(tools.get(Oad2ToolType.HOE));
                case ARMOR -> List.of(armor.get(ArmorType.HELMET), armor.get(ArmorType.CHESTPLATE), armor.get(ArmorType.LEGGINGS), armor.get(ArmorType.BOOTS));
                case HELMET -> List.of(armor.get(ArmorType.HELMET));
                case CHESTPLATE -> List.of(armor.get(ArmorType.CHESTPLATE));
                case LEGGINGS -> List.of(armor.get(ArmorType.LEGGINGS));
                case BOOTS -> List.of(armor.get(ArmorType.BOOTS));
            };
        }

        /** Bows and crossbows have no tiers, so any one counts. */
        public boolean tiered() {
            return this != BOW && this != RANGED;
        }

        /** Whether this item is this gear, at this tier or higher. */
        public boolean matches(ItemStack stack, Oad2Tier tier) {
            if (!tiered() || this == ARSENAL && stack.is(Items.BOW)) {
                return stack.is(Items.BOW) || this == RANGED && stack.is(Items.CROSSBOW);
            }
            Oad2Tier own = Oad2Items.TIERS.get(stack.getItem());
            if (own == null || own.ordinal() < tier.ordinal()) {
                return false;
            }
            return switch (this) {
                case NONE -> false;
                case BOW, RANGED -> false;
                case WEAPONS, ARSENAL -> stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SPEARS);
                case SPEAR -> stack.is(ItemTags.SPEARS);
                case PICKAXE, PICKAXE_CARRIED -> stack.is(ItemTags.PICKAXES);
                case PICKAXE_OR_SHOVEL -> stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS);
                case DIGGING -> stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS);
                case GATHERING -> stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES);
                case AXE -> stack.is(ItemTags.AXES);
                case HOE -> stack.is(ItemTags.HOES);
                case ARMOR -> Oad2Bonuses.slotFor(stack).isArmor();
                case HELMET -> Oad2Bonuses.slotFor(stack) == EquipmentSlot.HEAD;
                case CHESTPLATE -> Oad2Bonuses.slotFor(stack) == EquipmentSlot.CHEST;
                case LEGGINGS -> Oad2Bonuses.slotFor(stack) == EquipmentSlot.LEGS;
                case BOOTS -> Oad2Bonuses.slotFor(stack) == EquipmentSlot.FEET;
            };
        }

        /** "Pickaxe", "Sword, Axe or Spear" and so on, after a tier's name. */
        public Component displayName() {
            return Component.translatable("research.oad2.gear." + name().toLowerCase(Locale.ROOT));
        }
    }

    /**
     * One stat an upgrade raises. Each completed level, across every tier so far, adds one step, which the config can change from its default.
     * A base makes the pane show the total, not the bonus.
     */
    public record Effect(String id, float defaultStep, boolean percent, double base) {

        Effect(String id, float defaultStep, boolean percent) {
            this(id, defaultStep, percent, 0);
        }

        public float step() {
            return Oad2Config.step(this);
        }

        /** The stat after this many levels, boosted by the Singularity multiplier. */
        public double total(int levels, double multiplier) {
            return base + step() * levels * multiplier;
        }

        public Component displayName() {
            return Component.translatable("research.oad2.effect." + id);
        }

        /** The name on item tooltips and the Stats tab, where "per piece" is implied. */
        public Component statName() {
            String key = "tooltip.oad2.effect." + id;
            return Language.getInstance().has(key) ? Component.translatable(key) : displayName();
        }
    }

    public Optional<Component> details() {
        String key = "research.oad2.details." + id;
        return Language.getInstance().has(key) ? Optional.of(Component.translatable(key)) : Optional.empty();
    }

    /** Set for upgrades unique to one tier. Generic upgrades appear on every tier's pane. */
    private final Oad2Tier onlyAt;
    private final Gear gear;
    private final ResearchSection section;
    private final String id;
    /** Each level's price in the previous material, before the config. */
    private final List<Integer> defaultCosts;
    private final List<Effect> effects;

    /** Generic upgrades have a level per price. */
    ResearchUpgrade(Gear gear, ResearchSection section, int[] costs, Effect... effects) {
        this(null, gear, section, costs, effects);
    }

    /** Signature uniques have a single level. */
    ResearchUpgrade(Oad2Tier onlyAt, Gear gear, int cost) {
        this(onlyAt, gear, ResearchSection.SIGNATURE, costs(cost));
    }

    ResearchUpgrade(Oad2Tier onlyAt, Gear gear, ResearchSection section, int[] costs, Effect... effects) {
        this.onlyAt = onlyAt;
        this.gear = gear;
        this.section = section;
        this.id = name().toLowerCase(Locale.ROOT);
        this.defaultCosts = Arrays.stream(costs).boxed().toList();
        this.effects = List.of(effects);
    }

    private static int[] costs(int... costs) {
        return costs;
    }

    /** Disabled upgrades apply nowhere, so they leave the table, its mastery and every list of upgrades. */
    public boolean appliesTo(Oad2Tier tier) {
        return enabled() && (onlyAt == null || onlyAt == tier);
    }

    public boolean enabled() {
        return Oad2Config.enabled(this);
    }

    /** The two Signatures an undiscovered ore's tab previews on hover. */
    public static final Map<Oad2Tier, List<ResearchUpgrade>> TEASERS = Map.of(
            Oad2Tier.PINK_SAPPHIRE, List.of(FORESIGHT, PROSPECTOR),
            Oad2Tier.BLACK_OPAL, List.of(DEEPDELVE, QUICKFIRE),
            Oad2Tier.MYTHRIL, List.of(SYMBIOSIS, KINSHIP),
            Oad2Tier.AETHERITE, List.of(SKYBORNE, FLETCHER),
            Oad2Tier.EMPYRIUM, List.of(EVERLIT, MOLTEN_STRIDE),
            Oad2Tier.ETERNIUM, List.of(WORLDBREAKER, LIMITLESS));

    /** Every upgrade, Signatures ordered from the earliest tier to the latest. */
    public static List<ResearchUpgrade> byTier() {
        return Arrays.stream(values()).sorted(Comparator.comparingInt(upgrade -> upgrade.onlyAt().map(Oad2Tier::ordinal).orElse(-1))).toList();
    }

    public Optional<Oad2Tier> onlyAt() {
        return Optional.ofNullable(onlyAt);
    }

    public Gear gear() {
        return gear;
    }

    /** For unique upgrades: whether this player has it and carries its gear at its tier or higher. */
    public boolean isActive(Player player) {
        if (onlyAt == null || !Services.PLATFORM.getResearch(player).has(this, onlyAt)) {
            return false;
        }
        return switch (gear) {
            case HELMET -> meetsGear(player.getItemBySlot(EquipmentSlot.HEAD));
            case CHESTPLATE -> meetsGear(player.getItemBySlot(EquipmentSlot.CHEST));
            case LEGGINGS -> meetsGear(player.getItemBySlot(EquipmentSlot.LEGS));
            case BOOTS -> meetsGear(player.getItemBySlot(EquipmentSlot.FEET));
            case PICKAXE_CARRIED -> player.getInventory().contains(this::meetsGear);
            case WEAPONS, ARSENAL, SPEAR, PICKAXE, PICKAXE_OR_SHOVEL, AXE, HOE -> meetsGear(player.getMainHandItem());
            default -> true;
        };
    }

    /** Researched and working through this tool, which Symbiosis can point away from the held one. */
    public boolean isActive(Player player, ItemStack tool) {
        return onlyAt != null && Services.PLATFORM.getResearch(player).has(this, onlyAt) && meetsGear(tool);
    }

    /** For unique upgrades: whether this item is gear the upgrade works through, at its tier or higher. */
    public boolean meetsGear(ItemStack stack) {
        return onlyAt != null && gear.matches(stack, onlyAt);
    }

    /** Whether the player carries or wears this upgrade's gear at this tier or higher, which unlocks researching it. */
    public boolean hasGear(Player player, Oad2Tier tier) {
        if (gear == Gear.NONE) {
            return true;
        }
        for (ItemStack stack : player.getInventory()) {
            if (gear.matches(stack, tier)) {
                return true;
            }
        }
        return false;
    }

    /** Words like "twice" only fit the shipped numbers, so a tuned upgrade switches to a ".tuned" line that names its config's numbers. */
    public Component description() {
        return text("research.oad2.description." + id);
    }

    /** A shorter line for the teaser tab's sneak peek, where one is written. */
    public Component teaser() {
        String key = "research.oad2.teaser." + id;
        String suffix = Oad2Config.descriptionArgs(this).isPresent() ? ".tuned" : "";
        return Language.getInstance().has(key + suffix) ? text(key) : description();
    }

    private Component text(String key) {
        return Oad2Config.descriptionArgs(this).map(args -> Component.translatable(key + ".tuned", args)).orElseGet(() -> Component.translatable(key));
    }

    public ResearchSection section() {
        return section;
    }

    public List<Integer> defaultCosts() {
        return defaultCosts;
    }

    public int maxLevel() {
        return Oad2Config.prices(this).size();
    }

    public int cost(int nextLevel) {
        return Oad2Config.prices(this).get(nextLevel - 1);
    }

    /** Own gems for this level, by its price: by default 1 up to 4, 2 up to 12, 4 up to 30, else 6. */
    public int gemCost(int level) {
        int cost = cost(level);
        List<? extends Integer> steps = Oad2Config.OWN_GEM_PRICE_STEPS.get();
        List<? extends Integer> gems = Oad2Config.OWN_GEM_COSTS.get();
        int step = 0;
        while (step < steps.size() && cost > steps.get(step)) {
            step++;
        }
        return gems.get(Math.min(step, gems.size() - 1));
    }

    public List<Effect> effects() {
        return effects;
    }

    public Component displayName() {
        return Component.translatable("research.oad2.upgrade." + id);
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
