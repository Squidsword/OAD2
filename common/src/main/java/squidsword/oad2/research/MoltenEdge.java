package squidsword.oad2.research;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Empyrium's Toolmaking upgrade, with an Empyrium sword or axe or better in hand: burning enemies take more damage from your strikes. */
public final class MoltenEdge {

    public static final float DAMAGE_BONUS = 0.2F;

    public static float boost(LivingEntity target, DamageSource source, float damage) {
        if (target.isOnFire() && source.getDirectEntity() instanceof Player attacker && ResearchUpgrade.MOLTEN_EDGE.isActive(attacker)) {
            return damage * (1 + DAMAGE_BONUS);
        }
        return damage;
    }
}
