package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.research.Torchbearer;

@Mixin(Item.class)
public abstract class ItemMixin {

    /** Colors OAD2 item names in their tier's color everywhere: hotbar popup, tooltips, chat links. */
    @ModifyReturnValue(method = "getName(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/network/chat/Component;", at = @At("RETURN"))
    private Component oad2$tierColoredName(Component name) {
        Oad2Tier tier = Oad2Items.TIERS.get((Item) (Object) this);
        return tier == null ? name : name.copy().withColor(tier.nameColor());
    }

    /** Torchbearer: a pickaxe that does nothing on right-click places a torch instead. */
    @ModifyReturnValue(method = "useOn", at = @At("RETURN"))
    private InteractionResult oad2$torchbearer(InteractionResult result, UseOnContext context) {
        return result == InteractionResult.PASS ? Torchbearer.place(context) : result;
    }
}
