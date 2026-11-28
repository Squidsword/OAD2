package squidsword.oad2.research;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;

/** Black Opal's Toolmaking upgrade, with a Black Opal pickaxe or better in hand: deepslate mines as fast as stone. */
public final class Deepdelve {

    /** Deepslate is twice as hard as stone. */
    public static final float SPEED = 2.0F;

    public static boolean affects(BlockState state) {
        return state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES) || BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().contains("deepslate");
    }
}
