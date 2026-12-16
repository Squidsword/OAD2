package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import org.jetbrains.annotations.Nullable;
import squidsword.oad2.config.Oad2Config;

/**
 * Black Opal's Signature upgrade, worn with Black Opal leggings or better: items you place in a furnace smelt 40% faster.
 * The furnace remembers whether its input was last placed by a researched player, so the boost keeps running after they leave.
 */
public final class Quickfire {


    public static int cookTime(int ticks) {
        return (int) Math.ceil(ticks / Oad2Config.QUICKFIRE_SPEED.get().floatValue());
    }

    /**
     * Whether a player placing items right now earns the upgrade, or null when the items came from somewhere else, like a hopper.
     * Shared with Everburn, which works the same way for fuel.
     */
    public static @Nullable Boolean placedBy(@Nullable Player user, ResearchUpgrade upgrade) {
        if (user == null || !(user.containerMenu instanceof AbstractFurnaceMenu)) {
            return null;
        }
        return upgrade.isActive(user);
    }

    /** Implemented on every furnace by a mixin. */
    public interface Furnace {

        boolean oad2$isQuickfire();

        boolean oad2$isEverburn();

        void oad2$setUser(@Nullable Player user);
    }
}
