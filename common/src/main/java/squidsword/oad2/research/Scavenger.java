package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Black Opal's Signature upgrade, worn with Black Opal leggings or better: you pick up items from twice as far. */
public final class Scavenger {

    public static final double REACH = 2.0;

    public static double reach(Player player) {
        return ResearchUpgrade.SCAVENGER.isActive(player) ? REACH : 1.0;
    }
}
