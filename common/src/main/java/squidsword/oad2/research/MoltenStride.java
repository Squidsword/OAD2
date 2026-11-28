package squidsword.oad2.research;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Empyrium's Resilience upgrade, worn with Empyrium boots or better: Depth Strider for lava. */
public final class MoltenStride {

    /** How far toward land movement lava gets, like Depth Strider II does in water. Halved off the ground, as in vanilla. */
    private static final float EFFICIENCY = 2 / 3F;
    private static final double LAVA_DRAG = 0.5;
    private static final double LAND_DRAG = 0.54600006;

    public static float efficiency(LivingEntity entity) {
        if (!(entity instanceof Player player) || !ResearchUpgrade.MOLTEN_STRIDE.isActive(player)) {
            return 0;
        }
        return entity.onGround() ? EFFICIENCY : EFFICIENCY / 2;
    }

    public static float speed(LivingEntity entity, float speed) {
        return speed + (entity.getSpeed() - speed) * efficiency(entity);
    }

    public static double drag(LivingEntity entity) {
        return LAVA_DRAG + (LAND_DRAG - LAVA_DRAG) * efficiency(entity);
    }
}
