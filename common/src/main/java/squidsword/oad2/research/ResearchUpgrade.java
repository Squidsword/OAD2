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
import net.minecraft.world.item.equipment.ArmorType;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.Oad2ToolType;
import squidsword.oad2.bonus.NetheriteInfusion;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public enum ResearchUpgrade implements StringRepresentable {
    COMBAT(Gear.WEAPONS, ResearchSection.TOOLMAKING, "combat", 2, 12,
            new Effect("combat_damage", 0.5F, false), new Effect("combat_reach", 0.2F, false, 3.0)),
    EXCAVATION(Gear.DIGGING, ResearchSection.TOOLMAKING, "excavation", 2, 12,
            new Effect("excavation_efficiency", 1, false), new Effect("excavation_reach", 0.2F, false, 4.5)),
    RAVENOUS(Oad2Tier.MYTHRIL, Gear.BOOTS, "ravenous", 1, 24),
    TORCHBEARER(Oad2Tier.PINK_SAPPHIRE, Gear.PICKAXE, "torchbearer", 1, 12),
    DEEPDELVE(Oad2Tier.BLACK_OPAL, Gear.PICKAXE, "deepdelve", 1, 24),
    MOLTEN_EDGE(Oad2Tier.EMPYRIUM, Gear.WEAPONS, "molten_edge", 1, 16),
    EVERLIT(Oad2Tier.EMPYRIUM, Gear.PICKAXE_CARRIED, "everlit", 1, 24),
    FORESIGHT(Oad2Tier.PINK_SAPPHIRE, Gear.HELMET, "foresight", 1, 24),
    LIMITLESS(Oad2Tier.ETERNIUM, Gear.LEGGINGS, "limitless", 1, 48),
    FLETCHER(Oad2Tier.AETHERITE, Gear.HOLSTER, "fletcher", 1, 24),
    MARKSMAN(Oad2Tier.AETHERITE, Gear.HOLSTER, "marksman", 1, 24),
    DAMAGE_REDUCTION(Gear.ARMOR, ResearchSection.RESILIENCE, "damage_reduction", 2, 12, new Effect("damage_reduction", 1, true)),
    TOUGHNESS(Gear.ARMOR, ResearchSection.RESILIENCE, "toughness", 1, 24, new Effect("toughness", 1, false)),
    VOIDSTEP(Oad2Tier.BLACK_OPAL, Gear.BOOTS, "voidstep", 1, 12),
    SLEEPLESS(Oad2Tier.BLACK_OPAL, Gear.HELMET, "sleepless", 1, 24),
    BARBED(Oad2Tier.BLACK_OPAL, Gear.CHESTPLATE, "barbed", 1, 16),
    KINSHIP(Oad2Tier.MYTHRIL, Gear.CHESTPLATE, "kinship", 1, 16),
    SKYWARD(Oad2Tier.AETHERITE, Gear.HELMET, "skyward", 1, 16),
    UNDYING(Oad2Tier.ETERNIUM, Gear.CHESTPLATE, "undying", 1, 32),
    MOLTEN_STRIDE(Oad2Tier.EMPYRIUM, Gear.BOOTS, "molten_stride", 1, 32),
    UNSHAKEN(Oad2Tier.EMPYRIUM, Gear.LEGGINGS, "unshaken", 1, 16),
    QUICKFIRE(Oad2Tier.BLACK_OPAL, Gear.LEGGINGS, "quickfire", 1, 12),
    BOUNTIFUL(Oad2Tier.PINK_SAPPHIRE, Gear.HOE, "bountiful", 1, 12),
    WELLSPRING(Oad2Tier.MYTHRIL, Gear.HOE, "wellspring", 1, 24),
    EVERBURN(Oad2Tier.EMPYRIUM, Gear.HELMET, "everburn", 1, 12),
    SOFT_LANDING(Oad2Tier.AETHERITE, Gear.BOOTS, "soft_landing", 1, 12),
    SKYBORNE(Oad2Tier.AETHERITE, Gear.CHESTPLATE, "skyborne", 1, 48),
    WEIGHTLESS(Oad2Tier.AETHERITE, Gear.LEGGINGS, "weightless", 1, 32),
    HERDER(Oad2Tier.MYTHRIL, Gear.HELMET, "herder", 1, 16),
    PRISMATIC_MENDING(Oad2Tier.ETERNIUM, Gear.HELMET, "prismatic_mending", 1, 24),
    EVERSTRIDE(Oad2Tier.ETERNIUM, Gear.BOOTS, "everstride", 1, 48),
    HORSEMANSHIP(Oad2Tier.MYTHRIL, Gear.LEGGINGS, "horsemanship", 1, 12),
    MOLTEN_CORE(Oad2Tier.EMPYRIUM, Gear.CHESTPLATE, "molten_core", 1, 24),
    GOURMAND(Oad2Tier.PINK_SAPPHIRE, Gear.CHESTPLATE, "gourmand", 1, 12),
    SIPHON(Oad2Tier.PINK_SAPPHIRE, Gear.LEGGINGS, "siphon", 1, 16),
    AFTERGLOW(Oad2Tier.PINK_SAPPHIRE, Gear.BOOTS, "afterglow", 1, 16),
    CROP_HARVEST(Gear.HOE, ResearchSection.ECONOMY, "crop_harvest", 2, 6, new Effect("crop_growth", 8, true)),
    BONUS_ORE(Gear.GATHERING, ResearchSection.ECONOMY, "bonus_ore", 2, 12, new Effect("bonus_ore", 6, true));

    public static final Codec<ResearchUpgrade> CODEC = StringRepresentable.fromEnum(ResearchUpgrade::values);

    /** The gear an upgrade works through, shown as icons on its research row. */
    public enum Gear {
        NONE, WEAPONS, HOLSTER, PICKAXE, PICKAXE_CARRIED, DIGGING, GATHERING, HOE, ARMOR, HELMET, CHESTPLATE, LEGGINGS, BOOTS;

        public List<Item> items(Oad2Tier tier) {
            Map<Oad2ToolType, Item> tools = Oad2Items.TOOLS.get(tier);
            Map<ArmorType, Item> armor = Oad2Items.ARMOR.get(tier);
            return switch (this) {
                case NONE -> List.of();
                case WEAPONS, HOLSTER -> List.of(tools.get(Oad2ToolType.SWORD), tools.get(Oad2ToolType.AXE), tools.get(Oad2ToolType.SPEAR));
                case PICKAXE, PICKAXE_CARRIED -> List.of(tools.get(Oad2ToolType.PICKAXE));
                case DIGGING -> List.of(tools.get(Oad2ToolType.PICKAXE), tools.get(Oad2ToolType.AXE), tools.get(Oad2ToolType.SHOVEL));
                case GATHERING -> List.of(tools.get(Oad2ToolType.PICKAXE), tools.get(Oad2ToolType.AXE));
                case HOE -> List.of(tools.get(Oad2ToolType.HOE));
                case ARMOR -> List.of(armor.get(ArmorType.HELMET), armor.get(ArmorType.CHESTPLATE), armor.get(ArmorType.LEGGINGS), armor.get(ArmorType.BOOTS));
                case HELMET -> List.of(armor.get(ArmorType.HELMET));
                case CHESTPLATE -> List.of(armor.get(ArmorType.CHESTPLATE));
                case LEGGINGS -> List.of(armor.get(ArmorType.LEGGINGS));
                case BOOTS -> List.of(armor.get(ArmorType.BOOTS));
            };
        }
    }

    /** One stat an upgrade raises. Each completed level, across every tier so far, adds one step. A base makes the pane show the total, not the bonus. */
    public record Effect(String id, float step, boolean percent, double base) {

        Effect(String id, float step, boolean percent) {
            this(id, step, percent, 0);
        }

        /** The stat after this many levels, boosted by the Singularity multiplier. */
        public double total(int levels, double multiplier) {
            return base + step * levels * multiplier;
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
    private final int maxLevel;
    private final int baseCost;
    private final List<Effect> effects;

    ResearchUpgrade(Gear gear, ResearchSection section, String id, int maxLevel, int baseCost, Effect... effects) {
        this(null, gear, section, id, maxLevel, baseCost, effects);
    }

    ResearchUpgrade(Oad2Tier onlyAt, Gear gear, String id, int maxLevel, int baseCost) {
        this(onlyAt, gear, ResearchSection.SIGNATURE, id, maxLevel, baseCost);
    }

    ResearchUpgrade(Oad2Tier onlyAt, Gear gear, ResearchSection section, String id, int maxLevel, int baseCost, Effect... effects) {
        this.onlyAt = onlyAt;
        this.gear = gear;
        this.section = section;
        this.id = id;
        this.maxLevel = maxLevel;
        this.baseCost = baseCost;
        this.effects = List.of(effects);
    }

    public boolean appliesTo(Oad2Tier tier) {
        return onlyAt == null || onlyAt == tier;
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
            case HOLSTER, PICKAXE_CARRIED -> player.getInventory().contains(this::meetsGear);
            case WEAPONS, PICKAXE, HOE -> meetsGear(player.getMainHandItem());
            default -> true;
        };
    }

    /** For unique upgrades: whether this item is gear the upgrade works through, at its tier or higher. */
    public boolean meetsGear(ItemStack stack) {
        Oad2Tier tier = Oad2Items.TIERS.get(stack.getItem());
        if (onlyAt == null || tier == null || tier.ordinal() < onlyAt.ordinal()) {
            return false;
        }
        return switch (gear) {
            case HELMET -> NetheriteInfusion.slotFor(stack) == EquipmentSlot.HEAD;
            case CHESTPLATE -> NetheriteInfusion.slotFor(stack) == EquipmentSlot.CHEST;
            case LEGGINGS -> NetheriteInfusion.slotFor(stack) == EquipmentSlot.LEGS;
            case BOOTS -> NetheriteInfusion.slotFor(stack) == EquipmentSlot.FEET;
            case WEAPONS, HOLSTER -> stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SPEARS);
            case PICKAXE, PICKAXE_CARRIED -> stack.is(ItemTags.PICKAXES);
            case HOE -> stack.is(ItemTags.HOES);
            default -> false;
        };
    }

    public Component description() {
        return Component.translatable("research.oad2.description." + id);
    }

    public ResearchSection section() {
        return section;
    }

    public int maxLevel() {
        return maxLevel;
    }

    public int cost(int nextLevel) {
        return baseCost * nextLevel;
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
