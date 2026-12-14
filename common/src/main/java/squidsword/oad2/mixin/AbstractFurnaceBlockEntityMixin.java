package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.Everburn;
import squidsword.oad2.research.Quickfire;
import squidsword.oad2.research.ResearchUpgrade;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin implements Quickfire.Furnace {

    @Unique
    private boolean oad2$quickfire;
    @Unique
    private boolean oad2$everburn;
    @Unique
    private @Nullable Player oad2$user;

    @Override
    public boolean oad2$isQuickfire() {
        return oad2$quickfire;
    }

    @Override
    public boolean oad2$isEverburn() {
        return oad2$everburn;
    }

    @Override
    public void oad2$setUser(@Nullable Player user) {
        oad2$user = user;
    }

    /** Quickfire and Everburn: input or fuel placed through the furnace screen takes on its placer's research. Hoppers leave it as it was. */
    @Inject(method = "setItem(ILnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
    private void oad2$placed(int slot, ItemStack stack, CallbackInfo ci) {
        if (stack.isEmpty() || slot > 1) {
            return;
        }
        Boolean earned = Quickfire.placedBy(oad2$user, slot == 0 ? ResearchUpgrade.QUICKFIRE : ResearchUpgrade.EVERBURN);
        if (earned != null && slot == 0) {
            oad2$quickfire = earned;
        } else if (earned != null) {
            oad2$everburn = earned;
        }
    }

    /** Everburn: each piece of fuel the furnace lights burns longer. */
    @ModifyExpressionValue(method = "serverTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;getBurnDuration(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;)I"))
    private static int oad2$everburn(int ticks, @Local(argsOnly = true) AbstractFurnaceBlockEntity furnace) {
        return ((Quickfire.Furnace) furnace).oad2$isEverburn() ? Everburn.burnTime(ticks) : ticks;
    }

    @ModifyReturnValue(method = "getTotalCookTime(Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)I", at = @At("RETURN"))
    private static int oad2$quickfire(int ticks, RecipeHolder<? extends AbstractCookingRecipe> recipe, AbstractFurnaceBlockEntity furnace) {
        return ((Quickfire.Furnace) furnace).oad2$isQuickfire() ? Quickfire.cookTime(ticks) : ticks;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void oad2$save(ValueOutput output, CallbackInfo ci) {
        output.putBoolean("oad2_quickfire", oad2$quickfire);
        output.putBoolean("oad2_everburn", oad2$everburn);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void oad2$load(ValueInput input, CallbackInfo ci) {
        oad2$quickfire = input.getBooleanOr("oad2_quickfire", false);
        oad2$everburn = input.getBooleanOr("oad2_everburn", false);
    }
}
