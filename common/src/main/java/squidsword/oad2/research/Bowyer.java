package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Black Opal's Signature upgrade, on any bow or crossbow: string repairs them at an anvil. */
public final class Bowyer {

    public static boolean repairs(Player player, ItemStack weapon, ItemStack material) {
        return (weapon.is(Items.BOW) || weapon.is(Items.CROSSBOW)) && material.is(Items.STRING) && ResearchUpgrade.BOWYER.isActive(player);
    }
}
