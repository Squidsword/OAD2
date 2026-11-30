package squidsword.oad2.research;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;

/** Aetherite's Signature upgrade, with an Aetherite sword, axe or spear or better holstered: bows and crossbows draw 40% faster. */
public final class Marksman {

    public static final float DRAW_SPEED = 1.4F;

    public static int timeHeld(LivingEntity entity, ItemStack bow, int timeHeld) {
        return bow.getItem() instanceof BowItem && entity instanceof Player player && ResearchUpgrade.MARKSMAN.isActive(player) ? (int) (timeHeld * DRAW_SPEED) : timeHeld;
    }

    public static int chargeDuration(LivingEntity entity, int duration) {
        return entity instanceof Player player && ResearchUpgrade.MARKSMAN.isActive(player) ? Math.max(1, Math.round(duration / DRAW_SPEED)) : duration;
    }
}
