package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Empyrium's Signature upgrade, worn with an Empyrium chestplate or better: you can sprint until your hunger bar is down to one drumstick. */
public final class MoltenCore {

    /** Sprinting needs more food than this. Vanilla's threshold is 6. */
    public static final int SPRINT_LEVEL = 2;

    public static boolean sprints(Player player) {
        return player.getFoodData().getFoodLevel() > SPRINT_LEVEL && ResearchUpgrade.MOLTEN_CORE.isActive(player);
    }
}
