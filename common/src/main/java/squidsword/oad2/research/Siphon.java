package squidsword.oad2.research;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/** Pink Sapphire's Signature upgrade, worn with Pink Sapphire leggings or better: you gain 20% more experience and pick it up from twice as far. */
public final class Siphon {

    public static final double XP_MULTIPLIER = 1.2;
    public static final double RANGE = 16.0;
    private static final double VANILLA_RANGE = 8.0;

    /** Fractions round randomly, so small orbs still benefit. */
    public static int experience(Player player, int amount) {
        if (amount <= 0 || player.level().isClientSide() || !ResearchUpgrade.SIPHON.isActive(player)) {
            return amount;
        }
        double boosted = amount * XP_MULTIPLIER;
        int whole = (int) boosted;
        return whole + (player.getRandom().nextDouble() < boosted - whole ? 1 : 0);
    }

    public static double range(Player player) {
        return ResearchUpgrade.SIPHON.isActive(player) ? RANGE : VANILLA_RANGE;
    }

    /** The nearest researched player in the wider range. */
    public static @Nullable Player nearest(Entity orb) {
        return orb.level().getNearestPlayer(orb.getX(), orb.getY(), orb.getZ(), RANGE,
                entity -> !entity.isSpectator() && ResearchUpgrade.SIPHON.isActive((Player) entity));
    }
}
