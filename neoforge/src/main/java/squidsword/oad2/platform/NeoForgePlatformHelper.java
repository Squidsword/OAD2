package squidsword.oad2.platform;

import net.neoforged.fml.config.ModConfigs;
import squidsword.oad2.Constants;
import net.neoforged.fml.ModList;
import squidsword.oad2.platform.services.IPlatformHelper;
import squidsword.oad2.research.ResearchData;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.payload.SyncAttachmentsPayload;
import net.minecraft.world.item.CreativeModeTab;

public class NeoForgePlatformHelper implements IPlatformHelper {

    public static final AttachmentType<Map<String, Float>> SOIL = AttachmentType.<Map<String, Float>>builder(() -> Map.of())
            .serialize(Codec.unboundedMap(Codec.STRING, Codec.FLOAT))
            .build();
    public static final AttachmentType<Set<Long>> PLACED_ORES = AttachmentType.<Set<Long>>builder(() -> Set.of())
            .serialize(Codec.LONG.listOf().<Set<Long>>xmap(Set::copyOf, List::copyOf))
            .build();
    public static final AttachmentType<Set<Long>> EVERLIT_TORCHES = AttachmentType.<Set<Long>>builder(() -> Set.of())
            .serialize(Codec.LONG.listOf().<Set<Long>>xmap(Set::copyOf, List::copyOf))
            .build();
    public static final AttachmentType<Set<Long>> HYDRATED_SOIL = AttachmentType.<Set<Long>>builder(() -> Set.of())
            .serialize(Codec.LONG.listOf().<Set<Long>>xmap(Set::copyOf, List::copyOf))
            .build();
    public static final AttachmentType<Set<Long>> AIR_DISCARDED = AttachmentType.<Set<Long>>builder(() -> Set.of())
            .serialize(Codec.LONG.listOf().<Set<Long>>xmap(Set::copyOf, List::copyOf))
            .build();
    public static final AttachmentType<ResearchData> RESEARCH = AttachmentType.builder(() -> ResearchData.EMPTY)
            .serialize(ResearchData.MAP_CODEC.codec())
            .copyOnDeath()
            // Later NeoForge skips connections without the channel itself, like GameTest mock players.
            .sync((holder, to) -> holder == to && to.connection.hasChannel(SyncAttachmentsPayload.TYPE), ResearchData.STREAM_CODEC)
            .build();

    @Override
    public String getPlatformName() {

        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public String modVersion() {
        return ModList.get().getModContainerById(Constants.MOD_ID).orElseThrow().getModInfo().getVersion().toString();
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return CreativeModeTab.builder();
    }

    @Override
    public ResearchData getResearch(Player player) {
        return player.getData(RESEARCH);
    }

    @Override
    public void setResearch(Player player, ResearchData research) {
        player.setData(RESEARCH, research);
    }

    @Override
    public boolean isPlayerPlaced(Level level, BlockPos pos) {
        return isMarked(level, pos, PLACED_ORES);
    }

    @Override
    public void setPlayerPlaced(Level level, BlockPos pos, boolean placed) {
        mark(level, pos, PLACED_ORES, placed);
    }

    @Override
    public boolean isEverlit(Level level, BlockPos pos) {
        return isMarked(level, pos, EVERLIT_TORCHES);
    }

    @Override
    public void setEverlit(Level level, BlockPos pos, boolean everlit) {
        mark(level, pos, EVERLIT_TORCHES, everlit);
    }

    @Override
    public boolean isHydrated(Level level, BlockPos pos) {
        return isMarked(level, pos, HYDRATED_SOIL);
    }

    @Override
    public void setHydrated(Level level, BlockPos pos, boolean hydrated) {
        mark(level, pos, HYDRATED_SOIL, hydrated);
    }

    private static boolean isMarked(Level level, BlockPos pos, AttachmentType<Set<Long>> type) {
        return level.getChunkAt(pos).getData(type).contains(pos.asLong());
    }

    private static void mark(Level level, BlockPos pos, AttachmentType<Set<Long>> type, boolean marked) {
        LevelChunk chunk = level.getChunkAt(pos);
        Set<Long> positions = new HashSet<>(chunk.getData(type));
        if (marked ? positions.add(pos.asLong()) : positions.remove(pos.asLong())) {
            chunk.setData(type, Set.copyOf(positions));
            chunk.setUnsaved(true);
        }
    }

    @Override
    public float getSoilBonus(Level level, BlockPos pos) {
        return soil(level.getChunkAt(pos)).getOrDefault(Long.toString(pos.asLong()), 0F);
    }

    @Override
    public void setSoilBonus(Level level, BlockPos pos, float bonus) {
        LevelChunk chunk = level.getChunkAt(pos);
        Map<String, Float> soil = new HashMap<>(soil(chunk));
        if (bonus > 0) {
            soil.put(Long.toString(pos.asLong()), bonus);
        } else if (soil.remove(Long.toString(pos.asLong())) == null) {
            return;
        }
        chunk.setData(SOIL, Map.copyOf(soil));
        chunk.setUnsaved(true);
    }

    private static Map<String, Float> soil(LevelChunk chunk) {
        return chunk.getData(SOIL);
    }

    @Override
    public Optional<Set<Long>> getAirDiscarded(LevelChunk chunk) {
        return chunk.hasData(AIR_DISCARDED) ? Optional.of(chunk.getData(AIR_DISCARDED)) : Optional.empty();
    }

    @Override
    public void setAirDiscarded(LevelChunk chunk, Set<Long> positions) {
        chunk.setData(AIR_DISCARDED, Set.copyOf(positions));
        chunk.setUnsaved(true);
    }

    @Override
    public Path configFile() {
        return ModConfigs.getModConfigs(Constants.MOD_ID).getFirst().getFullPath();
    }
}
