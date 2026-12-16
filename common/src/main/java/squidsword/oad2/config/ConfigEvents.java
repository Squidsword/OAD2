package squidsword.oad2.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.file.FileNotFoundAction;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.toml.TomlFormat;
import net.minecraft.core.Holder;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.mixin.RangedAttributeAccessor;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.veins.OreLanes;
import squidsword.oad2.veins.OreVeins;

import java.nio.file.Path;
import java.util.List;

/** What follows a change to the config, wherever it came from: a world starting, an edit to the file, the server's copy arriving, or a reload. */
public final class ConfigEvents {

    /** File edits load on a watcher thread, so the server thread picks the change up on its next tick. */
    private static volatile boolean changed;

    /** Called by the loader on both sides each time the config loads or changes. */
    public static void onChange() {
        applyCaps();
        changed = true;
    }

    /**
     * Lifts vanilla's toughness cap of 20, which full Empyrium and Eternium already reach before research or infusion, and its reach cap of
     * 64, which late Excavation and Combat pass.
     */
    public static void applyCaps() {
        setCap(Attributes.ARMOR_TOUGHNESS, Oad2Config.ARMOR_TOUGHNESS_CAP.get());
        setCap(Attributes.BLOCK_INTERACTION_RANGE, Oad2Config.BLOCK_REACH_CAP.get());
        setCap(Attributes.ENTITY_INTERACTION_RANGE, Oad2Config.ENTITY_REACH_CAP.get());
    }

    private static void setCap(Holder<Attribute> attribute, double cap) {
        ((RangedAttributeAccessor) attribute.value()).oad2$setMaxValue(cap);
    }

    public static void tick(MinecraftServer server) {
        if (changed) {
            changed = false;
            OreLanes.layOut();
            OreVeins.clearCache();
            server.getPlayerList().getPlayers().forEach(Oad2Bonuses::refresh);
        }
    }

    /** The world's config is loaded by now, so its gear stats are fixed for the run and every item is rebuilt to match. */
    public static void onServerStarting() {
        Oad2Tier.apply(Oad2Tier.allStats());
        Oad2Items.rebuildComponents();
    }

    public static void onServerStopped() {
        applyGear(null);
    }

    /** Gear stats from the server, or null to go back to this side's own once it leaves. */
    public static void applyGear(@Nullable List<Oad2Tier.Stats> stats) {
        Oad2Tier.apply(stats);
        Oad2Items.rebuildComponents();
    }

    /** Re-reads the file, putting bad values back to their defaults, then saves it, which syncs every client. False if the file isn't TOML. */
    public static boolean reload() {
        Path path = Services.PLATFORM.configFile();
        CommentedConfig file;
        try {
            file = TomlFormat.instance().createParser().parse(path, FileNotFoundAction.READ_NOTHING);
        } catch (ParsingException e) {
            return false;
        }
        Oad2Config.SPEC.correct(file);
        Oad2Config.values().forEach(value -> set(value, file.get(value.getPath())));
        Oad2Config.SPEC.save();
        return true;
    }

    /** The file's raw value, which may be an int where a double belongs, so the cache is cleared for the value's own conversion to read it. */
    @SuppressWarnings("unchecked")
    private static <T> void set(ModConfigSpec.ConfigValue<T> value, Object raw) {
        value.set((T) raw);
        value.clearCache();
    }
}
