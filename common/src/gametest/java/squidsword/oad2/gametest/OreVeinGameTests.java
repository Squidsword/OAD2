package squidsword.oad2.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Blocks;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.research.ResearchDiscovery;
import squidsword.oad2.veins.OreLanes;
import squidsword.oad2.veins.OreVeins;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.neoforged.neoforge.common.ModConfigSpec;
import squidsword.oad2.config.Oad2Config;

/** Vein GameTests that need a live level. They run far from the other tests, where no one else's research can reach. */
public final class OreVeinGameTests {

    private static final int FAR = 4096;

    private OreVeinGameTests() {
    }

    /**
     * Pink Sapphire veins show between {@link Oad2Config#MIN_VEIN_SIZE} and {@link ResearchDiscovery#maxVeinSize} blocks: 2 to 4
     * for new research, 2 to 6 at 64 mined, and 2 to 8 at 512, where each size is equally likely.
     */
    @SuppressWarnings("removal")
    public static void veinSizesSpreadUpToTheResearchedMax(GameTestHelper helper) {
        GameTestStats stats = new GameTestStats(helper);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        int[] mined = {0, 64, 512};
        int[][] sizes = new int[mined.length][ResearchDiscovery.maxVeinSize() + 1];
        ChunkPos start = ChunkPos.containing(helper.absolutePos(BlockPos.ZERO).offset(-FAR, 0, 0));
        for (int dx = 0; dx < 20; dx++) {
            for (int dz = 0; dz < 20; dz++) {
                for (OreVeins.Vein vein : OreVeins.veins(helper.getLevel(), start.x() + dx, start.z() + dz)) {
                    player.snapTo(Vec3.atBottomCenterOf(vein.origin()));
                    for (int i = 0; i < mined.length; i++) {
                        Services.PLATFORM.setResearch(player, ResearchData.EMPTY.discover(Oad2Tier.PINK_SAPPHIRE).withMined(Oad2Tier.PINK_SAPPHIRE, mined[i]));
                        int index = i;
                        resolve(helper.getLevel(), vein).ifPresent(shape -> sizes[index][shape.size()]++);
                    }
                }
            }
        }
        player.connection.disconnect(Component.empty());

        for (int i = 0; i < mined.length; i++) {
            int max = ResearchDiscovery.maxVeinSize(mined[i]);
            for (int size = 0; size < sizes[i].length; size++) {
                boolean allowed = size >= Oad2Config.MIN_VEIN_SIZE.get() && size <= max;
                helper.assertTrue(allowed == sizes[i][size] > 0, "Sizes at " + mined[i] + " mined, from 2 to " + max + ": " + Arrays.toString(sizes[i]));
            }
        }
        stats.assertUniform("Vein sizes at 512 mined", Arrays.copyOfRange(sizes[2], Oad2Config.MIN_VEIN_SIZE.get(), ResearchDiscovery.maxVeinSize() + 1));
        helper.succeed();
    }

