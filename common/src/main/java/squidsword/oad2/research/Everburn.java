package squidsword.oad2.research;

/**
 * Pink Sapphire's Signature upgrade, worn with a Pink Sapphire chestplate or better: fuel you place in a furnace burns 40% longer.
 * Like Quickfire, the furnace remembers whether its fuel was last placed by a researched player.
 */
public final class Everburn {

    public static final float DURATION = 1.4F;

    public static int burnTime(int ticks) {
        return Math.round(ticks * DURATION);
    }
}
