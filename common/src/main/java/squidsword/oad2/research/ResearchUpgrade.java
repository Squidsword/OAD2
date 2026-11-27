package squidsword.oad2.research;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import squidsword.oad2.Oad2Tier;

import java.util.List;

public enum ResearchUpgrade implements StringRepresentable {
    COMBAT(ResearchSection.TOOLMAKING, "combat", 2, 12,
            new Effect("combat_damage", 0.5F, false), new Effect("combat_xp", 8, true)),
    EXCAVATION(ResearchSection.TOOLMAKING, "excavation", 2, 12,
            new Effect("excavation_efficiency", 1, false), new Effect("excavation_durability", 4, true)),
    DAMAGE_REDUCTION(ResearchSection.RESILIENCE, "damage_reduction", 2, 12, new Effect("damage_reduction", 0.5F, true)),
    TOUGHNESS(ResearchSection.RESILIENCE, "toughness", 1, 24, new Effect("toughness", 1, false)),
    UNSHAKEN(Oad2Tier.EMPYRIUM, ResearchSection.RESILIENCE, "unshaken", 1, 24),
    MOB_LOOT(ResearchSection.ECONOMY, "mob_loot", 2, 8, new Effect("mob_loot", 8, true)),
    CROP_HARVEST(ResearchSection.ECONOMY, "crop_harvest", 2, 6, new Effect("crop_harvest", 8, true)),
    BONUS_ORE(ResearchSection.ECONOMY, "bonus_ore", 2, 12, new Effect("bonus_ore", 6, true));

    public static final Codec<ResearchUpgrade> CODEC = StringRepresentable.fromEnum(ResearchUpgrade::values);

    /** One stat an upgrade raises. Each completed level, across every tier so far, adds one step. */
    public record Effect(String id, float step, boolean percent) {

        public Component displayName() {
            return Component.translatable("research.oad2.effect." + id);
        }
    }

    /** Set for upgrades unique to one tier. Generic upgrades appear on every tier's pane. */
    private final Oad2Tier onlyAt;
    private final ResearchSection section;
    private final String id;
    private final int maxLevel;
    private final int baseCost;
    private final List<Effect> effects;

    ResearchUpgrade(ResearchSection section, String id, int maxLevel, int baseCost, Effect... effects) {
        this(null, section, id, maxLevel, baseCost, effects);
    }

    ResearchUpgrade(Oad2Tier onlyAt, ResearchSection section, String id, int maxLevel, int baseCost, Effect... effects) {
        this.onlyAt = onlyAt;
        this.section = section;
        this.id = id;
        this.maxLevel = maxLevel;
        this.baseCost = baseCost;
        this.effects = List.of(effects);
    }

    public boolean appliesTo(Oad2Tier tier) {
        return onlyAt == null || onlyAt == tier;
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
