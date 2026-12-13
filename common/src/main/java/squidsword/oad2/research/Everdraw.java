package squidsword.oad2.research;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/** Eternium's Signature upgrade, with an Eternium sword, axe or spear or better in the inventory: Infinity and Mending combine on a bow at an anvil. */
public final class Everdraw {

    public static boolean combines(Player player, ItemStack bow, Holder<Enchantment> enchantment, Holder<Enchantment> other) {
        if (!bow.is(Items.BOW) || !ResearchUpgrade.EVERDRAW.isActive(player)) {
            return false;
        }
        return enchantment.is(Enchantments.INFINITY) && other.is(Enchantments.MENDING) || enchantment.is(Enchantments.MENDING) && other.is(Enchantments.INFINITY);
    }
}
