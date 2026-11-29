package squidsword.oad2.platform.services;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import squidsword.oad2.research.ResearchData;

import java.util.Optional;
import java.util.Set;

public interface IPlatformHelper {

    /**
     * Gets the name of the current platform
     *
     * @return The name of the current platform.
     */
    String getPlatformName();

    /**
     * Checks if a mod with the given id is loaded.
     *
     * @param modId The mod to check if it is loaded.
     * @return True if the mod is loaded, false otherwise.
     */
    boolean isModLoaded(String modId);

    /**
     * Check if the game is currently in a development environment.
     *
     * @return True if in a development environment, false otherwise.
     */
    boolean isDevelopmentEnvironment();

    /**
     * Creates a creative tab builder positioned by the loader.
     *
     * @return A new creative tab builder.
     */
    CreativeModeTab.Builder creativeTabBuilder();

    /**
     * Gets the player's research, stored on the player by the loader.
     *
     * @param player The player to read.
     * @return The player's research.
     */
    ResearchData getResearch(Player player);

    /**
     * Replaces the player's research.
     *
     * @param player   The player to write.
     * @param research The new research.
     */
    void setResearch(Player player, ResearchData research);

    /**
     * Checks whether a player placed the block at this position, as tracked for ore blocks.
     *
     * @param level The level.
     * @param pos   The position.
     * @return True if a player placed it.
     */
    boolean isPlayerPlaced(Level level, BlockPos pos);

    /**
     * Marks or clears a position as player-placed, saved with the chunk.
     *
     * @param level  The level.
     * @param pos    The position.
     * @param placed Whether a player placed it.
     */
    void setPlayerPlaced(Level level, BlockPos pos, boolean placed);

    /**
     * Checks whether the torch at this position was placed for free by Everlit.
     *
     * @param level The level.
     * @param pos   The position.
     * @return True if Everlit placed it.
     */
    boolean isEverlit(Level level, BlockPos pos);

    /**
     * Marks or clears a position as an Everlit torch, saved with the chunk.
     *
     * @param level   The level.
     * @param pos     The position.
     * @param everlit Whether Everlit placed it.
     */
    void setEverlit(Level level, BlockPos pos, boolean everlit);

    /**
     * Checks whether the farmland at this position was tilled with Wellspring and stays hydrated.
     *
     * @param level The level.
     * @param pos   The position.
     * @return True if it stays hydrated.
     */
    boolean isHydrated(Level level, BlockPos pos);

    /**
     * Marks or clears a position as Wellspring farmland, saved with the chunk.
     *
     * @param level    The level.
     * @param pos      The position.
     * @param hydrated Whether it stays hydrated.
     */
    void setHydrated(Level level, BlockPos pos, boolean hydrated);

    /**
     * Gets the growth bonus, in percent, that a farmland block got from the hoe that tilled it.
     *
     * @param level The level.
     * @param pos   The farmland position.
     * @return The bonus, or 0.
     */
    float getSoilBonus(Level level, BlockPos pos);

    /**
     * Records or clears a farmland block's growth bonus, saved with the chunk.
     *
     * @param level The level.
     * @param pos   The farmland position.
     * @param bonus The bonus in percent, or 0 to clear it.
     */
    void setSoilBonus(Level level, BlockPos pos, float bonus);

    /**
     * Gets the vein blocks in this chunk that vanilla's air discard left as stone, saved with the chunk.
     *
     * @param chunk The chunk.
     * @return The packed positions, or empty if the chunk hasn't been rolled yet.
     */
    Optional<Set<Long>> getAirDiscarded(LevelChunk chunk);

    /**
     * Saves the vein blocks in this chunk that vanilla's air discard left as stone.
     *
     * @param chunk     The chunk.
     * @param positions The packed positions.
     */
    void setAirDiscarded(LevelChunk chunk, Set<Long> positions);

    /**
     * Gets the name of the environment type as a string.
     *
     * @return The name of the environment type.
     */
    default String getEnvironmentName() {

        return isDevelopmentEnvironment() ? "development" : "production";
    }
}