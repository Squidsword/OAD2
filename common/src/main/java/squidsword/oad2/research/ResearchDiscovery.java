package squidsword.oad2.research;

import net.minecraft.network.chat.Component;
import java.util.Optional;
import net.minecraft.locale.Language;

/** Discovery research levels up on its own as you break natural ores of the previous tier. */
public enum ResearchDiscovery {
    SPAWN_CHANCE("spawn_chance"),
    VEIN_SIZE("vein_size");

    /** Every vein has at least this many blocks. Finding a single ore block is unsatisfying. */
    public static final int MIN_VEIN_SIZE = 2;
    /** Six tiers at this floor make fully researched Eternium 8x rarer than diamond. */
    public static final double MIN_RARITY = Math.sqrt(2);
    /** Mining past this count no longer changes anything. */
    public static final int MAX_MINED = 512;
    private static final int[] VEIN_STEPS = {32, 64, 128, 256};
    public static final int MAX_VEIN_SIZE = maxVeinSize(MAX_MINED);

    private final String id;

    ResearchDiscovery(String id) {
        this.id = id;
    }

    public Component displayName() {
        return Component.translatable("research.oad2.discovery." + id);
    }

    /** The key of a full-page explainer for this card, if it has one. */
    public Optional<String> guide() {
        String key = "research.oad2.guide." + id;
        return Language.getInstance().has(key + ".title") ? Optional.of(key) : Optional.empty();
    }

    /**
     * How many times rarer this ore is than the previous one. Slides 8 to 7 over the first 8 mined, drops by 1 per doubling
     * down to 2 at 256, then slides to the floor of root 2 at 512.
     */
    public static double rarity(int mined) {
        if (mined < 8) {
            return 8 - mined / 8.0;
        }
        double doublings = Math.log(mined) / Math.log(2);
        if (mined < 256) {
            return 10 - doublings;
        }
        return Math.max(MIN_RARITY, 2 - (2 - MIN_RARITY) * (doublings - 8));
    }

    public static int maxVeinSize(int mined) {
        int size = 4;
        for (int step : VEIN_STEPS) {
            if (mined >= step) {
                size++;
            }
        }
        return size;
    }

    /** The mined count where the next vein size step lands, or -1 once maxed. */
    public static int nextVeinStep(int mined) {
        for (int step : VEIN_STEPS) {
            if (mined < step) {
                return step;
            }
        }
        return -1;
    }
}
