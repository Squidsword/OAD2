package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;
import squidsword.oad2.config.Oad2Config;

/** Empyrium's Signature upgrade, worn with an Empyrium chestplate or better: you can sprint until your hunger bar is down to one drumstick. */
public final class MoltenCore {


    public static boolean sprints(Player player) {
        return player.getFoodData().getFoodLevel() > Oad2Config.MOLTEN_CORE_SPRINT_LEVEL.get() && ResearchUpgrade.MOLTEN_CORE.isActive(player);
    }
}
