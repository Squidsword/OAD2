package squidsword.oad2.mixin;

import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.Salvage;
import squidsword.oad2.research.Skyborne;

/** The grindstone's result slot, its fourth anonymous class on both loaders. */
@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public abstract class GrindstoneResultSlotMixin {

    @Shadow
    @Final
    GrindstoneMenu this$0;
    @Shadow
    @Final
    ContainerLevelAccess val$access;

    @Unique
    private Player oad2$taker;

    /** Salvage needs the player, which vanilla doesn't pass to getExperienceAmount. */
    @Inject(method = "onTake", at = @At("HEAD"))
    private void oad2$rememberTaker(Player player, ItemStack carried, CallbackInfo ci) {
        oad2$taker = player;
    }

    /** Salvage: pays back part of the items' records. */
    @ModifyReturnValue(method = "getExperienceAmount", at = @At("RETURN"))
    private int oad2$salvage(int amount) {
        return Salvage.experience(oad2$taker, this$0.getSlot(0).getItem(), this$0.getSlot(1).getItem(), amount);
    }

    /** Skyborne: taking a split chestplate hands back the Elytra, with no experience. Runs before NeoForge's GrindstoneEvent.OnTakeItem hook. */
    @Inject(method = "onTake", at = @At("HEAD"), cancellable = true)
    private void oad2$skyborne(Player player, ItemStack carried, CallbackInfo ci) {
        if (Skyborne.split(this$0.getSlot(0).getItem(), this$0.getSlot(1).getItem()).isEmpty()) {
            return;
        }
        val$access.execute((level, pos) -> {
            player.getInventory().placeItemBackInInventory(new ItemStack(Items.ELYTRA), Prediction.SERVER_ONLY);
            level.levelEvent(1042, pos, 0);
        });
        this$0.getSlot(0).set(ItemStack.EMPTY);
        this$0.getSlot(1).set(ItemStack.EMPTY);
        ci.cancel();
    }
}
