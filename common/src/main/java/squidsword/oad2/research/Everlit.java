package squidsword.oad2.research;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;
import squidsword.oad2.platform.Services;

/** Empyrium's pickaxe signature, with an Empyrium pickaxe or better carried: torches gain Infinity. Placing one is free, and it drops nothing back. */
public final class Everlit {

    public static boolean isFree(@Nullable LivingEntity user, ItemStack torch) {
        return user instanceof Player player && !player.hasInfiniteMaterials() && Torchbearer.isTorch(torch.getItem()) && ResearchUpgrade.EVERLIT.isActive(player);
    }

    /** Marks free torches. A normally placed torch clears any old mark. */
    public static void onPlaced(Level level, BlockPos pos, BlockState state, @Nullable Player player, ItemStack torch) {
        if (!level.isClientSide() && Torchbearer.isTorch(state.getBlock().asItem())) {
            Services.PLATFORM.setEverlit(level, pos, isFree(player, torch));
        }
    }

    /** Every way a block breaks builds its drops here, so this is where the mark is consumed. */
    public static boolean dropsNothing(BlockState state, LootParams.Builder params) {
        BlockPos pos = BlockPos.containing(params.getParameter(LootContextParams.ORIGIN));
        if (!Torchbearer.isTorch(state.getBlock().asItem()) || !Services.PLATFORM.isEverlit(params.getLevel(), pos)) {
            return false;
        }
        Services.PLATFORM.setEverlit(params.getLevel(), pos, false);
        return true;
    }
}
