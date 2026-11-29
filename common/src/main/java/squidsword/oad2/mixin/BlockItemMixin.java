package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import squidsword.oad2.research.Everlit;
import squidsword.oad2.research.ResearchMining;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {

    @Inject(method = "place", at = @At("RETURN"))
    private void oad2$trackPlacedOre(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue().consumesAction()) {
            BlockState state = context.getLevel().getBlockState(context.getClickedPos());
            ResearchMining.onBlockPlaced(context.getLevel(), context.getClickedPos(), state);
            Everlit.onPlaced(context.getLevel(), context.getClickedPos(), state, context.getPlayer(), context.getItemInHand());
        }
    }

    /** Everlit: torches aren't used up. */
    @WrapWithCondition(method = "place", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;consume(ILnet/minecraft/world/entity/LivingEntity;)V"))
    private boolean oad2$everlitTorch(ItemStack stack, int amount, LivingEntity user) {
        return !Everlit.isFree(user, stack);
    }
}
