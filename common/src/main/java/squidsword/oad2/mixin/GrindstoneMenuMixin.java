package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import squidsword.oad2.registry.Oad2Components;
import squidsword.oad2.research.Skyborne;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin {

    /** Skyborne: a winged chestplate splits back out. NeoForge only reaches computeResult when no GrindstoneEvent listener set an output. */
    @Inject(method = "computeResult", at = @At("HEAD"), cancellable = true)
    private void oad2$skyborne(ItemStack input, ItemStack additional, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = Skyborne.split(input, additional);
        if (!result.isEmpty()) {
            cir.setReturnValue(result);
        }
    }

    /** Salvage: a ground item's record is paid out, so it starts over. */
    @ModifyReturnValue(method = "removeNonCursesFrom", at = @At("RETURN"))
    private ItemStack oad2$clearRecord(ItemStack item) {
        item.remove(Oad2Components.EXPERIENCE_SPENT);
        return item;
    }
}
