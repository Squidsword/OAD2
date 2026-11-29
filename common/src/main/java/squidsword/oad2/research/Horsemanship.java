package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Mythril's Signature upgrade, worn with Mythril leggings or better: anything you ride moves faster. */
public final class Horsemanship {

    public static final float SPEED_BONUS = 0.2F;

    public static float speed(Player rider, float speed) {
        return ResearchUpgrade.HORSEMANSHIP.isActive(rider) ? speed * (1 + SPEED_BONUS) : speed;
    }
}
