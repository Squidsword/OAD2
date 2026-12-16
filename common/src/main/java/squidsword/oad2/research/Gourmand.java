package squidsword.oad2.research;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.Consumable;
import squidsword.oad2.config.Oad2Config;

/** Pink Sapphire's Signature upgrade, worn with a Pink Sapphire chestplate or better: you eat and drink 40% faster. */
public final class Gourmand {

    private static final float EFFECTS_START = 0.21875F;

    public static boolean hastens(LivingEntity user) {
        return user instanceof Player player && ResearchUpgrade.GOURMAND.isActive(player);
    }

    public static int consumeTicks(LivingEntity user, int ticks) {
        return hastens(user) ? shorten(ticks) : ticks;
    }

    /** Vanilla's chewing particles and sounds, timed against the shorter meal. */
    public static boolean emitsEffects(Consumable consumable, int remaining) {
        int ticks = shorten(consumable.consumeTicks());
        return ticks - remaining > (int) (ticks * EFFECTS_START) && remaining % 4 == 0;
    }

    private static int shorten(int ticks) {
        return (int) Math.ceil(ticks / Oad2Config.GOURMAND_SPEED.get().floatValue());
    }
}
