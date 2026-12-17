package squidsword.oad2.research;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import squidsword.oad2.config.Oad2Config;

/** Aetherite's Signature upgrade, on any bow or crossbow: bows and crossbows draw 40% faster. */
public final class Marksman {


    public static int timeHeld(LivingEntity entity, ItemStack bow, int timeHeld) {
        return bow.getItem() instanceof BowItem && entity instanceof Player player && ResearchUpgrade.MARKSMAN.isActive(player) ? (int) (timeHeld * Oad2Config.MARKSMAN_DRAW_SPEED.get().floatValue()) : timeHeld;
    }

    /** The bow model's draw, keeping pace with the faster shot. Replaces vanilla's "pull" property. */
    public static float pull(ItemStack bow, @Nullable LivingEntity entity) {
        return entity == null || entity.getUseItem() != bow ? 0 : timeHeld(entity, bow, bow.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20F;
    }

    public static int chargeDuration(LivingEntity entity, int duration) {
        return entity instanceof Player player && ResearchUpgrade.MARKSMAN.isActive(player) ? Math.max(1, Math.round(duration / Oad2Config.MARKSMAN_DRAW_SPEED.get().floatValue())) : duration;
    }
}
