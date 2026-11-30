package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Skyward;

@Mixin(FireworkRocketItem.class)
public abstract class FireworkRocketItemMixin {

    /** Skyward: elytra boosts have a chance not to use up the firework. */
    @WrapWithCondition(method = "use", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;consume(ILnet/minecraft/world/entity/LivingEntity;)V"))
    private boolean oad2$skywardSave(ItemStack stack, int amount, LivingEntity user, Level level, Player player, InteractionHand hand) {
        return !Skyward.saves(player);
    }
}
