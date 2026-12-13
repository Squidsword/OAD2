package squidsword.oad2.research;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;

/** Mythril's Signature upgrade, worn with a Mythril helmet or better: animals follow your held food from thrice as far.
 * Past their 16-block path range they walk partial paths, replanned as they close in. */
public final class Herder {

    public static final double RANGE = 3.0;
    private static final TargetingConditions TEMPT_TARGETING = TargetingConditions.forNonCombat().ignoreLineOfSight();

    /** Tempting searches out to the Herder range, so this keeps everyone else at vanilla's. */
    public static boolean reaches(Mob mob, LivingEntity player) {
        return player instanceof Player herder && ResearchUpgrade.HERDER.isActive(herder)
                || TEMPT_TARGETING.copy().range(mob.getAttributeValue(Attributes.TEMPT_RANGE)).test((ServerLevel) mob.level(), mob, player);
    }
}
