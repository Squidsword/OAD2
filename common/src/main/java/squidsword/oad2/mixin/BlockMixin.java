package squidsword.oad2.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.Prune;
import squidsword.oad2.research.Worldbreaker;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Block.class)
public abstract class BlockMixin {

    /** Worldbreaker: mined bedrock drops itself. */
    @Inject(method = "playerDestroy", at = @At("TAIL"))
    private void oad2$worldbreaker(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack destroyedWith, CallbackInfo ci) {
        if (level instanceof ServerLevel serverLevel) {
            Worldbreaker.drop(serverLevel, pos, state);
        }
    }

    /** Prune: sneaking with a researched axe drops blocks as shears would. */
    @ModifyArg(method = "playerDestroy", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V"),
            index = 5)
    private ItemStack oad2$pruneDrops(ItemStack tool, @Local(argsOnly = true) Player player, @Local(argsOnly = true) BlockState state) {
        return Prune.dropsWith(player, state, tool);
    }
}
