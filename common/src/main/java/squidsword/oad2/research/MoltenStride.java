package squidsword.oad2.research;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/** Empyrium's Resilience upgrade, worn with Empyrium boots or better: Depth Strider works in lava the same way it does in water. */
public final class MoltenStride {

    private static final double LAVA_DRAG = 0.5;
    private static final double LAND_DRAG = 0.54600006;

    /** Vanilla's water formula: the boots' Depth Strider efficiency, halved off the ground. */
    public static float efficiency(LivingEntity entity) {
        if (!(entity instanceof Player player) || !ResearchUpgrade.MOLTEN_STRIDE.isActive(player)) {
            return 0;
        }
        float efficiency = (float) entity.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY);
        return entity.onGround() ? efficiency : efficiency / 2;
    }

    public static float speed(LivingEntity entity, float speed) {
        return speed + (entity.getSpeed() - speed) * efficiency(entity);
    }

    public static double drag(LivingEntity entity) {
        return LAVA_DRAG + (LAND_DRAG - LAVA_DRAG) * efficiency(entity);
    }
}
