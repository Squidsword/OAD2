package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Mythril's Signature upgrade, held as a Mythril spear or better: lunging no longer consumes hunger. */
public final class SecondWind {

    public static boolean spares(Player player) {
        return ResearchUpgrade.SECOND_WIND.isActive(player);
    }
}
