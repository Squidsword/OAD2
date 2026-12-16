package squidsword.oad2.research;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import squidsword.oad2.config.Oad2Config;

/** Black Opal's Signature upgrade, with a Black Opal pickaxe or better in hand: deepslate and obsidian mine twice as fast. */
public final class Deepdelve {


    public static float progress(Player player, BlockState state, float progress) {
        return affects(state) && ResearchUpgrade.DEEPDELVE.isActive(player, Symbiosis.tool(player, state)) ? progress * Oad2Config.DEEPDELVE_SPEED.get().floatValue() : progress;
    }

    private static boolean affects(BlockState state) {
        return state.is(Blocks.OBSIDIAN) || state.is(Blocks.CRYING_OBSIDIAN) || state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES) || BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().contains("deepslate");
    }
}
