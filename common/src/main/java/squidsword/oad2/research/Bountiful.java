package squidsword.oad2.research;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Pink Sapphire's Signature upgrade, with a Pink Sapphire hoe or better in hand: mature crops sometimes drop one more of their harvest. */
public final class Bountiful {

    public static final double CHANCE = 0.3;

    public static void harvest(ServerLevel level, Player player, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(state) || !ResearchUpgrade.BOUNTIFUL.isActive(player)
                || player.getRandom().nextDouble() >= CHANCE) {
            return;
        }
        Item seed = state.getBlock().asItem();
        List<ItemStack> drops = Block.getDrops(state, level, pos, null, player, player.getMainHandItem());
        drops.stream().filter(drop -> !drop.is(seed)).findFirst().or(() -> drops.stream().findFirst())
                .ifPresent(harvest -> Block.popResource(level, pos, harvest.copyWithCount(1)));
    }
}
