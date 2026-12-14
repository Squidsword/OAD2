package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Mythril's Signature upgrade, worn with Mythril leggings or better: crawling through 1x1 gaps is as fast as walking. */
public final class Burrower {

    public static final double SPEED = 1.0;

    /** Crawling moves at the sneaking speed, so Burrower raises it while crawling but not while crouching. */
    public static double speed(Player player, double speed) {
        return player.isVisuallyCrawling() && ResearchUpgrade.BURROWER.isActive(player) ? SPEED : speed;
    }
}
