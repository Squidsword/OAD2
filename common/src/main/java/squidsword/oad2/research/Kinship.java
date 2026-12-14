package squidsword.oad2.research;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;

/** Mythril's Signature upgrade, worn with a Mythril chestplate or better: you befriend animals on your first try, and can't hurt your own pets. */
public final class Kinship {

    /** Vanilla tames when {@code nextInt(n) == 0}. */
    public static int befriendRoll(int roll, Entity tamer) {
        return active(tamer) ? 0 : roll;
    }

    /** Horses tame when {@code nextInt(maxTemper) < temper}, and temper can still be 0 on the first ride. */
    public static int horseRoll(int roll, Entity tamer) {
        return active(tamer) ? -1 : roll;
    }

    /** Covers melee, sweeps and projectiles, since they all name the owner as the damage's entity. */
    public static boolean sparesPet(LivingEntity pet, DamageSource source) {
        return pet instanceof OwnableEntity ownable && source.getEntity() instanceof Player owner && owner.getUUID().equals(ownable.getOwnerUUID()) && active(owner);
    }

    private static boolean active(Entity tamer) {
        return tamer instanceof Player player && ResearchUpgrade.KINSHIP.isActive(player);
    }
}
