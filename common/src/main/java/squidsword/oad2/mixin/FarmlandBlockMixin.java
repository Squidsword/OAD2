package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.SoftLanding;

@Mixin(FarmlandBlock.class)
public abstract class FarmlandBlockMixin {

    /** Soft Landing: a player in Feather Falling boots lands on farmland without trampling it. */
    @WrapWithCondition(method = "fallOn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/FarmlandBlock;turnToBaseBlock(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
    private boolean oad2$softLanding(FarmlandBlock self, Entity entity, BlockState state, Level level, BlockPos pos) {
        return !SoftLanding.protects(entity);
    }
}
