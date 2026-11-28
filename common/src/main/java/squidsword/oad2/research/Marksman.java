package squidsword.oad2.research;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;

/** Aetherite's Toolmaking upgrade, with an Aetherite sword or axe or better holstered: bows begin drawing partly charged. */
public final class Marksman {

    /** Ticks of draw the bow starts with: 0.2 seconds of a full 1 second draw. */
    public static final int HEAD_START = 4;

    public static int timeHeld(LivingEntity entity, ItemStack bow, int timeHeld) {
        return bow.getItem() instanceof BowItem && entity instanceof Player player && ResearchUpgrade.MARKSMAN.isActive(player) ? timeHeld + HEAD_START : timeHeld;
    }
}
