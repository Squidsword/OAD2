package squidsword.oad2.bonus;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.jspecify.annotations.Nullable;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.platform.Services;
import squidsword.oad2.research.Everstride;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.research.ResearchUpgrade;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Applies item bonuses (Netherite infusion) and player bonuses (research) as transient attribute modifiers on equip. */
public final class Oad2Bonuses {

    private static final List<Holder<Attribute>> ATTRIBUTES = List.of(
            Attributes.ARMOR_TOUGHNESS, Attributes.KNOCKBACK_RESISTANCE, Attributes.ATTACK_DAMAGE, Attributes.MINING_EFFICIENCY, Attributes.STEP_HEIGHT);
    private static final Identifier REACH_ID = Constants.id("research/reach");

    /** Research upgrades that grant an attribute, shown inside the item's vanilla attribute lines. */
    public static final Set<ResearchUpgrade> ATTRIBUTE_RESEARCH = Set.of(ResearchUpgrade.COMBAT, ResearchUpgrade.EXCAVATION, ResearchUpgrade.TOUGHNESS);

    public static void onEquipmentChange(LivingEntity entity, EquipmentSlot slot, ItemStack current) {
        apply(entity, slot, "netherite_infused", NetheriteInfusion.bonuses(current, slot));
        if (entity instanceof Player player) {
            apply(entity, slot, "research", researchBonuses(Services.PLATFORM.getResearch(player), current, slot));
        }
    }

    /** Re-applies every slot, for when research changes while gear stays put. */
    public static void refresh(Player player) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            onEquipmentChange(player, slot, player.getItemBySlot(slot));
        }
        refreshReach(player);
    }

    /** Reach research comes from the best sword or spear, or digging tool, carried anywhere in the inventory. */
    public static void refreshReach(Player player) {
        ResearchData research = Services.PLATFORM.getResearch(player);
        Oad2Tier sword = null;
        Oad2Tier digger = null;
        for (ItemStack stack : player.getInventory()) {
            Oad2Tier tier = Oad2Items.TIERS.get(stack.getItem());
            if (tier == null) {
                continue;
            }
            if ((stack.is(ItemTags.SWORDS) || stack.is(ItemTags.SPEARS)) && (sword == null || tier.ordinal() > sword.ordinal())) {
                sword = tier;
            }
            if ((stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.AXES)) && (digger == null || tier.ordinal() > digger.ordinal())) {
                digger = tier;
            }
        }
        setReach(player, Attributes.ENTITY_INTERACTION_RANGE, sword == null ? 0 : research.value(ResearchUpgrade.COMBAT, 1, sword));
        setReach(player, Attributes.BLOCK_INTERACTION_RANGE, digger == null ? 0 : research.value(ResearchUpgrade.EXCAVATION, 1, digger));
    }

    /** Spears aim with their own attack range instead of the attribute, so a held OAD2 spear takes the same reach bonus. */
    public static float spearReach(Entity entity) {
        if (!(entity instanceof Player player) || !player.getActiveItem().is(ItemTags.SPEARS) || !Oad2Items.TIERS.containsKey(player.getActiveItem().getItem())) {
            return 0;
        }
        AttributeModifier reach = player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE).getModifier(REACH_ID);
        return reach == null ? 0 : (float) reach.amount();
    }

    private static void setReach(Player player, Holder<Attribute> attribute, double amount) {
        AttributeInstance instance = player.getAttribute(attribute);
        AttributeModifier current = instance.getModifier(REACH_ID);
        if (current == null ? amount == 0 : current.amount() == amount) {
            return;
        }
        instance.removeModifier(REACH_ID);
        if (amount > 0) {
            instance.addTransientModifier(new AttributeModifier(REACH_ID, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    /** Every bonus the stack grants in its own slot, for folding into its attribute tooltip. */
    public static Map<Holder<Attribute>, Double> itemBonuses(@Nullable Player player, ItemStack stack) {
        EquipmentSlot slot = NetheriteInfusion.slotFor(stack);
        Map<Holder<Attribute>, Double> bonuses = new HashMap<>(NetheriteInfusion.bonuses(stack, slot));
        if (player != null) {
            researchBonuses(Services.PLATFORM.getResearch(player), stack, slot).forEach((attribute, amount) -> bonuses.merge(attribute, amount, Double::sum));
        }
        return bonuses;
    }

    public static boolean isArmorIn(ItemStack stack, EquipmentSlot slot) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot() == slot && slot.isArmor();
    }

    private static Map<Holder<Attribute>, Double> researchBonuses(ResearchData research, ItemStack stack, EquipmentSlot slot) {
        Map<Holder<Attribute>, Double> bonuses = new HashMap<>();
        Oad2Tier tier = Oad2Items.TIERS.get(stack.getItem());
        if (tier == null) {
            return bonuses;
        }
        if (slot == EquipmentSlot.MAINHAND) {
            if (stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SPEARS)) {
                bonuses.put(Attributes.ATTACK_DAMAGE, research.value(ResearchUpgrade.COMBAT, 0, tier));
            }
            if (stack.is(ItemTags.AXES) || stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS)) {
                bonuses.put(Attributes.MINING_EFFICIENCY, research.value(ResearchUpgrade.EXCAVATION, 0, tier));
            }
        } else if (isArmorIn(stack, slot)) {
            bonuses.put(Attributes.ARMOR_TOUGHNESS, research.value(ResearchUpgrade.TOUGHNESS, 0, tier));
            if (ResearchUpgrade.EVERSTRIDE.meetsGear(stack) && research.has(ResearchUpgrade.EVERSTRIDE, Oad2Tier.ETERNIUM)) {
                bonuses.put(Attributes.STEP_HEIGHT, Everstride.STEP_BONUS);
            }
        }
        bonuses.values().removeIf(amount -> amount == 0);
        return bonuses;
    }

    private static void apply(LivingEntity entity, EquipmentSlot slot, String source, Map<Holder<Attribute>, Double> bonuses) {
        Identifier id = Constants.id(source + "/" + slot.getSerializedName());
        for (Holder<Attribute> attribute : ATTRIBUTES) {
            AttributeInstance instance = entity.getAttribute(attribute);
            if (instance == null) {
                continue;
            }
            instance.removeModifier(id);
            Double amount = bonuses.get(attribute);
            if (amount != null) {
                instance.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
            }
        }
    }
}
