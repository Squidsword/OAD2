package squidsword.oad2.research;

import net.minecraft.world.item.UseAnim;
import net.minecraft.world.entity.player.Player;

/** Mythril's Signature upgrade, worn with Mythril boots or better: eating and drinking keep 70% of your speed instead of 20%. */
public final class Ravenous {

    public static final float SPEED = 0.7F;

    public static boolean unslowed(Player player) {
        return (player.getUseItem().getUseAnimation() == UseAnim.EAT || player.getUseItem().getUseAnimation() == UseAnim.DRINK) && ResearchUpgrade.RAVENOUS.isActive(player);
    }
}
