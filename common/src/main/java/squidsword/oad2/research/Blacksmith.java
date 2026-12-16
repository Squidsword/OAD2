package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Black Opal's Signature upgrade, worn with Black Opal leggings or better: repairing with materials at an anvil keeps the item's work cost. */
public final class Blacksmith {

    public static boolean keepsWorkCost(Player player) {
        return ResearchUpgrade.BLACKSMITH.isActive(player);
    }
}
