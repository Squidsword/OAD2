package squidsword.oad2.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import squidsword.oad2.research.Skyborne;

@Mixin(SmithingTransformRecipe.class)
public abstract class SmithingTransformRecipeMixin {

    /** Skyborne: a tiered-up winged chestplate shows its new tier's wings. */
    @Inject(method = "assemble", at = @At("RETURN"))
    private void oad2$skyborne(SmithingRecipeInput input, CallbackInfoReturnable<ItemStack> cir) {
        Skyborne.rewing(cir.getReturnValue());
    }
}
