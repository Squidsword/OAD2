package squidsword.oad2.veins;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Blocks;
import squidsword.oad2.research.Oad2OreBlock;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.research.ResearchDiscovery;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import squidsword.oad2.config.Oad2Config;

/**
 * Invisible copies of diamond veins that show as OAD2 ore, whole, once any part is exposed near a player.
 *
 * <p>Veins are never stored. Each chunk's veins are a pure function of the world seed and chunk position, so old chunks work with no
 * retrogen. Chunks only save which vein blocks vanilla's air discard dropped or players mined. A vein block is ore while a player is within {@link Oad2Config#SHOW_RADIUS}, or with {@link Oad2Config#HIDE_BURIED} only once it touches air or fluid. Once nobody is within
 * {@link Oad2Config#HIDE_RADIUS}, it reverts to stone or deepslate. Mining it while shown is the only way to keep it.
 */
public final class OreVeins {

    /**
     * One placement type of vanilla diamond: veins per chunk, whether height is trapezoid (true) or uniform from -64 to -4, and the
     * chance a block touching air at generation is left as stone.
     */
    private record Placement(double perChunk, boolean trapezoid, float airDiscard) {
    }

    private static final List<Placement> DIAMOND_PLACEMENTS = List.of(
            new Placement(7, true, 0.5F), new Placement(4, true, 1F), new Placement(2, false, 0.5F), new Placement(1 / 9.0, true, 0.7F));

    public record Vein(long id, BlockPos origin, double u, long shapeSeed, float airDiscard) {
    }

    private record Shown(Oad2Tier tier, BlockPos origin, Map<BlockPos, BlockState> blocks, List<BlockPos> shape) {
    }

