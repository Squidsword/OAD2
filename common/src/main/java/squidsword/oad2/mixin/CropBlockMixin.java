package squidsword.oad2.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.platform.Services;
import squidsword.oad2.research.ResearchMining;

@Mixin(CropBlock.class)
public abstract class CropBlockMixin {

    @Unique
    private static boolean oad2$bonusTick;

    @Shadow
    protected abstract void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random);

    /** Harvest: crops on researched soil get extra growth rolls, so +8% Growth Speed is 8% more growth on average. */
    @Inject(method = "randomTick", at = @At("TAIL"))
    private void oad2$soilGrowth(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (oad2$bonusTick || !level.getBlockState(pos.below()).is(Blocks.FARMLAND)) {
            return;
        }
        float bonus = Services.PLATFORM.getSoilBonus(level, pos.below());
        if (bonus <= 0) {
            return;
        }
        oad2$bonusTick = true;
        for (int i = ResearchMining.rolls(bonus, level); i > 0; i--) {
            BlockState current = level.getBlockState(pos);
            if (current.getBlock() instanceof CropBlock) {
                randomTick(current, level, pos, random);
            }
        }
        oad2$bonusTick = false;
    }
}
