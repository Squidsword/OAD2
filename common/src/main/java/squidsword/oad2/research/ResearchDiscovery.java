package squidsword.oad2.research;

import net.minecraft.network.chat.Component;
import java.util.Optional;
import net.minecraft.locale.Language;
import squidsword.oad2.config.Oad2Config;

/** Discovery research levels up on its own as you break natural ores of the previous tier. */
public enum ResearchDiscovery {
    SPAWN_CHANCE("spawn_chance"),
    VEIN_SIZE("vein_size");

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
     * How many times rarer this ore is than the previous one: by default 8 divided by a spawn chance boost that saturates from 1x to 4 root 2,
     * so every ore mined helps a little less than the last, until the floor of root 2 at 512.
     */
    public static double rarity(int mined) {
        double min = Oad2Config.MIN_RARITY.get();
        double max = Oad2Config.MAX_RARITY.get();
        double curve = Oad2Config.RARITY_CURVE.get();
        int cap = Oad2Config.MINED_CAP.get();
        if (mined >= cap) {
            return min;
        }
        double saturation = (1 - Math.exp(-mined / curve)) / (1 - Math.exp(-cap / curve));
        return max / (1 + (max / min - 1) * saturation);
    }

    /** The biggest a vein can be once every size step is mined. */
    public static int maxVeinSize() {
        return Oad2Config.STARTING_MAX_VEIN_SIZE.get() + Oad2Config.VEIN_SIZE_STEPS.get().size();
    }

    public static int maxVeinSize(int mined) {
        int size = Oad2Config.STARTING_MAX_VEIN_SIZE.get();
        for (int step : Oad2Config.VEIN_SIZE_STEPS.get()) {
            if (mined >= step) {
                size++;
            }
        }
        return size;
    }

    /** The mined count where the next vein size step lands, or -1 once maxed. */
    public static int nextVeinStep(int mined) {
        for (int step : Oad2Config.VEIN_SIZE_STEPS.get()) {
            if (mined < step) {
                return step;
            }
        }
        return -1;
    }
}
