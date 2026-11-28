package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.Quickfire;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin implements Quickfire.Furnace {

    @Unique
    private boolean oad2$quickfire;
    @Unique
    private @Nullable Player oad2$user;

    @Override
    public boolean oad2$isQuickfire() {
        return oad2$quickfire;
    }

    @Override
    public void oad2$setUser(@Nullable Player user) {
        oad2$user = user;
    }

    /** Quickfire: input placed through the furnace screen takes on its placer's research. Hoppers leave it as it was. */
    @Inject(method = "setItem(ILnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
    private void oad2$placed(int slot, ItemStack stack, CallbackInfo ci) {
        Boolean quickfire = slot == 0 && !stack.isEmpty() ? Quickfire.placedBy(oad2$user) : null;
        if (quickfire != null) {
            oad2$quickfire = quickfire;
        }
    }

    @ModifyReturnValue(method = "getTotalCookTime(Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)I", at = @At("RETURN"))
    private static int oad2$quickfire(int ticks, RecipeHolder<? extends AbstractCookingRecipe> recipe, AbstractFurnaceBlockEntity furnace) {
        return ((Quickfire.Furnace) furnace).oad2$isQuickfire() ? Quickfire.cookTime(ticks) : ticks;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void oad2$save(ValueOutput output, CallbackInfo ci) {
        output.putBoolean("oad2_quickfire", oad2$quickfire);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void oad2$load(ValueInput input, CallbackInfo ci) {
        oad2$quickfire = input.getBooleanOr("oad2_quickfire", false);
    }
}
