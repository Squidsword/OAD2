package squidsword.oad2.research;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.gameevent.GameEvent;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;

/** Aetherite's Signature upgrade: an anvil combines an Elytra into an Aetherite chestplate or better, which then glides and shows wings. A grindstone splits it back out. */
public final class Skyborne {

    public static final int ANVIL_COST = 5;
    private static final String WINGED = "oad2:winged";

    /** The winged chestplate, or empty if these inputs don't combine. */
    public static ItemStack combine(Player player, ItemStack chestplate, ItemStack addition) {
        if (!addition.is(Items.ELYTRA) || isWinged(chestplate) || !ResearchUpgrade.SKYBORNE.meetsGear(chestplate)
                || !Services.PLATFORM.getResearch(player).has(ResearchUpgrade.SKYBORNE, Oad2Tier.AETHERITE)) {
            return ItemStack.EMPTY;
        }
        ItemStack result = chestplate.copy();
        CustomData.update(DataComponents.CUSTOM_DATA, result, tag -> tag.putBoolean(WINGED, true));
        return result;
    }

    /** The chestplate without its Elytra, or empty unless a winged OAD2 chestplate sits alone in the grindstone. */
    public static ItemStack split(ItemStack input, ItemStack additional) {
        ItemStack chestplate = input.isEmpty() ? additional : input;
        if (!input.isEmpty() && !additional.isEmpty() || !isWinged(chestplate)) {
            return ItemStack.EMPTY;
        }
        ItemStack result = chestplate.copy();
        CustomData.update(DataComponents.CUSTOM_DATA, result, tag -> tag.remove(WINGED));
        return result;
    }

    public static boolean isWinged(ItemStack chestplate) {
        return Oad2Items.TIERS.containsKey(chestplate.getItem())
                && chestplate.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean(WINGED);
    }

    /** Glides like an Elytra, until one point of durability is left. */
    public static boolean canGlide(ItemStack chestplate) {
        return isWinged(chestplate) && chestplate.getDamageValue() < chestplate.getMaxDamage() - 1;
    }

    /** Vanilla's Elytra wear: a point of durability each second of flight. */
    public static boolean flightTick(ItemStack chestplate, LivingEntity entity, int flightTicks) {
        if (!entity.level().isClientSide()) {
            int next = flightTicks + 1;
            if (next % 10 == 0) {
                if (next % 20 == 0) {
                    chestplate.hurtAndBreak(1, entity, EquipmentSlot.CHEST);
                }
                entity.gameEvent(GameEvent.ELYTRA_GLIDE);
            }
        }
        return true;
    }
}
