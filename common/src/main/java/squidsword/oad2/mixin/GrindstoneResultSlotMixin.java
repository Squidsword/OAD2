package squidsword.oad2.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.Salvage;
import squidsword.oad2.research.Skyborne;

/** The grindstone's result slot, its fourth anonymous class on both loaders. Its synthetic outer fields don't remap, so it reaches the menu through the player. */
@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public abstract class GrindstoneResultSlotMixin {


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
        GrindstoneMenu menu = (GrindstoneMenu) oad2$taker.containerMenu;
        return Salvage.experience(oad2$taker, menu.getSlot(0).getItem(), menu.getSlot(1).getItem(), amount);
    }

    /** Skyborne: taking a split chestplate hands back the Elytra, with no experience. Runs before NeoForge's GrindstoneEvent.OnTakeItem hook. */
    @Inject(method = "onTake", at = @At("HEAD"), cancellable = true)
    private void oad2$skyborne(Player player, ItemStack carried, CallbackInfo ci) {
        if (!(player.containerMenu instanceof GrindstoneMenu menu) || Skyborne.split(menu.getSlot(0).getItem(), menu.getSlot(1).getItem()).isEmpty()) {
            return;
        }
        ((GrindstoneMenuAccessor) menu).oad2$access().execute((level, pos) -> {
            player.getInventory().placeItemBackInInventory(new ItemStack(Items.ELYTRA));
            level.levelEvent(1042, pos, 0);
        });
        menu.getSlot(0).set(ItemStack.EMPTY);
        menu.getSlot(1).set(ItemStack.EMPTY);
        ci.cancel();
    }
}
