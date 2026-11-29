package squidsword.oad2.research;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;

import java.util.Optional;

/** Aetherite's Signature upgrade: an anvil combines an Elytra into an Aetherite chestplate or better, which then glides and shows wings. A grindstone splits it back out. */
public final class Skyborne {

    public static final int ANVIL_COST = 5;

    /** The winged chestplate, or empty if these inputs don't combine. */
    public static ItemStack combine(Player player, ItemStack chestplate, ItemStack addition) {
        if (!addition.is(Items.ELYTRA) || chestplate.has(DataComponents.GLIDER) || !ResearchUpgrade.SKYBORNE.meetsGear(chestplate)
                || !Services.PLATFORM.getResearch(player).has(ResearchUpgrade.SKYBORNE, Oad2Tier.AETHERITE)) {
            return ItemStack.EMPTY;
        }
        ItemStack result = chestplate.copy();
        wing(result);
        return result;
    }

    /** The chestplate without its Elytra, or empty unless a winged OAD2 chestplate sits alone in the grindstone. */
    public static ItemStack split(ItemStack input, ItemStack additional) {
        ItemStack chestplate = input.isEmpty() ? additional : input;
        if (!input.isEmpty() && !additional.isEmpty() || !isWinged(chestplate)) {
            return ItemStack.EMPTY;
        }
        ItemStack result = chestplate.copy();
        result.remove(DataComponents.GLIDER);
        result.set(DataComponents.EQUIPPABLE, result.getPrototype().get(DataComponents.EQUIPPABLE));
        return result;
    }

    /** Points a winged chestplate at its own tier's wings, after smithing carried over the old tier's. */
    public static void rewing(ItemStack chestplate) {
        if (isWinged(chestplate)) {
            wing(chestplate);
        }
    }

    private static boolean isWinged(ItemStack chestplate) {
        return chestplate.has(DataComponents.GLIDER) && Oad2Items.TIERS.containsKey(chestplate.getItem());
    }

    private static void wing(ItemStack chestplate) {
        Equippable e = chestplate.getPrototype().get(DataComponents.EQUIPPABLE);
        String asset = Oad2Items.TIERS.get(chestplate.getItem()).id() + "_winged";
        chestplate.set(DataComponents.EQUIPPABLE, new Equippable(e.slot(), e.equipSound(), Optional.of(ResourceKey.create(EquipmentAssets.ROOT_ID, Constants.id(asset))),
                e.cameraOverlay(), e.allowedEntities(), e.dispensable(), e.swappable(), e.damageOnHurt(), e.equipOnInteract(), e.canBeSheared(), e.shearingSound()));
        chestplate.set(DataComponents.GLIDER, Unit.INSTANCE);
    }
}
