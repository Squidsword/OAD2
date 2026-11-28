package squidsword.oad2.platform;

import squidsword.oad2.Constants;
import squidsword.oad2.platform.services.IPlatformHelper;
import squidsword.oad2.research.ResearchData;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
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
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.item.CreativeModeTab;

public class FabricPlatformHelper implements IPlatformHelper {

    private static final AttachmentType<Map<String, Float>> SOIL = AttachmentRegistry.create(Constants.id("soil"),
            builder -> builder.persistent(Codec.unboundedMap(Codec.STRING, Codec.FLOAT)).initializer(Map::of));
    private static final AttachmentType<Set<Long>> PLACED_ORES = AttachmentRegistry.create(Constants.id("placed_ores"),
            builder -> builder.persistent(Codec.LONG.listOf().xmap(Set::copyOf, List::copyOf)).initializer(Set::of));
    private static final AttachmentType<Set<Long>> AIR_DISCARDED = AttachmentRegistry.create(Constants.id("air_discarded"),
            builder -> builder.persistent(Codec.LONG.listOf().xmap(Set::copyOf, List::copyOf)));
    private static final AttachmentType<ResearchData> RESEARCH = AttachmentRegistry.create(Constants.id("research"),
            builder -> builder.persistent(ResearchData.CODEC).copyOnDeath().initializer(() -> ResearchData.EMPTY)
                    .syncWith(ResearchData.STREAM_CODEC, AttachmentSyncPredicate.targetOnly()));

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return FabricCreativeModeTab.builder();
    }

    @Override
    public ResearchData getResearch(Player player) {
        return player.getAttachedOrCreate(RESEARCH);
    }

    @Override
    public void setResearch(Player player, ResearchData research) {
        player.setAttached(RESEARCH, research);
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
            chunk.setAttached(PLACED_ORES, Set.copyOf(positions));
            chunk.markUnsaved();
        }
    }

    private static Set<Long> placed(LevelChunk chunk) {
        return chunk.getAttachedOrCreate(PLACED_ORES);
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
        chunk.setAttached(SOIL, Map.copyOf(soil));
        chunk.markUnsaved();
    }

    private static Map<String, Float> soil(LevelChunk chunk) {
        return chunk.getAttachedOrCreate(SOIL);
    }

    @Override
    public Optional<Set<Long>> getAirDiscarded(LevelChunk chunk) {
        return Optional.ofNullable(chunk.getAttached(AIR_DISCARDED));
    }

    @Override
    public void setAirDiscarded(LevelChunk chunk, Set<Long> positions) {
        chunk.setAttached(AIR_DISCARDED, Set.copyOf(positions));
        chunk.markUnsaved();
    }
}
