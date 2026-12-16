package squidsword.oad2.research;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import squidsword.oad2.registry.Oad2GameRules;
import squidsword.oad2.config.Oad2Config;

/** Eternium's Signature upgrade, with an Eternium pickaxe in hand: bedrock mines like a very hard pickaxe block and drops itself. */
public final class Worldbreaker {


    public static float progress(Player player, BlockState state, float progress) {
        if (!state.is(Blocks.BEDROCK) || !breaks(player)) {
            return progress;
        }
        return player.getDestroySpeed(Blocks.OBSIDIAN.defaultBlockState()) / Oad2Config.WORLDBREAKER_HARDNESS.get().floatValue() / 30;
    }

    public static void drop(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.is(Blocks.BEDROCK) && level.getGameRules().getBoolean(Oad2GameRules.BEDROCK_DROPS)) {
            Block.popResource(level, pos, new ItemStack(Items.BEDROCK));
        }
    }

    /** The client can't read gamerules, so it assumes breaking is on and the server corrects it. */
    private static boolean breaks(Player player) {
        return ResearchUpgrade.WORLDBREAKER.isActive(player)
                && (!(player.level() instanceof ServerLevel server) || server.getGameRules().getBoolean(Oad2GameRules.BEDROCK_BREAKING));
    }
}
