package squidsword.oad2.research;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import squidsword.oad2.config.Oad2Config;

/** Mythril's Signature upgrade, worn with a Mythril helmet or better: animals follow your held food from thrice as far.
 * Past their 16-block path range they walk partial paths, replanned as they close in. */
public final class Herder {

    /** Vanilla's tempt range, for TemptGoal and TemptingSensor alike. */
    public static final double VANILLA_RANGE = 10.0;
    private static final TargetingConditions TEMPT_TARGETING = TargetingConditions.forNonCombat().ignoreLineOfSight();

    /** Tempting searches out to the Herder range, so this keeps everyone else at vanilla's. */
    public static boolean reaches(Mob mob, LivingEntity player) {
        double range = player instanceof Player herder && ResearchUpgrade.HERDER.isActive(herder) ? VANILLA_RANGE * Oad2Config.HERDER_RANGE.get() : VANILLA_RANGE;
        return TEMPT_TARGETING.copy().range(range).test(mob, player);
    }
}
