package squidsword.oad2.research;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Aetherite's Signature upgrade, worn with an Aetherite helmet or better: creepers that explode near the wearer don't break blocks. */
public final class Pacify {

    public static final double RADIUS = 16;

    public static boolean spares(ServerLevel level, @Nullable Entity source, Vec3 center) {
        return source instanceof Creeper && level.players().stream()
                .anyMatch(player -> player.distanceToSqr(center) <= RADIUS * RADIUS && ResearchUpgrade.PACIFY.isActive(player));
    }
}
