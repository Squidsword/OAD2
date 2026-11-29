package squidsword.oad2.mixin;

import net.minecraft.world.item.ItemStack;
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
}
