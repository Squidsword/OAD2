package squidsword.oad2.research;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Black Opal's Signature upgrade, worn with a Black Opal helmet or better: phantoms never attack the wearer. */
public final class Sleepless {

    public static boolean ignored(LivingEntity entity) {
        return entity instanceof Player player && ResearchUpgrade.SLEEPLESS.isActive(player);
    }
}
