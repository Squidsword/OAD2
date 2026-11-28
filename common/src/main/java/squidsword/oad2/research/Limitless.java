package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Eternium's Toolmaking upgrade: anvil work on Eternium gear is no longer capped at 40 levels. */
public final class Limitless {

    public static boolean uncapped(Player player, ItemStack input) {
        return ResearchUpgrade.LIMITLESS.isActive(player) && ResearchUpgrade.LIMITLESS.meetsGear(input);
    }
}
