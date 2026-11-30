package squidsword.oad2.research;

/**
 * Empyrium's Signature upgrade, worn with an Empyrium helmet or better: fuel you place in a furnace burns 50% longer.
 * Like Quickfire, the furnace remembers whether its fuel was last placed by a researched player.
 */
public final class Everburn {

    public static final float DURATION = 1.5F;

    public static int burnTime(int ticks) {
        return Math.round(ticks * DURATION);
    }
}
