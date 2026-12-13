package squidsword.oad2.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.MoltenCrown;

@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin {

    @Shadow
    private BlockState blockState;

    /** Molten Crown: checked right after each move, before the block can land. */
    @Inject(method = "tick", cancellable = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/world/entity/item/FallingBlockEntity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"))
    private void oad2$moltenCrown(CallbackInfo ci) {
        FallingBlockEntity falling = (FallingBlockEntity) (Object) this;
        if (falling.level() instanceof ServerLevel level && MoltenCrown.breaksOnHead(level, falling, blockState)) {
            ci.cancel();
        }
    }
}
