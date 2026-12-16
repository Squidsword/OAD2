package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.TripWireBlock;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Prune;

@Mixin(TripWireBlock.class)
public abstract class TripWireBlockMixin {

    /** Prune: a researched axe disarms tripwire as shears do. */
    @ModifyExpressionValue(method = "playerWillDestroy", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack oad2$pruneDisarm(ItemStack held, @Local(argsOnly = true) Player player) {
        return Prune.disarmsWith(player, held);
    }
}
