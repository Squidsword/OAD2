package squidsword.oad2.research;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Mythril's Resilience upgrade, worn with a Mythril chestplate or better: befriending animals is twice as likely. */
public final class Kinship {

    /**
     * Vanilla tames when {@code nextInt(n) == 0}. Counting a roll of 1 as 0 as well doubles that chance, whatever n is.
     */
    public static int doubleOdds(int roll, Entity tamer) {
        return roll == 1 && active(tamer) ? 0 : roll;
    }

    /** Horses tame when {@code nextInt(maxTemper) < temper}, so halving the roll doubles the chance. */
    public static int halveRoll(int roll, Entity tamer) {
        return active(tamer) ? roll / 2 : roll;
    }

    private static boolean active(Entity tamer) {
        return tamer instanceof Player player && ResearchUpgrade.KINSHIP.isActive(player);
    }
}
