package squidsword.oad2.research;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Empyrium's Toolmaking upgrade, with an Empyrium pickaxe or better in hand: obsidian mines three times faster. */
public final class ObsidianBreaker {

    public static final float SPEED = 3.0F;

    public static boolean affects(BlockState state) {
        return state.is(Blocks.OBSIDIAN) || state.is(Blocks.CRYING_OBSIDIAN);
    }
}
