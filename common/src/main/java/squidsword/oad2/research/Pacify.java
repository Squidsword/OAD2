package squidsword.oad2.research;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import squidsword.oad2.config.Oad2Config;

/** Aetherite's Signature upgrade, worn with an Aetherite helmet or better: creepers that explode near the wearer don't break blocks. */
public final class Pacify {


    public static boolean spares(ServerLevel level, @Nullable Entity source, Vec3 center) {
        return source instanceof Creeper && level.players().stream()
                .anyMatch(player -> player.distanceToSqr(center) <= Oad2Config.PACIFY_RADIUS.get() * Oad2Config.PACIFY_RADIUS.get() && ResearchUpgrade.PACIFY.isActive(player));
    }
}
