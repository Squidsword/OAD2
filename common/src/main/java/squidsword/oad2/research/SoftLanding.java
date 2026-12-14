package squidsword.oad2.research;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Aetherite's Signature upgrade, worn as Aetherite boots or better: you and your mounts no longer trample farmland. */
public final class SoftLanding {

    public static boolean protects(Entity entity) {
        return entity instanceof Player player ? ResearchUpgrade.SOFT_LANDING.isActive(player) : entity.hasPassenger(SoftLanding::protects);
    }
}
