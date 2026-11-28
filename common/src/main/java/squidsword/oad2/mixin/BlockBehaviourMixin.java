package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Deepdelve;
import squidsword.oad2.research.ObsidianBreaker;
import squidsword.oad2.research.ResearchUpgrade;

@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin {

    /** Deepdelve and Obsidian Breaker: faster mining of deepslate and obsidian with the right pickaxe in hand. */
    @ModifyReturnValue(method = "getDestroyProgress", at = @At("RETURN"))
    private float oad2$uniqueMiningSpeed(float progress, BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (Deepdelve.affects(state) && ResearchUpgrade.DEEPDELVE.isActive(player)) {
            return progress * Deepdelve.SPEED;
        }
        if (ObsidianBreaker.affects(state) && ResearchUpgrade.OBSIDIAN_BREAKER.isActive(player)) {
            return progress * ObsidianBreaker.SPEED;
        }
        return progress;
    }
}
