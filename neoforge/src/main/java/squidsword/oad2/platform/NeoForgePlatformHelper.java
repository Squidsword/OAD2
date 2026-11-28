package squidsword.oad2.platform;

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
import java.util.Optional;
import java.util.Set;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;

public class NeoForgePlatformHelper implements IPlatformHelper {

    public static final AttachmentType<Map<String, Float>> SOIL = AttachmentType.<Map<String, Float>>builder(() -> Map.of())
            .serialize(Codec.unboundedMap(Codec.STRING, Codec.FLOAT).fieldOf("soil"))
            .build();
    public static final AttachmentType<Set<Long>> PLACED_ORES = AttachmentType.<Set<Long>>builder(() -> Set.of())
            .serialize(Codec.LONG.listOf().<Set<Long>>xmap(Set::copyOf, List::copyOf).fieldOf("positions"))
            .build();
    public static final AttachmentType<Set<Long>> AIR_DISCARDED = AttachmentType.<Set<Long>>builder(() -> Set.of())
            .serialize(Codec.LONG.listOf().<Set<Long>>xmap(Set::copyOf, List::copyOf).fieldOf("positions"))
            .build();
    public static final AttachmentType<ResearchData> RESEARCH = AttachmentType.builder(() -> ResearchData.EMPTY)
            .serialize(ResearchData.MAP_CODEC)
            .copyOnDeath()
            .sync((holder, to) -> holder == to, ResearchData.STREAM_CODEC)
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
    public boolean isDevelopmentEnvironment() {

        return !FMLLoader.getCurrent().isProduction();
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
        return placed(level.getChunkAt(pos)).contains(pos.asLong());
    }

    @Override
    public void setPlayerPlaced(Level level, BlockPos pos, boolean placed) {
        LevelChunk chunk = level.getChunkAt(pos);
        Set<Long> positions = new HashSet<>(placed(chunk));
        if (placed ? positions.add(pos.asLong()) : positions.remove(pos.asLong())) {
            chunk.setData(PLACED_ORES, Set.copyOf(positions));
            chunk.markUnsaved();
        }
    }

    private static Set<Long> placed(LevelChunk chunk) {
        return chunk.getData(PLACED_ORES);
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
        chunk.markUnsaved();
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
        chunk.markUnsaved();
    }
}
