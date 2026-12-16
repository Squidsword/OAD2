package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import squidsword.oad2.research.Prune;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import squidsword.oad2.research.Everlit;

import java.util.List;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {

    /** Everlit: free torches drop nothing, like Infinity arrows. */
    @Inject(method = "getDrops", at = @At("HEAD"), cancellable = true)
    private void oad2$everlitDrops(LootParams.Builder params, CallbackInfoReturnable<List<ItemStack>> cir) {
        if (Everlit.dropsNothing((BlockState) (Object) this, params)) {
            cir.setReturnValue(List.of());
        }
    }

    /** Prune: a researched axe carves pumpkins and harvests hives as shears. */
    @WrapOperation(method = "useItemOn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;useItemOn(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/ItemInteractionResult;"))
    private ItemInteractionResult oad2$pruneUse(Block block, ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit,
            Operation<ItemInteractionResult> original) {
        return Prune.useOn(block, stack, player, hand, used -> original.call(block, used, state, level, pos, player, hand, hit));
    }
}
