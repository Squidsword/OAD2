package squidsword.oad2.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import squidsword.oad2.platform.services.IPlatformHelper;
import squidsword.oad2.research.ResearchData;

import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;

/** Stands in for the loader in unit tests. Every player shares one {@link #research}, which tests set directly, as is {@link #configFile}. */
public class TestPlatformHelper implements IPlatformHelper {

    public static ResearchData research = ResearchData.EMPTY;
    public static Path configFile;

    @Override
    public String getPlatformName() {
        return "Test";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return false;
    }

    @Override
    public String modVersion() {
        return "test";
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ResearchData getResearch(Player player) {
        return research;
    }

    @Override
    public void setResearch(Player player, ResearchData research) {
        TestPlatformHelper.research = research;
    }

    @Override
    public boolean isPlayerPlaced(Level level, BlockPos pos) {
        return false;
    }

    @Override
    public void setPlayerPlaced(Level level, BlockPos pos, boolean placed) {
    }

    @Override
    public boolean isEverlit(Level level, BlockPos pos) {
        return false;
    }

    @Override
    public void setEverlit(Level level, BlockPos pos, boolean everlit) {
    }

    @Override
    public boolean isHydrated(Level level, BlockPos pos) {
        return false;
    }

    @Override
    public void setHydrated(Level level, BlockPos pos, boolean hydrated) {
    }

    @Override
    public float getSoilBonus(Level level, BlockPos pos) {
        return 0;
    }

    @Override
    public void setSoilBonus(Level level, BlockPos pos, float bonus) {
    }

    @Override
    public Optional<Set<Long>> getAirDiscarded(LevelChunk chunk) {
        return Optional.empty();
    }

    @Override
    public void setAirDiscarded(LevelChunk chunk, Set<Long> positions) {
    }

    @Override
    public Path configFile() {
        return configFile;
    }
}
