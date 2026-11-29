package squidsword.oad2.research;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import squidsword.oad2.Constants;

/** The "Retired" advancement, earned by maxing every research upgrade. */
public final class Retired {

    public static void check(Player player, ResearchData research) {
        if (player instanceof ServerPlayer serverPlayer && research.isFullyResearched()) {
            AdvancementHolder retired = serverPlayer.level().getServer().getAdvancements().get(Constants.id("retired"));
            if (retired != null) {
                serverPlayer.getAdvancements().award(retired, "maxed");
            }
        }
    }
}