    private static final Map<Long, List<Vein>> CACHE = new LinkedHashMap<>(256, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, List<Vein>> eldest) {
            return size() > 4096;
        }
    };
    private static final Map<Long, Shown> SHOWN = new HashMap<>();
    private static final Queue<LevelChunk> TO_HEAL = new ArrayDeque<>();
    private static int ticks;

    public static void tick(MinecraftServer server) {
        ServerLevel level = server.getLevel(Level.OVERWORLD);
        if (level == null) {
            return;
        }
        ProfilerFiller profiler = level.getProfiler();
        profiler.push("oad2_heal");
        while (!TO_HEAL.isEmpty()) {
            heal(level, TO_HEAL.poll());
        }
        profiler.pop();
        if (++ticks % Oad2Config.VEIN_UPDATE_TICKS.get() != 0) {
            return;
        }
        profiler.push("oad2_veins");
        for (ServerPlayer player : level.players()) {
            if (!player.isSpectator()) {
                showNear(level, player);
            }
        }
        updateShown(level);
        profiler.pop();
    }

    public static void onChunkLoad(ServerLevel level, LevelChunk chunk) {
        if (level.dimension() == Level.OVERWORLD) {
            TO_HEAL.add(chunk);
        }
    }

    /** Puts every shown ore back to stone or deepslate, so nothing is left behind when the server stops. */
    public static void revertAll(MinecraftServer server) {
        ServerLevel level = server.getLevel(Level.OVERWORLD);
        if (level != null) {
            SHOWN.values().forEach(shown -> revert(level, shown));
        }
        SHOWN.clear();
        CACHE.clear();
    }

    /** Vein layouts depend on the ore density, so a config change drops the cached ones. */
    public static void clearCache() {
        CACHE.clear();
    }

    // Showing and hiding

    private static void showNear(ServerLevel level, ServerPlayer player) {
        BlockPos center = player.blockPosition();
        int radius = Oad2Config.SHOW_RADIUS.get() + ResearchDiscovery.maxVeinSize();
        int chunkRadius = radius / 16 + 1;
        int chunkX = center.getX() >> 4;
        int chunkZ = center.getZ() >> 4;
        double reach = (double) radius * radius;
        for (int dx = -chunkRadius; dx <= chunkRadius; dx++) {
            for (int dz = -chunkRadius; dz <= chunkRadius; dz++) {
                if (!level.hasChunk(chunkX + dx, chunkZ + dz)) {
                    continue;
                }
                for (Vein vein : veins(level, chunkX + dx, chunkZ + dz)) {
                    if (!SHOWN.containsKey(vein.id()) && vein.origin().distSqr(center) <= reach) {
                        resolve(level, vein).ifPresent(shown -> SHOWN.put(vein.id(), shown));
                    }
                }
            }
        }
    }

    /** Decides what a vein becomes, using the best research among players near it. Empty means it stays stone. */
    private static Optional<Shown> resolve(ServerLevel level, Vein vein) {
        Optional<Oad2Tier> lane = OreLanes.lane(vein.u());
        if (lane.isEmpty()) {
            return Optional.empty();
        }
        Oad2Tier tier = lane.get();
        int maxSize = 0;
        int researchRadius = Oad2Config.RESEARCH_RADIUS.get();
        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().distSqr(vein.origin()) > (double) researchRadius * researchRadius) {
                continue;
            }
            ResearchData research = Services.PLATFORM.getResearch(player);
            if (OreLanes.covers(research, tier, vein.u())) {
                maxSize = Math.max(maxSize, ResearchDiscovery.maxVeinSize(research.mined(tier)));
            }
        }
        if (maxSize == 0) {
            return Optional.empty();
        }
        RandomSource random = new XoroshiroRandomSource(vein.shapeSeed());
        List<BlockPos> fullShape = shape(vein.origin(), random);
        double sizeRoll = random.nextDouble();
        int minSize = Math.min(Oad2Config.MIN_VEIN_SIZE.get(), maxSize);
        int size = minSize + (int) (sizeRoll * (maxSize - minSize + 1));
        return Optional.of(new Shown(tier, vein.origin(), new HashMap<>(), fullShape.subList(0, Math.min(size, fullShape.size()))));
    }

    private static void updateShown(ServerLevel level) {
        Iterator<Shown> iterator = SHOWN.values().iterator();
        while (iterator.hasNext()) {
            Shown shown = iterator.next();
            if (!anyPlayerWithin(level, shown.origin(), Oad2Config.HIDE_RADIUS.get())) {
                revert(level, shown);
                iterator.remove();
                continue;
            }
            if (!anyPlayerWithin(level, shown.origin(), Oad2Config.SHOW_RADIUS.get())) {
                continue;
            }
            // A vein shows all at once: once any block of it is exposed, or one dig away from it, every block appears, buried ones included.
            boolean exposed = shown.shape().stream().anyMatch(pos -> isReady(level, pos)
                    && isBase(level.getBlockState(pos)) && isExposed(level, pos) && !isAirDiscarded(level, pos));
            boolean nearlyExposed = !exposed && shown.shape().stream().anyMatch(pos -> isReady(level, pos)
                    && isBase(level.getBlockState(pos)) && isNearlyExposed(level, pos));
            if (shown.blocks().isEmpty() && !exposed && !nearlyExposed && Oad2Config.HIDE_BURIED.get()) {
                continue;
            }
            boolean revealed = false;
            for (BlockPos pos : shown.shape()) {
                if (shown.blocks().containsKey(pos) || !isReady(level, pos)) {
                    continue;
                }
                BlockState base = level.getBlockState(pos);
                if (isBase(base) && !isAirDiscarded(level, pos)) {
                    level.setBlock(pos, oreFor(shown.tier(), base), Block.UPDATE_CLIENTS);
                    shown.blocks().put(pos, base);
                    revealed = true;
                }
            }
            if (revealed && exposed) {
                dust(level, shown);
            }
        }
    }

    private static void revert(ServerLevel level, Shown shown) {
        shown.blocks().forEach((pos, base) -> {
            if (isReady(level, pos) && level.getBlockState(pos).getBlock() instanceof Oad2OreBlock) {
                level.setBlock(pos, base, Block.UPDATE_CLIENTS);
            }
        });
    }

    /** A removed ore's spot stays stone for good, like an air-discarded one, so placing stone there can't grow it back. */
    public static void mined(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = level.getChunkAt(pos);
        Services.PLATFORM.getAirDiscarded(chunk).ifPresent(discarded -> {
            Set<Long> spent = new HashSet<>(discarded);
            spent.add(pos.asLong());
            Services.PLATFORM.setAirDiscarded(chunk, spent);
        });
    }

    /**
     * Reverts ores left over from a crash or a chunk saved while they were showing. Only reads loaded blocks: reading an unloaded one
     * would load its chunk, which queues another heal, and so on forever.
     */
    private static void heal(ServerLevel level, LevelChunk chunk) {
        for (Vein vein : veins(level, chunk.getPos().x, chunk.getPos().z)) {
            if (SHOWN.containsKey(vein.id())) {
                continue;
            }
            for (BlockPos pos : shape(vein.origin(), new XoroshiroRandomSource(vein.shapeSeed()))) {
                if (!isReady(level, pos)) {
                    continue;
                }
                BlockState state = level.getBlockState(pos);
                if (state.getBlock() instanceof Oad2OreBlock && !Services.PLATFORM.isPlayerPlaced(level, pos)) {
                    level.setBlock(pos, isDeepslateOre(state) ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        if (Services.PLATFORM.getAirDiscarded(chunk).isEmpty()) {
            Services.PLATFORM.setAirDiscarded(chunk, airDiscarded(level, chunk));
        }
    }

    /**
     * Rolls vanilla's air discard once, on a chunk's first load, for every vein block in it that touches air. Later air, like a player's
     * tunnel, doesn't count, so strip mining still finds every vein.
     */
    private static Set<Long> airDiscarded(ServerLevel level, LevelChunk chunk) {
        ChunkPos chunkPos = chunk.getPos();
        Set<Long> discarded = new HashSet<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (Vein vein : veins(level, chunkPos.x + dx, chunkPos.z + dz)) {
                    for (BlockPos pos : shape(vein.origin(), new XoroshiroRandomSource(vein.shapeSeed()))) {
                        if (new ChunkPos(pos).equals(chunkPos) && touchesAir(level, pos)
                                && new XoroshiroRandomSource(vein.shapeSeed() ^ pos.asLong()).nextFloat() < vein.airDiscard()) {
                            discarded.add(pos.asLong());
                        }
                    }
                }
            }
        }
        return discarded;
    }

    private static boolean isAirDiscarded(ServerLevel level, BlockPos pos) {
        return Services.PLATFORM.getAirDiscarded(level.getChunkAt(pos)).map(discarded -> discarded.contains(pos.asLong())).orElse(false);
    }

    /** A faint puff of dust in the tier's color where an exposed vein appears. Veins found by digging toward them appear quietly. */
    private static void dust(ServerLevel level, Shown shown) {
        DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(shown.tier().nameColor()).toVector3f(), 1.0F);
        for (BlockPos block : shown.blocks().keySet()) {
            level.sendParticles(dust, block.getX() + 0.5, block.getY() + 0.5, block.getZ() + 0.5, 2, 0.35, 0.35, 0.35, 0);
        }
    }

    // Vein layout

    /** The invisible veins in a chunk, copying vanilla diamond's placements at {@link Oad2Config#ORE_DENSITY} times the density. */
    public static List<Vein> veins(ServerLevel level, int chunkX, int chunkZ) {
        long key = (long) chunkX << 32 | chunkZ & 0xFFFFFFFFL;
        return CACHE.computeIfAbsent(key, ignored -> generate(level.getDataStorage().computeIfAbsent(VeinSalt.FACTORY, VeinSalt.NAME).salt(), chunkX, chunkZ, level.getMinBuildHeight()));
    }

    static List<Vein> generate(long salt, int chunkX, int chunkZ, int bottom) {
        long key = (long) chunkX << 32 | chunkZ & 0xFFFFFFFFL;
        RandomSource random = new XoroshiroRandomSource(salt ^ key);
        List<Vein> veins = new ArrayList<>();
        for (Placement placement : DIAMOND_PLACEMENTS) {
                double expected = placement.perChunk() * Oad2Config.ORE_DENSITY.get();
                int count = (int) expected + (random.nextDouble() < expected - (int) expected ? 1 : 0);
                for (int i = 0; i < count; i++) {
                    int x = (chunkX << 4) + random.nextInt(16);
                    int z = (chunkZ << 4) + random.nextInt(16);
                    int y = placement.trapezoid()
                            ? bottom - 80 + random.nextIntBetweenInclusive(0, 80) + random.nextIntBetweenInclusive(0, 80)
                            : random.nextIntBetweenInclusive(-64, -4);
                    double u = random.nextDouble();
                    long shapeSeed = random.nextLong();
                    if (y >= bottom) {
                        veins.add(new Vein(shapeSeed ^ key, new BlockPos(x, y, z), u, shapeSeed, placement.airDiscard()));
                    }
                }
            }
        return veins;
    }

    /** A vein's blocks, grown one neighbor at a time from its origin. Bigger veins always contain the smaller ones. */
    private static List<BlockPos> shape(BlockPos origin, RandomSource random) {
        List<BlockPos> blocks = new ArrayList<>(List.of(origin));
        int maxSize = ResearchDiscovery.maxVeinSize();
        while (blocks.size() < maxSize) {
            BlockPos next = blocks.get(random.nextInt(blocks.size())).relative(Direction.getRandom(random));
            if (!blocks.contains(next)) {
                blocks.add(next);
            }
        }
        return blocks;
    }

    // Helpers

    /** Whether this block's chunk is fully loaded. Unlike {@link Level#isLoaded}, never waits on a chunk that's still generating. */
    private static boolean isReady(ServerLevel level, BlockPos pos) {
        return level.isInWorldBounds(pos) && level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }

    private static boolean isBase(BlockState state) {
        return state.is(Blocks.STONE) || state.is(Blocks.DEEPSLATE);
    }

    /** Vanilla's generation check: air only, not fluid. */
    private static boolean touchesAir(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos next = pos.relative(direction);
            if (isReady(level, next) && level.getBlockState(next).isAir()) {
                return true;
            }
        }
        return false;
    }

    /** Buried, but a neighbor touches air or fluid, so breaking that neighbor would expose this block. */
    private static boolean isNearlyExposed(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos next = pos.relative(direction);
            if (isReady(level, next) && !level.getBlockState(next).isAir() && isExposed(level, next)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isExposed(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos next = pos.relative(direction);
            if (!isReady(level, next)) {
                continue;
            }
            BlockState neighbor = level.getBlockState(next);
            if (neighbor.isAir() || !neighbor.getFluidState().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static BlockState oreFor(Oad2Tier tier, BlockState base) {
        return (base.is(Blocks.DEEPSLATE) ? Oad2Blocks.DEEPSLATE_ORES : Oad2Blocks.ORES).get(tier).defaultBlockState();
    }

    private static boolean isDeepslateOre(BlockState state) {
        return Oad2Blocks.DEEPSLATE_ORES.containsValue(state.getBlock());
    }

    private static boolean anyPlayerWithin(ServerLevel level, BlockPos pos, int radius) {
        for (ServerPlayer player : level.players()) {
            if (!player.isSpectator() && player.blockPosition().distSqr(pos) <= (double) radius * radius) {
                return true;
            }
        }
        return false;
    }

    public static String describe(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();
        BlockPos center = player.blockPosition();
        int showRadius = Oad2Config.SHOW_RADIUS.get();
        int near = 0;
        int inLane = 0;
        int covered = 0;
        ResearchData research = Services.PLATFORM.getResearch(player);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (Vein vein : veins(level, (center.getX() >> 4) + dx, (center.getZ() >> 4) + dz)) {
                    if (vein.origin().distSqr(center) > (double) showRadius * showRadius) {
                        continue;
                    }
                    near++;
                    Optional<Oad2Tier> lane = OreLanes.lane(vein.u());
                    if (lane.isPresent()) {
                        inLane++;
                        if (OreLanes.covers(research, lane.get(), vein.u())) {
                            covered++;
                        }
                    }
                }
            }
        }
        long shownBlocks = SHOWN.values().stream().mapToLong(shown -> shown.blocks().size()).sum();
        BlockPos nearest = SHOWN.values().stream().flatMap(shown -> shown.blocks().keySet().stream())
                .min((a, b) -> Double.compare(a.distSqr(center), b.distSqr(center))).orElse(null);
        return "Veins within " + showRadius + ": " + near + ", in an ore lane: " + inLane + ", covered by your research: " + covered
                + ". Shown veins: " + SHOWN.size() + " (" + shownBlocks + " blocks)"
                + (nearest == null ? "" : ". Nearest shown ore: " + nearest.toShortString());
    }
}
