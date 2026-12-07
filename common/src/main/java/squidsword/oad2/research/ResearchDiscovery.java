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
    /** How much rarer a freshly discovered ore is than the previous one. */
    private static final double MAX_RARITY = 8;
    /** How front-loaded the spawn chance curve is. Smaller pays out sooner; at 256 the last ore still helps a seventh as much as the first. */
    private static final double RARITY_CURVE = 256;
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
     * How many times rarer this ore is than the previous one: 8 divided by a spawn chance boost that saturates from 1x to 4 root 2,
     * so every ore mined helps a little less than the last, until the floor of root 2 at 512.
     */
    public static double rarity(int mined) {
        if (mined >= MAX_MINED) {
            return MIN_RARITY;
        }
        double saturation = (1 - Math.exp(-mined / RARITY_CURVE)) / (1 - Math.exp(-MAX_MINED / RARITY_CURVE));
        return MAX_RARITY / (1 + (MAX_RARITY / MIN_RARITY - 1) * saturation);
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
