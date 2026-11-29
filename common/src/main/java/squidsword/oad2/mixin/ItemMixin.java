package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.research.Gourmand;

@Mixin(Item.class)
public abstract class ItemMixin {

    /** Colors OAD2 item names in their tier's color everywhere: hotbar popup, tooltips, chat links. */
    @ModifyReturnValue(method = "getName(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/network/chat/Component;", at = @At("RETURN"))
    private Component oad2$tierColoredName(Component name) {
        Oad2Tier tier = Oad2Items.TIERS.get((Item) (Object) this);
        return tier == null ? name : name.copy().withColor(tier.nameColor());
    }

    /** Gourmand: food and drinks take less time to finish. */
    @ModifyExpressionValue(method = "getUseDuration", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/Consumable;consumeTicks()I"))
    private int oad2$gourmand(int ticks, @Local(argsOnly = true) LivingEntity user) {
        return Gourmand.consumeTicks(user, ticks);
    }
}
