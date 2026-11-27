package squidsword.oad2.research;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Blocks;

import java.util.Optional;

/** Counts natural ores players break toward the next tier's Discovery research. */
public final class ResearchMining {

    /** The tier whose Discovery this ore feeds: Diamond Ore feeds Pink Sapphire, Pink Sapphire Ore feeds Black Opal, and so on. */
    public static Optional<Oad2Tier> feeds(BlockState state) {
        if (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)) {
            return Optional.of(Oad2Tier.values()[0]);
        }
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (state.is(Oad2Blocks.ORES.get(tier)) || state.is(Oad2Blocks.DEEPSLATE_ORES.get(tier))) {
                return tier.next();
            }
        }
        return Optional.empty();
    }

    public static void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state) {
        Optional<Oad2Tier> target = feeds(state);
        if (target.isEmpty() || level.isClientSide()) {
            return;
        }
        if (Services.PLATFORM.isPlayerPlaced(level, pos)) {
            Services.PLATFORM.setPlayerPlaced(level, pos, false);
            return;
        }
        if (player.hasInfiniteMaterials() || !player.hasCorrectToolForDrops(state)) {
            return;
        }
        Services.PLATFORM.setResearch(player, Services.PLATFORM.getResearch(player).mine(target.get()));
    }

    public static void onBlockPlaced(Level level, BlockPos pos, BlockState state) {
        if (!level.isClientSide() && feeds(state).isPresent()) {
            Services.PLATFORM.setPlayerPlaced(level, pos, true);
        }
    }
}