    /**
     * Vanilla's air discard, rolled once when a chunk first loads: a vein block touching air may be left as stone. A buried vein leaves every
     * such block. So a buried vein whose origin faces a pocket of air shows as ore from its second block, while the origin stays stone.
     */
    @SuppressWarnings("removal")
    public static void airDiscardLeavesExposedBlocksStone(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ChunkPos start = ChunkPos.containing(helper.absolutePos(BlockPos.ZERO).offset(FAR, 0, 0));
        Candidate vein = buriedVein(level, start);
        level.setChunkForced(vein.chunk().x(), vein.chunk().z(), true);
        LevelChunk chunk = level.getChunk(vein.chunk().x(), vein.chunk().z());
        BlockPos.betweenClosedStream(vein.min(), vein.max()).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState()));
        BlockPos origin = vein.shape().getFirst();
        Direction open = Arrays.stream(Direction.values()).filter(side -> !vein.shape().contains(origin.relative(side))).findFirst().orElseThrow();
        level.setBlockAndUpdate(origin.relative(open), Blocks.AIR.defaultBlockState());

        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Services.PLATFORM.setResearch(player, fullResearch());
        player.snapTo(Vec3.atBottomCenterOf(vein.max().above(2)));

        helper.runAfterDelay(45, () -> {
            Set<Long> discarded = Services.PLATFORM.getAirDiscarded(chunk).orElse(Set.of());
            helper.assertTrue(discarded.contains(origin.asLong()), "The origin, touching air on first load, wasn't discarded");
            helper.assertTrue(level.getBlockState(origin).is(Blocks.STONE), "Discarded origin became " + level.getBlockState(origin));
            helper.assertTrue(level.getBlockState(vein.shape().get(1)).is(Oad2Blocks.ORES.get(vein.tier())),
                    "The vein's second block became " + level.getBlockState(vein.shape().get(1)));
            player.connection.disconnect(Component.empty());
            level.setChunkForced(vein.chunk().x(), vein.chunk().z(), false);
            helper.succeed();
        });
    }

    /** A vein sealed in stone stays stone with {@link Oad2Config#HIDE_BURIED} on, and shows anyway with it off. */
    @SuppressWarnings({"removal", "unchecked"})
    public static void hideBuriedKeepsSealedVeinsStone(GameTestHelper helper) {
        ModConfigSpec.ConfigValue<Boolean> hideBuried = (ModConfigSpec.ConfigValue<Boolean>) Oad2Config.SPEC.getValues().get("veins.hide_buried");
        ServerLevel level = helper.getLevel();
        Candidate vein = buriedVein(level, ChunkPos.containing(helper.absolutePos(BlockPos.ZERO).offset(0, 0, FAR)));
        level.setChunkForced(vein.chunk().x(), vein.chunk().z(), true);
        BlockPos.betweenClosedStream(vein.min().offset(-1, -1, -1), vein.max().offset(1, 1, 1)).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState()));
        BlockPos origin = vein.shape().getFirst();
        hideBuried.set(true);

        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Services.PLATFORM.setResearch(player, fullResearch());
        player.snapTo(Vec3.atBottomCenterOf(vein.max().above(2)));

        helper.runAfterDelay(25, () -> {
            helper.assertTrue(level.getBlockState(origin).is(Blocks.STONE), "Sealed vein showed as " + level.getBlockState(origin));
            hideBuried.set(false);
            helper.runAfterDelay(25, () -> {
                try {
                    helper.assertTrue(level.getBlockState(origin).is(Oad2Blocks.ORES.get(vein.tier())), "Sealed vein without hide_buried became " + level.getBlockState(origin));
                } finally {
                    hideBuried.set(false);
                    player.connection.disconnect(Component.empty());
                    level.setChunkForced(vein.chunk().x(), vein.chunk().z(), false);
                }
                helper.succeed();
            });
        });
    }

    private static ResearchData fullResearch() {
        ResearchData research = ResearchData.EMPTY;
        for (Oad2Tier tier : Oad2Tier.values()) {
            research = research.discover(tier).withMined(tier, Oad2Config.MINED_CAP.get());
        }
        return research;
    }

    /** A buried vein with room around it inside one chunk, its box clear of every other vein. */
    private record Candidate(ChunkPos chunk, Oad2Tier tier, List<BlockPos> shape, BlockPos min, BlockPos max) {
    }

    private static Candidate buriedVein(ServerLevel level, ChunkPos start) {
        for (int dx = 0; dx < 8; dx++) {
            for (int dz = 0; dz < 8; dz++) {
                ChunkPos chunk = new ChunkPos(start.x() + dx, start.z() + dz);
                for (OreVeins.Vein vein : OreVeins.veins(level, chunk.x(), chunk.z())) {
                    Optional<Oad2Tier> tier = OreLanes.lane(vein.u());
                    List<BlockPos> shape = shape(vein);
                    BlockPos min = shape.stream().reduce(BlockPos::min).orElseThrow().offset(-1, -1, -1);
                    BlockPos max = shape.stream().reduce(BlockPos::max).orElseThrow().offset(1, 1, 1);
                    if (vein.airDiscard() == 1 && tier.isPresent() && min.getY() >= level.getMinY() && inside(chunk, min) && inside(chunk, max)
                            && aloneIn(level, chunk, vein, min, max)) {
                        return new Candidate(chunk, tier.get(), shape, min, max);
                    }
                }
            }
        }
        throw new IllegalStateException("No buried vein with room around it near " + start);
    }

    private static boolean inside(ChunkPos chunk, BlockPos pos) {
        return ChunkPos.containing(pos).equals(chunk);
    }

    private static boolean aloneIn(ServerLevel level, ChunkPos chunk, OreVeins.Vein vein, BlockPos min, BlockPos max) {
        BoundingBox box = BoundingBox.fromCorners(min, max);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (OreVeins.Vein other : OreVeins.veins(level, chunk.x() + dx, chunk.z() + dz)) {
                    if (!other.equals(vein) && shape(other).stream().anyMatch(box::isInside)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /** Every block a vein could ever show, in growth order. */
    @SuppressWarnings("unchecked")
    private static List<BlockPos> shape(OreVeins.Vein vein) {
        try {
            Method shape = OreVeins.class.getDeclaredMethod("shape", BlockPos.class, RandomSource.class);
            shape.setAccessible(true);
            return (List<BlockPos>) shape.invoke(null, vein.origin(), new XoroshiroRandomSource(vein.shapeSeed()));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The blocks this vein would show for the players near it now, or empty if it stays stone. */
    @SuppressWarnings("unchecked")
    private static Optional<List<BlockPos>> resolve(ServerLevel level, OreVeins.Vein vein) {
        try {
            Method resolve = OreVeins.class.getDeclaredMethod("resolve", ServerLevel.class, OreVeins.Vein.class);
            resolve.setAccessible(true);
            Optional<?> shown = (Optional<?>) resolve.invoke(null, level, vein);
            if (shown.isEmpty()) {
                return Optional.empty();
            }
            Method shape = shown.get().getClass().getDeclaredMethod("shape");
            shape.setAccessible(true);
            return Optional.of((List<BlockPos>) shape.invoke(shown.get()));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
